package com.jax3.barelyfunctionalcontraptions.client.harness;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity;
import com.jax3.barelyfunctionalcontraptions.compat.McClient;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import static com.jax3.barelyfunctionalcontraptions.client.harness.DevScreenshotHarness.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.HarnessActions.*;

/**
 * Mouse Tweaks' drags in a machine window, with the real mouse: {@code -PharnessScene=mouse_tweaks}. A Wool Packer
 * (unpowered, so it packs nothing) and a survival player; each drag is logged as the server sees it afterwards
 * ("MT ..." lines). Dev only, like {@link DevScreenshotHarness}.
 *
 * <ol>
 *   <li>Right-button drag with gold wool held, over the packer's input, its output, an upgrade slot and two empty
 *       inventory slots: one each into the input and the two inventory slots, none into the output or the card slot.</li>
 *   <li>The rest put down, then a left-button press on it (which picks it up) dragged on over the slots just filled:
 *       all of it back onto the cursor.</li>
 *   <li>Shift and left-button drag over a row of iron wool, cobblestone and three cards: the wool fills the input, the
 *       speed and efficiency cards go into the card slots, the cobblestone and the range card (the packer doesn't take
 *       it) go to the hotbar.</li>
 *   <li>Shift and a left click on the output: its bales into the inventory.</li>
 * </ol>
 */
final class MouseTweaksScene {
    private MouseTweaksScene() {}

    /** Menu slots of the packer's window: input, output, the player's 27 then hotbar 9, then the two card slots. */
    private static final int INPUT = 0, OUTPUT = 1, PLAYER = 2, UPGRADE = PLAYER + 36;

    /** The menu slot of the player's inventory slot {@code inv} (9..35 the main inventory, 0..8 the hotbar). */
    private static int inv(int inv) {
        return inv >= 9 ? PLAYER + inv - 9 : PLAYER + 27 + inv;
    }

