package com.jax3.barelyfunctionalcontraptions.client;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.entity.GlitchSheep;
import com.jax3.barelyfunctionalcontraptions.entity.GlitchState;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.animal.sheep.Sheep;

/**
 * The Glitch sheep's look: it glitches, like a sheep the game can't quite pin down. Every tenth of a second, at
 * random, it jumps a few pixels sideways, its head snaps round, its legs jerk into another stride, its body twists, it
 * pops bigger or smaller or drops out of the frame altogether, and magenta-and-black missing-texture patches flash in
 * its fleece and on its skin. It gets much worse in the three seconds before it blinks out.
 *
 * <p>Observed by a Herd Counter ({@link GlitchSheep#looksObserved}) it renders clean and still. Client only: all of
 * it is applied to the render state, so the sheep itself (and its hitbox) never moves. Off with the client config
 * {@code glitchSheepEffects}.</p>
 */
public final class GlitchSheepLook {
    private GlitchSheepLook() {}

    /** Which patch frame to draw (0-3 sparse, 4-7 dense); absent when it isn't glitching. */
    public static final ContextKey<Integer> PATCHES = new ContextKey<>(BarelyFunctionalContraptions.id("glitch_patches"));

    static final Identifier[] WOOL = frames("wool");
    static final Identifier[] SKIN = frames("skin");

    /** Chance per tenth of a second of each jolt, and how much it rises just before a blink. */
    private static final float BASE_RATE = 0.16F, PRE_BLINK_RATE = 0.5F;
    /** How long before a blink it starts getting worse, in ticks. */
    private static final float PRE_BLINK_TICKS = 60F;

    private static Identifier[] frames(String layer) {
        Identifier[] out = new Identifier[8];
        for (int i = 0; i < 8; i++) out[i] = BarelyFunctionalContraptions.id("textures/entity/sheep/glitch_patches_" + layer + "_" + i + ".png");
        return out;
    }

    public static void extract(Sheep sheep, SheepRenderState state) {
        if (state.isInvisible || !GlitchSheep.isGlitchSheep(sheep) || !ModConfigs.getBool(ModConfigs.CLIENT.glitchSheepEffects)) return;
        long now = sheep.level().getGameTime();
        GlitchState glitch = GlitchSheep.state(sheep);
        if (glitch.isGone() || GlitchSheep.looksObserved(sheep, now)) return;
        float pre = glitch.nextBlink() > 0 ? Mth.clamp(1F - (glitch.nextBlink() - now) / PRE_BLINK_TICKS, 0F, 1F) : 0F;
        float rate = BASE_RATE + PRE_BLINK_RATE * pre;
        int seed = sheep.getId();
        int k = Mth.floor(state.ageInTicks / 2F);

        boolean jumped = roll(seed, k, 1) < rate;
        if (jumped) {
            double angle = roll(seed, k, 11) * Math.PI * 2;
            double dist = (2 + roll(seed, k, 12) * 4) / 16.0; // 2 to 6 pixels
            state.x += Math.cos(angle) * dist;
            state.z += Math.sin(angle) * dist;
            if (roll(seed, k, 13) < 0.35F) state.y += (1 + roll(seed, k, 14) * 2) / 16.0;
        }
        if (roll(seed, k, 2) < rate) {
            state.yRot += (roll(seed, k, 21) < 0.5F ? -1 : 1) * (30F + roll(seed, k, 22) * 60F);
            state.xRot += (roll(seed, k, 23) - 0.5F) * 70F;
        }
        if (roll(seed, k, 3) < rate) {
            state.walkAnimationPos += 3F + roll(seed, k, 31) * 7F;
            state.walkAnimationSpeed = 1F;
        }
        if (roll(seed, k, 4) < rate * 0.6F) state.bodyRot += (roll(seed, k, 41) < 0.5F ? -1 : 1) * (15F + roll(seed, k, 42) * 25F);
        if (roll(seed, k, 5) < rate * 0.35F) state.scale *= roll(seed, k, 51) < 0.5F ? 1.2F : 0.82F;
        if (roll(seed, k, 6) < rate * 0.2F) {
            // A dropped frame: gone for a tenth of a second.
            state.isInvisible = true;
            state.isInvisibleToPlayer = true;
            state.shadowPieces.clear();
            state.shadowRadius = 0F;
            return;
        }
        if (state.isBaby) return; // the patches are drawn on the grown sheep's model
        int frame = Math.floorMod(Mth.floor(state.ageInTicks / 3F) + seed, 4);
        if (pre > 0.35F || jumped) frame += 4;
        state.setRenderData(PATCHES, frame);
    }

    /** A steady random number in [0, 1) for this sheep, moment and kind of jolt. */
    static float roll(int seed, int k, int salt) {
        long h = seed * 0x9E3779B97F4A7C15L + k * 0xC2B2AE3D27D4EB4FL + salt * 0x165667B19E3779F9L;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return (h >>> 40) / (float) (1 << 24);
    }
}
