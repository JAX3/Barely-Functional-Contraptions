package com.jax3.barelyfunctionalcontraptions.sheep.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * A 16x16 button with an item icon that runs something on the client, in the same style as {@link AreaToggleButton}
 * (its background from the window's texture at (u, v), hovered at (u + 16, v)).
 */
public class IconButton extends AbstractButton {
    public static final int SIZE = 16;

    private final Identifier texture;
    private final int u, v;
    private final ItemStack icon;
    private final Runnable action;

    public IconButton(int x, int y, Identifier texture, int u, int v, ItemStack icon, Component message, Runnable action) {
        super(x, y, SIZE, SIZE, message);
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.icon = icon;
        this.action = action;
        setTooltip(Tooltip.create(message));
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), u + (isHoveredOrFocused() ? SIZE : 0), v, SIZE, SIZE, 256, 256);
        graphics.fakeItem(icon, getX(), getY());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