    static void tick(Minecraft mc, MinecraftServer server) {
        BlockPos at = origin == null ? null : origin.offset(0, 0, -3);
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode survival @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos d = origin.offset(0, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-3, 0, -3), d.offset(3, 4, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(d.offset(-3, -2, -3), d.offset(3, -1, 3))) level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                level.setBlock(d, ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
                if (level.getBlockEntity(d) instanceof WoolPackerBlockEntity packer) {
                    packer.setItem(WoolPackerBlockEntity.OUTPUT, WoolBaleItem.create(BarelyFunctionalContraptions.id("iron"), 8));
                }
                Inventory inv = player.getInventory();
                inv.clearContent();
                inv.setItem(9, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 32));
                inv.setItem(10, ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 40));
                inv.setItem(11, new ItemStack(Items.COBBLESTONE, 16));
                inv.setItem(12, new ItemStack(ModItems.SPEED_UPGRADE.get()));
                inv.setItem(13, new ItemStack(ModItems.EFFICIENCY_UPGRADE.get()));
                inv.setItem(14, new ItemStack(ModItems.RANGE_UPGRADE.get()));
                inv.setItem(18, ResourceWoolItem.create(BarelyFunctionalContraptions.id("gold"), 6));
            });
            case 78 -> McClient.clearChat(mc);
            case 80 -> openAt(server, at);
            case 96 -> log(server, at, "at the start");
            case 98 -> shot(mc, "133_mouse_tweaks_start");

            // 1. Right-button drag with 6 gold wool held. The moves are 8 ticks apart: on software rendering a frame
            // can take longer than a tick, and the mouse handler reports a drag once a frame, so closer moves merge.
            case 100 -> click(mc, inv(18), InputConstants.MOUSE_BUTTON_LEFT);
            case 108 -> press(mc, INPUT, InputConstants.MOUSE_BUTTON_RIGHT);
            case 116 -> moveTo(mc, OUTPUT);
            case 124 -> moveTo(mc, UPGRADE);
            case 132 -> moveTo(mc, inv(19));
            case 140 -> moveTo(mc, inv(20));
            case 148 -> release(mc, InputConstants.MOUSE_BUTTON_RIGHT);
            case 156 -> log(server, at, "after the right-button drag (input, output, card slot, inv 19, inv 20)");
            case 158 -> shot(mc, "133_mouse_tweaks_right_drag");

            // 2. Put the rest down, then press on it (picking it up) and drag on over the slots just filled.
            case 164 -> click(mc, inv(18), InputConstants.MOUSE_BUTTON_LEFT);
            case 172 -> press(mc, inv(18), InputConstants.MOUSE_BUTTON_LEFT);
            case 180 -> moveTo(mc, inv(19));
            case 188 -> moveTo(mc, inv(20));
            case 196 -> moveTo(mc, INPUT);
            case 204 -> release(mc, InputConstants.MOUSE_BUTTON_LEFT);
            case 212 -> log(server, at, "after the left-button drag from inv 18 (inv 19, inv 20, input)");
            case 214 -> click(mc, inv(18), InputConstants.MOUSE_BUTTON_LEFT);

            // 3. Shift and left-button drag along the first row.
            case 222 -> { shift(true); press(mc, inv(9), InputConstants.MOUSE_BUTTON_LEFT); }
            case 230 -> moveTo(mc, inv(10));
            case 238 -> moveTo(mc, inv(11));
            case 246 -> moveTo(mc, inv(12));
            case 254 -> moveTo(mc, inv(13));
            case 262 -> moveTo(mc, inv(14));
            case 270 -> release(mc, InputConstants.MOUSE_BUTTON_LEFT);

            // 4. Shift-click on the output.
            case 278 -> click(mc, OUTPUT, InputConstants.MOUSE_BUTTON_LEFT);
            case 286 -> shift(false);
            case 294 -> log(server, at, "after the shift drag along inv 9-14 and a shift-click on the output");
            case 296 -> park(mc);
            case 304 -> shot(mc, "133_mouse_tweaks_shift_drag");
            case 310 -> mc.stop();
            default -> {}
        }
    }

    // ------------------------------------------------------------------ the real mouse

    /** Moves the mouse over menu slot {@code index} of the open window. */
    private static void moveTo(Minecraft mc, int index) {
        if (!(McClient.screen(mc) instanceof AbstractContainerScreen<?> screen)) {
            BarelyFunctionalContraptions.LOGGER.warn("MT no container window open");
            return;
        }
        var slot = screen.getMenu().slots.get(index);
        var window = mc.getWindow();
        double scale = window.getGuiScale();
        McClient.mouseMove(mc, window.handle(), (field(screen, "leftPos") + slot.x + 8) * scale, (field(screen, "topPos") + slot.y + 8) * scale);
    }

    /** The window's protected {@code leftPos} or {@code topPos}. */
    private static int field(AbstractContainerScreen<?> screen, String name) {
        try {
            var f = AbstractContainerScreen.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void press(Minecraft mc, int index, int button) {
        moveTo(mc, index);
        McClient.mouseButton(mc, mc.getWindow().handle(), new MouseButtonInfo(button, shiftHeld ? 1 : 0), 1);
    }

    private static void release(Minecraft mc, int button) {
        McClient.mouseButton(mc, mc.getWindow().handle(), new MouseButtonInfo(button, shiftHeld ? 1 : 0), 0);
    }

    private static void click(Minecraft mc, int index, int button) {
        press(mc, index, button);
        release(mc, button);
    }

    private static void park(Minecraft mc) {
        McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
    }

    private static boolean shiftHeld;

    /** Holds or lets go of left Shift, which Mouse Tweaks reads from the keyboard state, not from the click. */
    private static void shift(boolean down) {
        shiftHeld = down;
        boolean held = McClient.holdShift(Minecraft.getInstance(), down);
        BarelyFunctionalContraptions.LOGGER.warn("MT shift {} (read back at once: {})", down ? "down" : "up", held ? "held" : "not held");
    }

    // ------------------------------------------------------------------ what the server sees

    private static void log(MinecraftServer server, BlockPos at, String when) {
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            AbstractContainerMenu menu = player.containerMenu;
            List<String> inv = new ArrayList<>();
            Inventory inventory = player.getInventory();
            for (int i = 0; i < 36; i++) {
                if (!inventory.getItem(i).isEmpty()) inv.add(i + "=" + describe(inventory.getItem(i)));
            }
            if (player.level().getBlockEntity(at) instanceof WoolPackerBlockEntity packer) {
                BarelyFunctionalContraptions.LOGGER.warn("MT {}: input {}, output {}, cards [{}, {}], cursor {}, inventory {}", when,
                        describe(packer.getItem(WoolPackerBlockEntity.INPUT)), describe(packer.getItem(WoolPackerBlockEntity.OUTPUT)),
                        describe(menu.slots.get(UPGRADE).getItem()), describe(menu.slots.get(UPGRADE + 1).getItem()),
                        describe(menu.getCarried()), inv);
            }
        });
    }

    private static String describe(ItemStack stack) {
        if (stack.isEmpty()) return "-";
        var id = ResourceWoolItem.getResourceId(stack);
        String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return stack.getCount() + " " + (id != null ? id.getPath() + " " : "") + name;
    }
}
