package com.jax3.barelyfunctionalcontraptions.sheep.menu;

import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateControllerBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock;
import com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.network.CrateControllerSyncPayload;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * Window of the Crate Controller: every crate in its store, what each holds and how full it is, and the store's
 * totals. No slots; clicking a crate locks or unlocks it (menu button = the crate's place in the list). The server
 * sends what it shows ({@link CrateControllerSyncPayload}) when it changes, at most once a second.
 */
public class CrateControllerMenu extends AbstractContainerMenu {
    private static final int SYNC_TICKS = 20;

    private final ContainerLevelAccess access;
    private final Player player;
    private final @Nullable CrateControllerBlockEntity controller;
    private CrateControllerSyncPayload view;
    private @Nullable CrateControllerSyncPayload lastSent;
    private int syncTimer;

    public CrateControllerMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), null);
    }

    public CrateControllerMenu(int containerId, Inventory inventory, CrateControllerBlockEntity controller) {
        this(containerId, inventory, controller.getBlockPos(), controller);
    }

    private CrateControllerMenu(int containerId, Inventory inventory, BlockPos pos, @Nullable CrateControllerBlockEntity controller) {
        super(ModMenus.CRATE_CONTROLLER.get(), containerId);
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        this.player = inventory.player;
        this.controller = controller;
        this.view = new CrateControllerSyncPayload(containerId, List.of(), 0, 0, CrateControllerBlockEntity.maxCrates());
    }

    /** What the window shows (on the client, as last sent by the server). */
    public CrateControllerSyncPayload view() {
        return view;
    }

    public void setView(CrateControllerSyncPayload view) {
        this.view = view;
    }

    /** Builds what the window shows from the controller's store. */
    private CrateControllerSyncPayload snapshot(CrateControllerBlockEntity be) {
        boolean bursting = ModConfigs.getBool(ModConfigs.SERVER.crateBursting);
        List<CrateControllerSyncPayload.Entry> entries = new ArrayList<>();
        for (CrateBlockEntity crate : be.crates()) {
            if (crate.isRemoved()) continue;
            var state = crate.getBlockState();
            boolean strapped = state.getValue(CrateBlock.STRAPPED);
            int flags = (crate.locked() ? CrateControllerSyncPayload.LOCKED : 0)
                    | (state.getValue(CrateBlock.BULGING) ? CrateControllerSyncPayload.BULGING : 0)
                    | (strapped ? CrateControllerSyncPayload.STRAPPED : 0)
                    | (bursting && crate.isFull() && !strapped ? CrateControllerSyncPayload.RISKY : 0);
            entries.add(new CrateControllerSyncPayload.Entry(crate.getBlockPos(), crate.item().copyWithCount(1), crate.count(), crate.capacity(), flags));
        }
        return new CrateControllerSyncPayload(containerId, List.copyOf(entries), be.missing(), be.taken(), CrateControllerBlockEntity.maxCrates());
    }

    /** Server: builds what the window shows now, without sending it (GameTests). */
    public CrateControllerSyncPayload refreshView() {
        if (controller != null) view = snapshot(controller);
        return view;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (controller == null || !(player instanceof ServerPlayer serverPlayer)) return;
        if (lastSent != null && ++syncTimer < SYNC_TICKS) return;
        syncTimer = 0;
        CrateControllerSyncPayload current = snapshot(controller);
        if (!current.same(lastSent)) {
            lastSent = current;
            view = current;
            PacketDistributor.sendToPlayer(serverPlayer, current);
        }
    }

    /** Button {@code id}: lock or unlock the id-th crate in the list. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (controller == null || !(player.level() instanceof ServerLevel)) return false;
        List<CrateControllerSyncPayload.Entry> crates = view.crates();
        if (id < 0 || id >= crates.size()) return false;
        BlockPos pos = crates.get(id).pos();
        if (!(player.level().getBlockEntity(pos) instanceof CrateBlockEntity crate) || crate.item().isEmpty()) return false;
        crate.setLocked(!crate.locked());
        syncTimer = SYNC_TICKS; // show it at once
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CRATE_CONTROLLER.get());
    }
}
