package com.jax3.barelyfunctionalcontraptions.client;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.blockentity.MachineReports.Level;
import com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity.Status;
import com.jax3.barelyfunctionalcontraptions.menu.TidalBasinMenu;
import com.jax3.barelyfunctionalcontraptions.util.Numbers;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Window of the Tidal Basin, drawn in flat panels: across the top, the day's tide as water under a wave (two highs, at
 * noon and midnight; its height swelled or shrunk by the moon), with a marker at the time now; below it, what it makes
 * and the moon; then its Tide sheep (a pip for each) and its pool; its buffer; and the status lamp and line. Top right:
 * show or hide the pool.
 */
public class TidalBasinScreen extends MachineScreen<TidalBasinMenu> {
    /** The area button's art, shared with the Snow Sheep Chiller's window. */
    private static final Identifier BUTTON_TEXTURE = BarelyFunctionalContraptions.id("textures/gui/chiller.png");
    private static final int BUTTON_U = 176, BUTTON_V = 146, AREA_X = 154, AREA_Y = 4, BUTTON_SIZE = 16;
    private static final int BG = 0xFF2C2E36, EDGE = 0xFF17181C, PANEL = 0xFF23252C, SLOT = 0xFF3A3D47, SLOT_EDGE = 0xFF111215;
    private static final int TEXT = 0xFFDFE4F5, DIM = 0xFFAEB4C6, SEA = 0xFF3FA6E0, SEA_LIGHT = 0xFF8FD3FF, SEA_DARK = 0xFF16405C;
    private static final int SKY = 0xFF1B1E26, MOON = 0xFFF2EBC9, MOON_DARK = 0xFF3B3F4C, AMBER = 0xFFE8B23A;
    private static final int CHART_X = 8, CHART_Y = 20, CHART_W = 160, CHART_H = 44;
    private static final int POWER_Y = 78, SHEEP_Y = 92, POOL_X = 92, POOL_W = 50, BUFFER_Y = 106, LAMP_X = 8, LAMP_Y = 120;
    private static final int MOON_X = 124, MOON_R = 5;
    /** The chart's height for one unit of tide at a quarter moon, in pixels (a full moon's swing reaches the edges). */
    private static final float WAVE = (CHART_H / 2F - 3) / 1.5F;

