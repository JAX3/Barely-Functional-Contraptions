package com.jax3.barelyfunctionalcontraptions.client;

import com.jax3.barelyfunctionalcontraptions.menu.MachineMenu;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * A machine window that may have upgrade slots: draws them in a small panel just right of the window, labels the empty
 * ones, and counts clicks on the panel as inside the window (so a card dropped there isn't thrown on the ground).
 *
 * <p>A machine with an I/O panel ({@code SideConfig}) also gets a tab on the left of its window. Open, it shows the
 * machine's six faces as seen from its front, each in its mode's colour with the block beside that face on it; a click
 * changes the face's mode, a right-click goes back one.</p>
 */
public abstract class MachineScreen<M extends MachineMenu> extends AbstractContainerScreen<M> {
    private static final int PANEL_EDGE = 0xFF14161A, PANEL_BG = 0xFF2B2F38, PANEL_LIGHT = 0xFF464C59;
    private static final int SLOT_EDGE = 0xFF111215, SLOT_BG = 0xFF3A3F4A, CARD_HINT = 0x40FFFFFF;
    /** The panel, relative to the window: it overlaps the window's right edge a little so it looks attached. */
    public static final int PANEL_X = 174, PANEL_Y = 4, PANEL_W = 32, PANEL_H = 48;
    /** The I/O tab (closed) and panel (open), relative to the window: left of it, tucked 2 px under its edge. */
    public static final int IO_TAB_X = -22, IO_TAB_Y = 4, IO_TAB = 24;
    public static final int IO_X = -64, IO_Y = 4, IO_W = 66, IO_H = 82, IO_GRID_X = 6, IO_GRID_Y = 24, IO_CELL = 18;
    /** Where each face sits in the panel's 3x3 grid (column, row), as seen from the machine's front. */
    private static final int[][] IO_CELLS = new int[com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.values().length][];
    static {
        IO_CELLS[com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.TOP.ordinal()] = new int[] {1, 0};
        IO_CELLS[com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.LEFT.ordinal()] = new int[] {0, 1};
        IO_CELLS[com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.FRONT.ordinal()] = new int[] {1, 1};
        IO_CELLS[com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.RIGHT.ordinal()] = new int[] {2, 1};
        IO_CELLS[com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.BACK.ordinal()] = new int[] {0, 2};
        IO_CELLS[com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.BOTTOM.ordinal()] = new int[] {1, 2};
    }
    private static final net.minecraft.world.item.ItemStack IO_ICON = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.HOPPER);
    /** Whether the I/O panel is open: remembered between windows while the game runs. */
    private static boolean ioOpen;

    protected MachineScreen(M menu, Inventory inventory, Component title, int width, int height) {
        super(menu, inventory, title, width, height);
    }

    /** Whether this window shows the I/O tab. */
    protected boolean hasIoPanel() {
        return menu.sideConfig() != null;
    }

    /** Opens or closes the I/O panel (the test harness uses it for screenshots). */
    public static void setIoOpen(boolean open) {
        ioOpen = open;
    }

    /** The I/O tab or open panel in screen coordinates (for JEI to keep its lists clear of it), or null without one. */
    public Rect2i ioPanelArea() {
        if (!hasIoPanel()) return null;
        return ioOpen ? new Rect2i(leftPos + IO_X, topPos + IO_Y, IO_W, IO_H) : new Rect2i(leftPos + IO_TAB_X, topPos + IO_TAB_Y, IO_TAB, IO_TAB);
    }

    private boolean inIoArea(double mouseX, double mouseY) {
        Rect2i area = ioPanelArea();
        return area != null && mouseX >= area.getX() && mouseX < area.getX() + area.getWidth()
                && mouseY >= area.getY() && mouseY < area.getY() + area.getHeight();
    }

    /** The face under the mouse in the open I/O panel, or null. */
    private com.jax3.barelyfunctionalcontraptions.blockentity.@org.jspecify.annotations.Nullable RelativeSide ioCellAt(double mouseX, double mouseY) {
        if (!ioOpen || !hasIoPanel()) return null;
        for (var side : com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.values()) {
            int cx = leftPos + IO_X + IO_GRID_X + IO_CELLS[side.ordinal()][0] * IO_CELL, cy = topPos + IO_Y + IO_GRID_Y + IO_CELLS[side.ordinal()][1] * IO_CELL;
            if (mouseX >= cx && mouseX < cx + IO_CELL && mouseY >= cy && mouseY < cy + IO_CELL) return side;
        }
        return null;
    }

    /** Whether the mouse is on the hopper icon that opens and closes the panel. */
    private boolean onIoToggle(double mouseX, double mouseY) {
        if (!hasIoPanel()) return false;
        int x = leftPos + (ioOpen ? IO_X : IO_TAB_X), y = topPos + (ioOpen ? IO_Y : IO_TAB_Y);
        return mouseX >= x && mouseX < x + IO_TAB && mouseY >= y && mouseY < y + IO_TAB - 2;
    }

    /** The item of the block beside {@code side}, for its cell; empty for air or a block without one. */
    private net.minecraft.world.item.ItemStack neighbour(com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide side) {
        var pos = menu.machinePos();
        if (pos == null || minecraft == null || minecraft.level == null) return net.minecraft.world.item.ItemStack.EMPTY;
        var state = minecraft.level.getBlockState(pos.relative(side.toDirection(menu.machineFacing())));
        return state.isAir() ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(state.getBlock().asItem());
    }

    private void extractIoPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        var sides = menu.sideConfig();
        if (sides == null) return;
        if (!ioOpen) {
            int x = leftPos + IO_TAB_X, y = topPos + IO_TAB_Y;
            graphics.fill(x, y, x + IO_TAB, y + IO_TAB, PANEL_EDGE);
            graphics.fill(x + 1, y + 1, x + IO_TAB, y + IO_TAB - 1, PANEL_BG);
            graphics.fill(x + 1, y + 1, x + IO_TAB, y + 2, PANEL_LIGHT);
            graphics.fakeItem(IO_ICON, x + 4, y + 4);
            return;
        }
        int x = leftPos + IO_X, y = topPos + IO_Y;
        graphics.fill(x, y, x + IO_W, y + IO_H, PANEL_EDGE);
        graphics.fill(x + 1, y + 1, x + IO_W, y + IO_H - 1, PANEL_BG);
        graphics.fill(x + 1, y + 1, x + IO_W, y + 2, PANEL_LIGHT);
        graphics.fakeItem(IO_ICON, x + 4, y + 4);
        graphics.text(font, Component.translatable("gui.barelyfunctionalcontraptions.io.short"), x + 23, y + 8, 0xFFE0E0E0, false);
        var hovered = ioCellAt(mouseX, mouseY);
        for (var side : com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide.values()) {
            int cx = x + IO_GRID_X + IO_CELLS[side.ordinal()][0] * IO_CELL, cy = y + IO_GRID_Y + IO_CELLS[side.ordinal()][1] * IO_CELL;
            graphics.fill(cx, cy, cx + IO_CELL, cy + IO_CELL, SLOT_EDGE);
            graphics.fill(cx + 1, cy + 1, cx + IO_CELL - 1, cy + IO_CELL - 1, sides.get(side).color());
            var block = neighbour(side);
            if (!block.isEmpty()) graphics.fakeItem(block, cx + 1, cy + 1);
            if (side == hovered) graphics.outline(cx, cy, IO_CELL, IO_CELL, 0xFFFFFFFF);
        }
    }

    /** The upgrade panel in screen coordinates (for JEI to keep its item list clear of it), or null without one. */
    public Rect2i upgradePanelArea() {
        return menu.hasUpgradeSlots() ? new Rect2i(leftPos + PANEL_X, topPos + PANEL_Y, PANEL_W, PANEL_H) : null;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        extractIoPanel(graphics, mouseX, mouseY);
        if (!menu.hasUpgradeSlots()) return;
        int x = leftPos + PANEL_X, y = topPos + PANEL_Y;
        graphics.fill(x, y, x + PANEL_W, y + PANEL_H, PANEL_EDGE);
        graphics.fill(x + 1, y + 1, x + PANEL_W - 1, y + PANEL_H - 1, PANEL_BG);
        graphics.fill(x + 1, y + 1, x + PANEL_W - 1, y + 2, PANEL_LIGHT);
        for (Slot slot : menu.slots) {
            if (!menu.isUpgradeSlot(slot)) continue;
            int sx = leftPos + slot.x - 1, sy = topPos + slot.y - 1;
            graphics.fill(sx, sy, sx + 18, sy + 18, SLOT_EDGE);
            graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, SLOT_BG);
            if (!slot.hasItem()) {
                // A faint card outline where one goes.
                graphics.fill(sx + 5, sy + 3, sx + 13, sy + 4, CARD_HINT);
                graphics.fill(sx + 5, sy + 14, sx + 13, sy + 15, CARD_HINT);
                graphics.fill(sx + 4, sy + 4, sx + 5, sy + 14, CARD_HINT);
                graphics.fill(sx + 13, sy + 4, sx + 14, sy + 14, CARD_HINT);
            }
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (hoveredSlot != null && menu.isUpgradeSlot(hoveredSlot) && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            graphics.setComponentTooltipForNextFrame(font, List.of(
                    Component.translatable("gui.barelyfunctionalcontraptions.upgrade_slot"),
                    Component.translatable("gui.barelyfunctionalcontraptions.upgrade_slot.desc").withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
        var sides = menu.sideConfig();
        if (sides == null) return;
        String key = "gui.barelyfunctionalcontraptions.io.";
        var side = ioCellAt(mouseX, mouseY);
        if (side != null) {
            var mode = sides.get(side);
            List<Component> lines = new java.util.ArrayList<>();
            lines.add(Component.translatable(key + "face", Component.translatable(key + "side." + side.name().toLowerCase(java.util.Locale.ROOT)),
                    Component.translatable(key + "mode." + mode.key()).withColor(mode.color())));
            lines.add(Component.translatable(key + "mode." + mode.key() + ".desc").withStyle(ChatFormatting.GRAY));
            var block = neighbour(side);
            if (!block.isEmpty()) lines.add(Component.translatable(key + "next_to", block.getHoverName()).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable(key + "click").withStyle(ChatFormatting.DARK_GRAY));
            graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        } else if (onIoToggle(mouseX, mouseY)) {
            graphics.setComponentTooltipForNextFrame(font, List.of(Component.translatable(key + "title"),
                    Component.translatable(key + (ioOpen ? "close" : "open")).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        // Buttons: this version's numbering (InputConstants), not GLFW's.
        boolean left = event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
        boolean right = event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT;
        if ((left || right) && menu.getCarried().isEmpty() && minecraft != null && inIoArea(event.x(), event.y())) {
            var side = ioCellAt(event.x(), event.y());
            if (side != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MachineMenu.sideButton(side, right));
            } else if (left && onIoToggle(event.x(), event.y())) {
                ioOpen = !ioOpen;
            } else {
                return true; // the panel's background: nothing
            }
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        if (inIoArea(mouseX, mouseY)) return false;
        if (menu.hasUpgradeSlots() && mouseX >= left + PANEL_X && mouseX < left + PANEL_X + PANEL_W
                && mouseY >= top + PANEL_Y && mouseY < top + PANEL_Y + PANEL_H) return false;
        return super.hasClickedOutside(mouseX, mouseY, left, top);
    }
}
