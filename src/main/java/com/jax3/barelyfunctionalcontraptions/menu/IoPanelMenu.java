package com.jax3.barelyfunctionalcontraptions.menu;

import com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide;
import com.jax3.barelyfunctionalcontraptions.machine.SideConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/**
 * A machine window that can show its machine's I/O panel: the processing machines' and generators' windows
 * ({@link MachineMenu}) and the Mycelial Generator's, which has its own. The panel's clicks come in as menu buttons.
 */
public interface IoPanelMenu {
    /** The I/O panel's buttons: {@code SIDE_BUTTONS + face * 2}, plus one to go back a mode (a right-click). */
    int SIDE_BUTTONS = 200;

    /** The machine's I/O panel settings (synced to clients), or null for a machine without one. */
    @Nullable SideConfig sideConfig();

    /** The machine's front, for finding the block beside each face. */
    Direction machineFacing();

    @Nullable BlockPos machinePos();

    /** The button id that changes {@code side}'s mode ({@code back}: to the mode before). */
    static int sideButton(RelativeSide side, boolean back) {
        return SIDE_BUTTONS + side.ordinal() * 2 + (back ? 1 : 0);
    }

    /** A panel button pressed in {@code menu}'s window: changes that face's mode. False for any other button. */
    static boolean clickSideButton(IoPanelMenu menu, Player player, int id) {
        int index = id - SIDE_BUTTONS;
        RelativeSide[] all = RelativeSide.values();
        if (index < 0 || index >= all.length * 2) return false;
        SideConfig sides = menu.sideConfig();
        if (sides == null || player.isSpectator()) return false;
        sides.cycle(all[index / 2], index % 2 == 1);
        return true;
    }
}
