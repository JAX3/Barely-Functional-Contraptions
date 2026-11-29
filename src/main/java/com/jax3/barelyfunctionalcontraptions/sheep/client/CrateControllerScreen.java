package com.jax3.barelyfunctionalcontraptions.sheep.client;

import com.jax3.barelyfunctionalcontraptions.sheep.menu.CrateControllerMenu;
import com.jax3.barelyfunctionalcontraptions.sheep.network.CrateControllerSyncPayload;
import com.jax3.barelyfunctionalcontraptions.sheep.network.CrateControllerSyncPayload.Entry;
import com.jax3.barelyfunctionalcontraptions.util.Numbers;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

/**
 * Window of the Crate Controller: how full its store is, then a page of its crates, 32 at a time. Each shows the item
 * it holds, how many and a bar for how full it is; a padlock corner for locked, a strap for strapped, and a red edge
 * for a full unstrapped crate that may burst. Click a crate to lock or unlock it. Drawn in the slate machine style.
 */
public class CrateControllerScreen extends AbstractContainerScreen<CrateControllerMenu> {
    private static final int W = 176, H = 162;
    private static final int COLS = 8, ROWS = 4, PER_PAGE = COLS * ROWS, CELL_W = 20, CELL_H = 24, GRID_X = 8, GRID_Y = 42;
    private static final int NAV_Y = 144, PREV_X = 8, NEXT_X = 156, NAV_SIZE = 12;
    private static final int EDGE = 0xFF17181C, PANEL = 0xFF2C2E36, PANEL_LIGHT = 0xFF464C59, SLOT_EDGE = 0xFF111215, SLOT_BG = 0xFF3A3F4A;
    private static final int TEXT = 0xFFDFE4F5, TEXT_DIM = 0xFFAEB4C6, WOOL = 0xFFE8C98A, FILL = 0xFFC9A15A, FILL_FULL = 0xFFE8B23A;
    private static final int LOCK = 0xFFFFD25A, STRAP = 0xFF8A5A2B, RISK = 0xFFE35D5D, BULGE = 0xFFE8B23A, HOVER = 0x40FFFFFF;

    private int page;

    public CrateControllerScreen(CrateControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, W, H);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    private List<Entry> crates() {
        return menu.view().crates();
    }

    private int pages() {
        return Math.max(1, (crates().size() + PER_PAGE - 1) / PER_PAGE);
    }

