package com.jax3.barelyfunctionalcontraptions.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

/** Client calls that differ between the Minecraft versions the mod builds for (Minecraft 26.3). Client only. */
public final class McClient {
    private McClient() {}

    /** Draws a model tinted {@code tint} (ARGB) with the given render type. */
    public static <S> void submitTintedModel(OrderedSubmitNodeCollector collector, Model<? super S> model, S state, PoseStack poseStack,
                                             RenderType renderType, int light, int overlay, int tint, int outlineColor) {
        collector.submitModel(model, state, poseStack, renderType, light, overlay, tint, null, outlineColor);
    }

    /** Moves the mouse to window pixel ({@code x}, {@code y}), as the window would (dev harness). */
    public static void mouseMove(Minecraft mc, long handle, double x, double y) {
        mc.mouseHandler.onMove(handle, x, y, 0, 0);
    }

    /**
     * Holds or lets go of left Shift for code that asks the keyboard state (dev harness). 26.3 reads SDL's key-state
     * array, which this writes (scancode 225). Returns whether Shift reads as held
     * (at once on 26.3; on 26.2 and 26.1 only from the next event poll).
     */
    public static boolean holdShift(Minecraft mc, boolean down) {
        var state = org.lwjgl.sdl.SDLKeyboard.SDL_GetKeyboardState();
        if (state != null) state.put(225, (byte) (down ? 1 : 0));
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(225);
    }

    /** Presses (1) or releases (0) a mouse button, as the window would (dev harness). */
    public static void mouseButton(Minecraft mc, long handle, MouseButtonInfo button, int action) {
        mc.mouseHandler.onButton(handle, button, action);
    }

    /** The screen that's open, or null. */
    public static net.minecraft.client.gui.screens.@org.jspecify.annotations.Nullable Screen screen(Minecraft mc) {
        return mc.gui.screen();
    }

    /** Opens {@code screen}, or closes the open one when it's null. */
    public static void setScreen(Minecraft mc, net.minecraft.client.gui.screens.@org.jspecify.annotations.Nullable Screen screen) {
        mc.gui.setScreen(screen);
    }

    /** Clears the toasts in the corner (dev harness). */
    public static void clearToasts(Minecraft mc) {
        mc.gui.toastManager().clear();
    }

    /** Clears the chat (dev harness). */
    public static void clearChat(Minecraft mc) {
        mc.gui.hud.getChat().clearMessages(false);
    }

    /** Hides or shows the HUD, as F1 does (dev harness). */
    public static void setHudHidden(Minecraft mc, boolean hidden) {
        if (mc.gui.hud.isHidden() != hidden) mc.gui.hud.toggle();
    }

    /** The window's main render target (dev harness screenshots). */
    public static com.mojang.blaze3d.pipeline.RenderTarget mainTarget(Minecraft mc) {
        return mc.gameRenderer.mainRenderTarget();
    }

    /** The packed block and sky light at {@code pos}, for drawing something lit as that spot is. */
    public static int lightAt(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        return net.minecraft.util.LightCoordsUtil.getLightCoords(level, pos);
    }
}
