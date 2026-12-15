package com.jax3.barelyfunctionalcontraptions.client;

import com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide;
import com.jax3.barelyfunctionalcontraptions.machine.SideConfig;
import com.jax3.barelyfunctionalcontraptions.menu.IoPanelMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * The I/O panel a machine window draws on its left: closed, a hopper tab; open, the machine's six faces as seen from its
 * front, each in its mode's colour with the block beside that face on it. A click changes a face's mode, a right-click
 * goes back one. {@link MachineScreen} uses it for the processing machines and generators, and the Mycelial
 * Generator's window, which has its own base, calls it directly. Positions are relative to the window's top left.
 */
public final class IoPanel {
    private static final int PANEL_EDGE = 0xFF14161A, PANEL_BG = 0xFF2B2F38, PANEL_LIGHT = 0xFF464C59, CELL_EDGE = 0xFF111215;
    /** The tab (closed) and panel (open), relative to the window: left of it, tucked 2 px under its edge. */
    public static final int TAB_X = -22, TAB_Y = 4, TAB = 24;
    public static final int X = -70, Y = 4, W = 72, H = 88, GRID_X = 6, GRID_Y = 24, CELL = 20;
    /** Where each face sits in the 3x3 grid (column, row), as seen from the machine's front. */
    private static final int[][] CELLS = new int[RelativeSide.values().length][];
    static {
        CELLS[RelativeSide.TOP.ordinal()] = new int[] {1, 0};
        CELLS[RelativeSide.LEFT.ordinal()] = new int[] {0, 1};
        CELLS[RelativeSide.FRONT.ordinal()] = new int[] {1, 1};
        CELLS[RelativeSide.RIGHT.ordinal()] = new int[] {2, 1};
        CELLS[RelativeSide.BACK.ordinal()] = new int[] {0, 2};
        CELLS[RelativeSide.BOTTOM.ordinal()] = new int[] {1, 2};
    }
    private static final ItemStack ICON = new ItemStack(Items.HOPPER);
    private static final String KEY = "gui.barelyfunctionalcontraptions.io.";
    /** Whether the panel is open: remembered between windows while the game runs. */
    private static boolean open;

    private IoPanel() {}

    /** Opens or closes the panel (the test harness uses it for screenshots). */
    public static void setOpen(boolean isOpen) {
        open = isOpen;
    }

    /** The tab or open panel in screen coordinates (for JEI to keep its lists clear of it), or null without a panel. */
    public static @Nullable Rect2i area(IoPanelMenu menu, int left, int top) {
        if (menu.sideConfig() == null) return null;
        return open ? new Rect2i(left + X, top + Y, W, H) : new Rect2i(left + TAB_X, top + TAB_Y, TAB, TAB);
    }

    /** Whether ({@code mouseX}, {@code mouseY}) is on the tab or open panel. */
    public static boolean contains(IoPanelMenu menu, int left, int top, double mouseX, double mouseY) {
        Rect2i area = area(menu, left, top);
        return area != null && mouseX >= area.getX() && mouseX < area.getX() + area.getWidth()
                && mouseY >= area.getY() && mouseY < area.getY() + area.getHeight();
    }

    /** The face under the mouse in the open panel, or null. */
    private static @Nullable RelativeSide cellAt(IoPanelMenu menu, int left, int top, double mouseX, double mouseY) {
        if (!open || menu.sideConfig() == null) return null;
        for (RelativeSide side : RelativeSide.values()) {
            int cx = left + X + GRID_X + CELLS[side.ordinal()][0] * CELL, cy = top + Y + GRID_Y + CELLS[side.ordinal()][1] * CELL;
            if (mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL) return side;
        }
        return null;
    }

    /** Whether the mouse is on the hopper icon that opens and closes the panel. */
    private static boolean onToggle(IoPanelMenu menu, int left, int top, double mouseX, double mouseY) {
        if (menu.sideConfig() == null) return false;
        int x = left + (open ? X : TAB_X), y = top + (open ? Y : TAB_Y);
        return mouseX >= x && mouseX < x + TAB && mouseY >= y && mouseY < y + TAB - 2;
    }

    /** The item of the block beside {@code side}, for its cell; empty for air or a block without one. */
    private static ItemStack neighbour(IoPanelMenu menu, RelativeSide side) {
        var pos = menu.machinePos();
        Minecraft mc = Minecraft.getInstance();
        if (pos == null || mc.level == null) return ItemStack.EMPTY;
        var state = mc.level.getBlockState(pos.relative(side.toDirection(menu.machineFacing())));
        return state.isAir() ? ItemStack.EMPTY : new ItemStack(state.getBlock().asItem());
    }