    public TidalBasinScreen(TidalBasinMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 134);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 8;
        addRenderableWidget(new AreaToggleButton(leftPos + AREA_X, topPos + AREA_Y, BUTTON_TEXTURE, BUTTON_U, BUTTON_V,
                menu::isShowingArea, TidalBasinBlockEntity.AREA_COLOR, menu.containerId, TidalBasinMenu.BUTTON_AREA));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, EDGE);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, BG);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + 3, SEA_DARK);
        graphics.fill(x + 5, y + 16, x + imageWidth - 5, y + imageHeight - 5, PANEL);

        // The day's tide: water under a wave, high at noon and midnight, its height by the moon; the time now marked.
        int cx = x + CHART_X, cy = y + CHART_Y, mid = cy + CHART_H / 2;
        graphics.fill(cx - 1, cy - 1, cx + CHART_W + 1, cy + CHART_H + 1, SLOT_EDGE);
        graphics.fill(cx, cy, cx + CHART_W, cy + CHART_H, SKY);
        double moon = TidalBasinBlockEntity.moonFactor(menu.getMoon());
        boolean flat = menu.getDayPos() < 0;
        for (int i = 0; i < CHART_W; i++) {
            float tide = flat ? 0 : TidalBasinBlockEntity.tide((long) i * TidalBasinBlockEntity.DAY / CHART_W);
            int top = Math.round(mid - (float) (WAVE * moon * tide));
            graphics.fill(cx + i, top, cx + i + 1, top + 1, SEA_LIGHT);
            graphics.fill(cx + i, top + 1, cx + i + 1, cy + CHART_H, i % 2 == 0 ? SEA : 0xFF3A9AD3);
        }
        graphics.fill(cx, mid, cx + CHART_W, mid + 1, 0x60FFFFFF); // its average
        if (!flat) {
            int now = cx + menu.getDayPos() * CHART_W / TidalBasinBlockEntity.DAY;
            int level = Math.round(mid - WAVE * (float) moon * menu.getTide());
            graphics.fill(now, cy, now + 1, cy + CHART_H, 0xC0FFFFFF);
            graphics.fill(now - 2, level - 2, now + 3, level + 3, SLOT_EDGE);
            graphics.fill(now - 1, level - 1, now + 2, level + 2, AMBER);
        }

        // The moon: lit from the right as it waxes, from the left as it wanes.
        int mx = x + MOON_X, my = y + POWER_Y + 4;
        int phase = Math.floorMod(menu.getMoon(), 8);
        float lit = (float) ((1 + Math.cos(phase * Math.PI / 4)) / 2);
        for (int dy = -MOON_R; dy <= MOON_R; dy++) {
            for (int dx = -MOON_R; dx <= MOON_R; dx++) {
                if (dx * dx + dy * dy > MOON_R * MOON_R + 1) continue;
                float u = dx / (float) MOON_R;
                boolean on = phase == 0 || (phase < 4 ? u <= -1 + 2 * lit : phase > 4 && u >= 1 - 2 * lit);
                graphics.fill(mx + dx, my + dy, mx + dx + 1, my + dy + 1, on ? MOON : MOON_DARK);
            }
        }

        // Its Tide sheep: a pip for each that could count, lit for those swimming.
        for (int i = 0; i < menu.getMaxSheep(); i++) {
            int px = x + 8 + i * 10;
            graphics.fill(px, y + SHEEP_Y, px + 8, y + SHEEP_Y + 6, SLOT_EDGE);
            graphics.fill(px + 1, y + SHEEP_Y + 1, px + 7, y + SHEEP_Y + 5, i < menu.getSheep() ? SEA : SLOT);
        }
        // Its pool: a bar up to a full-size pool, the least it needs marked.
        bar(graphics, x + POOL_X, y + SHEEP_Y, POOL_W, Math.min(1F, menu.getPool() / (float) TidalBasinBlockEntity.FULL_POOL), SEA);
        int min = Math.round(POOL_W * 18F / TidalBasinBlockEntity.FULL_POOL);
        graphics.fill(x + POOL_X + min, y + SHEEP_Y - 1, x + POOL_X + min + 1, y + SHEEP_Y + 7, DIM);
        // Its buffer.
        bar(graphics, x + 8, y + BUFFER_Y, 100, menu.getBufferPercent() / 100F, menu.getBufferPercent() >= 100 ? AMBER : 0xFF55D66B);

        // The status lamp.
        graphics.fill(x + LAMP_X, y + LAMP_Y, x + LAMP_X + 6, y + LAMP_Y + 6, SLOT_EDGE);
        graphics.fill(x + LAMP_X + 1, y + LAMP_Y + 1, x + LAMP_X + 5, y + LAMP_Y + 5, level(menu.getStatus()).color);
    }

    private static void bar(GuiGraphicsExtractor graphics, int x, int y, int w, float fill, int colour) {
        graphics.fill(x, y, x + w, y + 6, SLOT_EDGE);
        int f = Math.round((w - 2) * Math.clamp(fill, 0F, 1F));
        if (f > 0) graphics.fill(x + 1, y + 1, x + 1 + f, y + 5, colour);
    }

    private static Level level(Status status) {
        return switch (status) {
            case FLOWING -> Level.RUNNING;
            case FULL, NO_SHEEP -> Level.WAITING;
            default -> Level.PROBLEM;
        };
    }

    private Component statusText() {
        return Component.translatable("status_panel.barelyfunctionalcontraptions.state." + menu.getStatus().name().toLowerCase(Locale.ROOT));
    }

    private Component moonText() {
        return Component.translatable("gui.barelyfunctionalcontraptions.tidal_basin.moon." + Math.floorMod(menu.getMoon(), 8));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        String key = "gui.barelyfunctionalcontraptions.tidal_basin.";
        graphics.text(font, title, titleLabelX, 6, TEXT, false);
        // Under the chart: when the tides come.
        String[] marks = {"dawn", "noon", "dusk", "midnight"};
        for (int i = 0; i < 4; i++) {
            Component mark = Component.translatable(key + "time." + marks[i]);
            int at = CHART_X + i * CHART_W / 4;
            graphics.text(font, mark, i == 0 ? at : at - font.width(mark) / 2, CHART_Y + CHART_H + 2, DIM, false);
        }
        graphics.text(font, Numbers.grouped(menu.getGenerating()) + " FE/t", 8, POWER_Y, menu.getGenerating() > 0 ? SEA_LIGHT : DIM, false);
        String swing = "×" + String.format(Locale.ROOT, "%.1f", TidalBasinBlockEntity.moonFactor(menu.getMoon()));
        graphics.text(font, swing, MOON_X + MOON_R + 4, POWER_Y, MOON, false);
        graphics.text(font, menu.getSheep() + " / " + menu.getMaxSheep(), 8 + menu.getMaxSheep() * 10 + 2, SHEEP_Y - 1,
                menu.getSheep() > 0 ? SEA_LIGHT : DIM, false);
        graphics.text(font, Integer.toString(menu.getPool()), POOL_X + POOL_W + 3, SHEEP_Y - 1, DIM, false);
        graphics.text(font, menu.getBufferPercent() + "%", 112, BUFFER_Y - 1, DIM, false);
        graphics.text(font, statusText(), LAMP_X + 10, LAMP_Y - 1, level(menu.getStatus()).color, false);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (!menu.getCarried().isEmpty()) return;
        String key = "gui.barelyfunctionalcontraptions.tidal_basin.";
        List<Component> lines = new ArrayList<>();
        if (isHovering(CHART_X, CHART_Y, CHART_W, CHART_H + 11, mouseX, mouseY)) {
            if (menu.getDayPos() < 0) {
                lines.add(Component.translatable(key + "tide.flat"));
            } else {
                lines.add(Component.translatable(key + TidalBasinBlockEntity.tideKey(menu.getDayPos())).withColor(SEA_LIGHT));
            }
            lines.add(Component.translatable(key + "tide.desc").withStyle(ChatFormatting.GRAY));
        } else if (isHovering(MOON_X - MOON_R - 1, POWER_Y - 2, 40, 13, mouseX, mouseY)) {
            lines.add(moonText().copy().withColor(MOON));
            lines.add(Component.translatable(key + "moon.desc", String.format(Locale.ROOT, "%.1f", TidalBasinBlockEntity.moonFactor(menu.getMoon())))
                    .withStyle(ChatFormatting.GRAY));
        } else if (isHovering(8, POWER_Y - 1, 100, 10, mouseX, mouseY)) {
            lines.add(Component.translatable(key + "power", Numbers.grouped(menu.getGenerating())).withColor(SEA_LIGHT));
            lines.add(Component.translatable(key + "power.desc").withStyle(ChatFormatting.GRAY));
        } else if (isHovering(8, SHEEP_Y - 2, 80, 10, mouseX, mouseY)) {
            lines.add(Component.translatable(key + "sheep", menu.getSheep(), menu.getMaxSheep()).withColor(SEA_LIGHT));
            lines.add(Component.translatable(key + "sheep.desc").withStyle(ChatFormatting.GRAY));
        } else if (isHovering(POOL_X, SHEEP_Y - 2, 76, 10, mouseX, mouseY)) {
            lines.add(Component.translatable(key + "pool", menu.getPool()));
            lines.add(Component.translatable(key + "pool.desc", TidalBasinBlockEntity.FULL_POOL).withStyle(ChatFormatting.GRAY));
        } else if (isHovering(8, BUFFER_Y - 2, 130, 10, mouseX, mouseY)) {
            lines.add(Component.translatable(key + "buffer", menu.getBufferPercent()));
            lines.add(Component.translatable(key + "buffer.desc").withStyle(ChatFormatting.GRAY));
        } else if (isHovering(LAMP_X, LAMP_Y - 2, 130, 10, mouseX, mouseY)) {
            lines.add(statusText().copy().withColor(level(menu.getStatus()).color));
            lines.add(Component.translatable(key + "status." + menu.getStatus().name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GRAY));
        } else if (isHovering(AREA_X, AREA_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            lines.add(Component.translatable(menu.isShowingArea() ? "gui.barelyfunctionalcontraptions.area.shown" : "gui.barelyfunctionalcontraptions.area.hidden"));
            lines.add(Component.translatable("gui.barelyfunctionalcontraptions.area.click").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (!lines.isEmpty()) graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
    }
}
