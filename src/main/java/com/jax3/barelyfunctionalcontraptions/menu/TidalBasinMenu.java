package com.jax3.barelyfunctionalcontraptions.menu;

import com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Window of the Tidal Basin: no slots, only its synced numbers (status, Tide sheep, pool, FE/t, the tide, the moon, the
 * pool outline, how full its buffer is, the time of day).
 */
public class TidalBasinMenu extends MachineMenu {
    public static final int BUTTON_AREA = 0;

    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final @Nullable TidalBasinBlockEntity blockEntity;

    public TidalBasinMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, buf.readBlockPos(), null, new SimpleContainerData(TidalBasinBlockEntity.DATA_COUNT));
    }

    public TidalBasinMenu(int containerId, Inventory playerInventory, TidalBasinBlockEntity be, ContainerData data) {
        this(containerId, playerInventory, be.getBlockPos(), be, data);
    }

    private TidalBasinMenu(int containerId, Inventory playerInventory, BlockPos pos, @Nullable TidalBasinBlockEntity be, ContainerData data) {
        super(ModMenus.TIDAL_BASIN.get(), containerId);
        checkContainerDataCount(data, TidalBasinBlockEntity.DATA_COUNT);
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);
        this.data = data;
        this.blockEntity = be;
        addDataSlots(data);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return clickAreaButton(player, id, BUTTON_AREA, blockEntity);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.TIDAL_BASIN.get());
    }

    public TidalBasinBlockEntity.Status getStatus() {
        TidalBasinBlockEntity.Status[] all = TidalBasinBlockEntity.Status.values();
        return all[Math.floorMod(data.get(0), all.length)];
    }

    public int getSheep() { return data.get(1); }
    public int getMaxSheep() { return Math.max(1, data.get(2)); }
    public int getPool() { return data.get(3); }
    /** FE/t, synced in two halves: container data is 16-bit. */
    public int getGenerating() { return int32(data, 4); }
    public float getTide() { return (short) data.get(6) / 1000F; }
    public int getMoon() { return data.get(7); }
    public boolean isShowingArea() { return data.get(8) != 0; }
    public int getBufferPercent() { return data.get(9); }
    /** Where in the day it is, 0 to 23,999, or -1 in a dimension with no day. */
    public int getDayPos() { return (short) data.get(10); }
}