    /** Draws the tab or panel (call from the window's background, before the window itself so it sits behind its edge). */
    public static void extract(GuiGraphicsExtractor graphics, Font font, IoPanelMenu menu, int left, int top, int mouseX, int mouseY) {
        SideConfig sides = menu.sideConfig();
        if (sides == null) return;
        if (!open) {
            int x = left + TAB_X, y = top + TAB_Y;
            graphics.fill(x, y, x + TAB, y + TAB, PANEL_EDGE);
            graphics.fill(x + 1, y + 1, x + TAB, y + TAB - 1, PANEL_BG);
            graphics.fill(x + 1, y + 1, x + TAB, y + 2, PANEL_LIGHT);
            graphics.fakeItem(ICON, x + 4, y + 4);
            return;
        }
        int x = left + X, y = top + Y;
        graphics.fill(x, y, x + W, y + H, PANEL_EDGE);
        graphics.fill(x + 1, y + 1, x + W, y + H - 1, PANEL_BG);
        graphics.fill(x + 1, y + 1, x + W, y + 2, PANEL_LIGHT);
        graphics.fakeItem(ICON, x + 4, y + 4);
        graphics.text(font, Component.translatable(KEY + "short"), x + 23, y + 8, 0xFFE0E0E0, false);
        RelativeSide hovered = cellAt(menu, left, top, mouseX, mouseY);
        for (RelativeSide side : RelativeSide.values()) {
            int cx = x + GRID_X + CELLS[side.ordinal()][0] * CELL, cy = y + GRID_Y + CELLS[side.ordinal()][1] * CELL;
            graphics.fill(cx, cy, cx + CELL, cy + CELL, CELL_EDGE);
            // The mode's colour, with a 2 px border left round the neighbour's item so a full block doesn't hide it.
            graphics.fill(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1, sides.get(side).color());
            ItemStack block = neighbour(menu, side);
            if (!block.isEmpty()) graphics.fakeItem(block, cx + 2, cy + 2);
            if (side == hovered) graphics.outline(cx, cy, CELL, CELL, 0xFFFFFFFF);
        }
    }

    /** The tooltip of a face or the tab under the mouse, if any. */
    public static void tooltip(GuiGraphicsExtractor graphics, Font font, IoPanelMenu menu, int left, int top, int mouseX, int mouseY) {
        SideConfig sides = menu.sideConfig();
        if (sides == null) return;
        RelativeSide side = cellAt(menu, left, top, mouseX, mouseY);
        if (side != null) {
            var mode = sides.get(side);
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable(KEY + "face", Component.translatable(KEY + "side." + side.name().toLowerCase(Locale.ROOT)),
                    Component.translatable(KEY + "mode." + mode.key()).withColor(mode.color())));
            lines.add(Component.translatable(KEY + "mode." + mode.key() + ".desc").withStyle(ChatFormatting.GRAY));
            ItemStack block = neighbour(menu, side);
            if (!block.isEmpty()) lines.add(Component.translatable(KEY + "next_to", block.getHoverName()).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable(KEY + "click").withStyle(ChatFormatting.DARK_GRAY));
            graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        } else if (onToggle(menu, left, top, mouseX, mouseY)) {
            graphics.setComponentTooltipForNextFrame(font, List.of(Component.translatable(KEY + "title"),
                    Component.translatable(KEY + (open ? "close" : "open")).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }

    /** A click: on a face, changes it (a right-click back one); on the hopper, opens or closes the panel. True if it was on the panel. */
    public static <M extends AbstractContainerMenu & IoPanelMenu> boolean click(Minecraft mc, M menu, int left, int top, MouseButtonEvent event) {
        // Buttons: this version's numbering (InputConstants), not GLFW's.
        boolean leftButton = event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
        boolean rightButton = event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT;
        if (!(leftButton || rightButton) || !menu.getCarried().isEmpty() || !contains(menu, left, top, event.x(), event.y())) return false;
        RelativeSide side = cellAt(menu, left, top, event.x(), event.y());
        if (side != null && mc.gameMode != null) {
            mc.gameMode.handleInventoryButtonClick(menu.containerId, IoPanelMenu.sideButton(side, rightButton));
        } else if (leftButton && onToggle(menu, left, top, event.x(), event.y())) {
            open = !open;
        } else {
            return true; // the panel's background: nothing
        }
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        return true;
    }
}