    /** The index of the crate under the mouse, or -1. */
    private int cellAt(double mouseX, double mouseY) {
        double gx = mouseX - leftPos - GRID_X, gy = mouseY - topPos - GRID_Y;
        if (gx < 0 || gy < 0) return -1;
        int col = (int) (gx / CELL_W), row = (int) (gy / CELL_H);
        if (col >= COLS || row >= ROWS || gx % CELL_W >= 18 || gy % CELL_H >= 21) return -1;
        int index = page * PER_PAGE + row * COLS + col;
        return index < crates().size() ? index : -1;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        int x = leftPos, y = topPos;
        g.fill(x, y, x + W, y + H, EDGE);
        g.fill(x + 1, y + 1, x + W - 1, y + H - 1, PANEL);
        g.fill(x + 1, y + 1, x + W - 1, y + 2, PANEL_LIGHT);
        g.fill(x + 6, y + 38, x + W - 6, y + 39, PANEL_LIGHT);
        page = Math.min(page, pages() - 1);
        int hovered = cellAt(mouseX, mouseY);
        List<Entry> crates = crates();
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            int cx = x + GRID_X + (i % COLS) * CELL_W, cy = y + GRID_Y + (i / COLS) * CELL_H;
            g.fill(cx, cy, cx + 18, cy + 18, SLOT_EDGE);
            g.fill(cx + 1, cy + 1, cx + 17, cy + 17, SLOT_BG);
            if (index >= crates.size()) continue;
            Entry crate = crates.get(index);
            if (crate.has(CrateControllerSyncPayload.RISKY)) {
                g.outline(cx - 1, cy - 1, 20, 20, RISK);
            } else if (crate.has(CrateControllerSyncPayload.BULGING)) {
                g.outline(cx - 1, cy - 1, 20, 20, BULGE);
            }
            if (!crate.item().isEmpty()) g.fakeItem(crate.item(), cx + 1, cy + 1);
            // Fill bar under the slot.
            g.fill(cx, cy + 19, cx + 18, cy + 21, SLOT_EDGE);
            int bar = crate.capacity() <= 0 ? 0 : (int) Math.ceil(18.0 * crate.count() / crate.capacity());
            if (bar > 0) g.fill(cx, cy + 19, cx + Math.min(18, bar), cy + 21, bar >= 18 ? FILL_FULL : FILL);
            if (crate.has(CrateControllerSyncPayload.LOCKED)) {
                g.fill(cx + 13, cy + 1, cx + 17, cy + 5, LOCK);
                g.fill(cx + 14, cy + 2, cx + 16, cy + 3, SLOT_BG);
            }
            if (crate.has(CrateControllerSyncPayload.STRAPPED)) g.fill(cx + 1, cy + 8, cx + 17, cy + 9, STRAP);
            if (index == hovered) g.fill(cx + 1, cy + 1, cx + 17, cy + 17, HOVER);
        }
        // Page arrows.
        if (pages() > 1) {
            arrow(g, x + PREV_X, y + NAV_Y, page > 0, mouseX, mouseY, "<");
            arrow(g, x + NEXT_X, y + NAV_Y, page < pages() - 1, mouseX, mouseY, ">");
        }
    }

    private void arrow(GuiGraphicsExtractor g, int ax, int ay, boolean enabled, int mouseX, int mouseY, String label) {
        boolean hover = enabled && mouseX >= ax && mouseX < ax + NAV_SIZE && mouseY >= ay && mouseY < ay + NAV_SIZE;
        g.fill(ax, ay, ax + NAV_SIZE, ay + NAV_SIZE, EDGE);
        g.fill(ax + 1, ay + 1, ax + NAV_SIZE - 1, ay + NAV_SIZE - 1, hover ? PANEL_LIGHT : SLOT_BG);
        g.text(font, label, ax + (NAV_SIZE - font.width(label)) / 2 + 1, ay + 2, enabled ? TEXT : TEXT_DIM, false);
    }

    /** A count that fits a slot (three characters at most): 999 → "999", 1287 → "1k", 2048 → "2k". The tooltip has the exact count. */
    static String compact(int n) {
        return n < 1000 ? String.valueOf(n) : (n / 1000) + "k";
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, titleLabelX, titleLabelY, TEXT, false);
        CrateControllerSyncPayload view = menu.view();
        long stored = 0, capacity = 0;
        int empty = 0, risky = 0;
        for (Entry crate : view.crates()) {
            stored += crate.count();
            capacity += crate.capacity();
            if (crate.item().isEmpty()) empty++;
            if (crate.has(CrateControllerSyncPayload.RISKY)) risky++;
        }
        int percent = capacity <= 0 ? 0 : (int) (100 * stored / capacity);
        centred(g, Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.crates", view.crates().size(), view.maxCrates(), percent), 17, WOOL);
        centred(g, Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.items", Numbers.grouped(stored), Numbers.grouped(capacity), empty), 27, TEXT_DIM);
        // Counts on the cells.
        List<Entry> crates = view.crates();
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            if (index >= crates.size()) break;
            Entry crate = crates.get(index);
            if (crate.count() <= 0) continue;
            String count = compact(crate.count());
            int cx = GRID_X + (i % COLS) * CELL_W, cy = GRID_Y + (i / COLS) * CELL_H;
            g.text(font, count, cx + 18 - font.width(count), cy + 10, TEXT, true);
        }
        // Bottom line: the page, then anything wrong.
        List<Component> warnings = new ArrayList<>();
        if (risky > 0) warnings.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.risky", risky).withColor(RISK));
        if (view.missing() > 0) warnings.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.missing", view.missing()).withColor(BULGE));
        if (view.taken() > 0) warnings.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.taken", view.taken()).withColor(BULGE));
        Component bottom;
        if (crates.isEmpty()) {
            bottom = Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.none").withColor(TEXT_DIM);
        } else if (!warnings.isEmpty()) {
            var line = Component.empty();
            for (int i = 0; i < warnings.size(); i++) {
                if (i > 0) line.append(Component.literal(" · ").withColor(TEXT_DIM));
                line.append(warnings.get(i));
            }
            bottom = line;
        } else {
            bottom = Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.page", page + 1, pages()).withColor(TEXT_DIM);
        }
        centred(g, bottom, NAV_Y + 2, TEXT_DIM);
    }

    private void centred(GuiGraphicsExtractor g, Component text, int y, int color) {
        g.text(font, text, (imageWidth - font.width(text)) / 2, y, color, false);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.extractTooltip(g, mouseX, mouseY);
        int index = cellAt(mouseX, mouseY);
        if (index < 0) return;
        Entry crate = crates().get(index);
        List<Component> lines = new ArrayList<>();
        lines.add(crate.item().isEmpty() ? Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.empty")
                : crate.item().getHoverName());
        lines.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.count",
                Numbers.grouped(crate.count()), Numbers.grouped(crate.capacity())).withStyle(ChatFormatting.GRAY));
        if (crate.has(CrateControllerSyncPayload.LOCKED)) lines.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.locked").withColor(LOCK));
        if (crate.has(CrateControllerSyncPayload.STRAPPED)) lines.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.strapped").withStyle(ChatFormatting.GRAY));
        if (crate.has(CrateControllerSyncPayload.RISKY)) lines.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.may_burst").withColor(RISK));
        else if (crate.has(CrateControllerSyncPayload.BULGING)) lines.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.bulging").withColor(BULGE));
        var p = crate.pos();
        lines.add(Component.translatable("gui.barelyfunctionalcontraptions.crate_controller.at", p.getX(), p.getY(), p.getZ()).withStyle(ChatFormatting.DARK_GRAY));
        if (!crate.item().isEmpty()) {
            lines.add(Component.translatable(crate.has(CrateControllerSyncPayload.LOCKED)
                    ? "gui.barelyfunctionalcontraptions.crate_controller.click_unlock"
                    : "gui.barelyfunctionalcontraptions.crate_controller.click_lock").withStyle(ChatFormatting.DARK_GRAY));
        }
        g.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && minecraft != null) {
            double mx = event.x(), my = event.y();
            if (pages() > 1 && isHovering(PREV_X, NAV_Y, NAV_SIZE, NAV_SIZE, mx, my) && page > 0) {
                page--;
                click();
                return true;
            }
            if (pages() > 1 && isHovering(NEXT_X, NAV_Y, NAV_SIZE, NAV_SIZE, mx, my) && page < pages() - 1) {
                page++;
                click();
                return true;
            }
            int index = cellAt(mx, my);
            if (index >= 0 && !crates().get(index).item().isEmpty() && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
                click();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void click() {
        if (minecraft != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
