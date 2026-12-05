package com.jax3.barelyfunctionalcontraptions.sheep.client;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResource;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Fleeces made of their resource's block: for each sheep resource, a sheep wool texture (the vanilla fleece layout,
 * 64x32) filled with the texture of the block it grows ({@link SheepResource#growthStack}: a Redstone sheep's fleece is
 * Block of Redstone, a Wood sheep's is oak bark), shaded by the infused wool's own fluff so it still reads as wool.
 * Built on the client the first time a sheep of that resource is drawn, from whatever textures are loaded, so data-pack
 * resources, modded blocks and resource packs all work. Where the block's texture is see-through (a cobweb), the wool
 * shows through in the resource's colour.
 *
 * <p>Plain sheep (since 1.5.21) get the block worked into the wool rather than pasted on: the block's frame (the
 * outer ring of a Block of Iron, Gold or Emerald) is left off, each face of the fleece shows the middle of the block,
 * mirrored where the face is bigger (no seams across the fleece where the texture repeated), the block's contrast is
 * softened towards its average colour ({@link #CONTRAST}), and the fluff's light and shade is laid over it
 * ({@link #FLUFF}), so it reads as a woolly version of the block.</p>
 */
public final class BlockWoolTextures {
    private static final Identifier WOOL_TEXTURE = BarelyFunctionalContraptions.id("textures/entity/sheep/infused_wool.png");
    /** Each resource's fleece texture, or empty if its block has no texture to use. */
    private static final Map<Identifier, Optional<Identifier>> TEXTURES = new HashMap<>();

    private BlockWoolTextures() {}

    /** The fleece texture for {@code resource}, made the first time it's asked for (render thread only). */
    public static Optional<Identifier> textureFor(SheepResource resource) {
        return TEXTURES.computeIfAbsent(resource.id(), id -> Optional.ofNullable(build(resource)));
    }

    /** Forgets (and frees) every fleece made, so they're made again from the textures loaded next. */
    public static void clear() {
        var manager = Minecraft.getInstance().getTextureManager();
        TEXTURES.values().forEach(t -> t.ifPresent(manager::release));
        TEXTURES.clear();
    }

    private static @Nullable Identifier build(SheepResource resource) {
        ItemStack block = resource.growthStack();
        if (block.isEmpty()) return null;
        Minecraft mc = Minecraft.getInstance();
        try (InputStream in = mc.getResourceManager().open(WOOL_TEXTURE)) {
            NativeImage wool = NativeImage.read(in);
            ItemStackRenderState render = new ItemStackRenderState();
            mc.getItemModelResolver().updateForTopItem(render, block, ItemDisplayContext.GUI, null, null, 0);
            var material = render.pickParticleMaterial(RandomSource.create(0));
            if (material == null) {
                wool.close();
                return null;
            }
            var contents = material.sprite().contents();
            NativeImage source = contents.getOriginalImage();
            int bw = contents.width(), bh = contents.height(); // the first frame of an animated texture
            int base = ARGB.opaque(resource.woolColor());
            // A themed sheep that asked for its block ("block_wool", the Explosive sheep's TNT) gets the block laid
            // out face by face, so each side shows the whole block face the right way up; the others tile it.
            int[][] fitted = resource.appearance().blockWool() ? fittedMap(wool.getWidth(), wool.getHeight(), bw, bh) : null;
            // Plain sheep: each face shows the middle of the block, without its frame (see the class notes).
            int border = Math.max(1, Math.min(bw, bh) / 16);
            int iw = Math.max(1, bw - 2 * border), ih = Math.max(1, bh - 2 * border);
            int[][] faces = fitted == null ? faceMap(wool.getWidth(), wool.getHeight()) : null;
            int average = fitted == null ? averageColour(source, border, iw, ih) : 0;
            double meanFluff = fitted == null ? meanGrey(wool) : 0;
            NativeImage out = new NativeImage(wool.getWidth(), wool.getHeight(), true);
            for (int y = 0; y < wool.getHeight(); y++) {
                for (int x = 0; x < wool.getWidth(); x++) {
                    int fluff = wool.getPixel(x, y);
                    int alpha = ARGB.alpha(fluff);
                    if (alpha == 0) {
                        out.setPixel(x, y, 0);
                        continue;
                    }
                    int grey = ARGB.red(fluff);
                    int sx = x % bw, sy = y % bh;
                    int[] face = faces != null ? faces[y * wool.getWidth() + x] : null;
                    if (fitted != null && fitted[y * wool.getWidth() + x] != null) {
                        sx = fitted[y * wool.getWidth() + x][0];
                        sy = fitted[y * wool.getWidth() + x][1];
                    } else if (faces != null) {
                        int lx = face != null ? face[0] : x, ly = face != null ? face[1] : y;
                        int fw = face != null ? face[2] : iw, fh = face != null ? face[3] : ih;
                        sx = border + mirror((iw - fw) / 2 + lx, iw);
                        sy = border + mirror((ih - fh) / 2 + ly, ih);
                    }
                    int pixel = source.getPixel(sx, sy);
                    // A see-through bit of the block (a cobweb's gaps): plain wool in the resource's colour.
                    int colour = ARGB.alpha(pixel) < 128 ? ARGB.multiply(base, ARGB.opaque(ARGB.color(grey, grey, grey)))
                            : faces != null ? woolly(pixel, average, grey, meanFluff) : shade(pixel, grey);
                    out.setPixel(x, y, ARGB.color(alpha, ARGB.red(colour), ARGB.green(colour), ARGB.blue(colour)));
                }
            }
            wool.close();
            Identifier id = BarelyFunctionalContraptions.id("dynamic/block_wool/" + resource.id().getNamespace() + "/" + resource.id().getPath().toLowerCase(Locale.ROOT));
            mc.getTextureManager().register(id, new DynamicTexture(id::toString, out));
            return id;
        } catch (Exception e) {
            BarelyFunctionalContraptions.LOGGER.warn("Couldn't make a block fleece for {}: {}", resource.id(), e.toString());
            return null;
        }
    }

    /**
     * For each pixel of the fleece texture (the vanilla sheep wool layout), where on the block's texture it shows when
     * the block is fitted to each face of the fleece: the head and legs show the block upright on each face; the body,
     * which the model lies along its length, shows it turned so it runs along the sheep (on a TNT fleece, the white
     * band runs down each flank and along its back). Null for pixels outside every face.
     */
    private static int[][] fittedMap(int width, int height, int bw, int bh) {
        int[][] map = new int[width * height][];
        // Head (texOffs 0,0; 6x6x6) and legs (texOffs 0,16; 4x6x4): every face upright.
        fitBox(map, width, height, bw, bh, 0, 0, 6, 6, 6, false, PLAIN_ALL);
        fitBox(map, width, height, bw, bh, 0, 16, 4, 6, 4, false, PLAIN_NONE);
        // Body (texOffs 28,8; 8x16x6, turned to lie along the sheep): its long faces run along the sheep.
        fitBox(map, width, height, bw, bh, 28, 8, 8, 16, 6, true, PLAIN_ENDS);
        return map;
    }

    /**
     * Where pixel {@code i} of a face {@code size} pixels across lands on a block texture {@code texture} pixels
     * across: pixel for pixel from the block's middle where the face is smaller (so a TNT flank shows the white band and
     * its letters whole, not squashed), stretched where it's bigger.
     */
    private static int fit(int i, int size, int texture) {
        return size <= texture ? (texture - size) / 2 + i : i * texture / size;
    }

    /** Like {@link #fit}, but the face shows a {@code slice} of the texture's middle, squashed or stretched to fit. */
    private static int span(int i, int size, int texture, int slice) {
        return (texture - slice) / 2 + i * slice / size;
    }

    /** Fits the block's texture to each face of a model cube at {@code (u, v)}, {@code w x h x d}. */
    /** Which faces of a box show only the block's plain edge, its stripes without the pattern in its middle. */
    private static final int PLAIN_NONE = 0, PLAIN_ENDS = 1, PLAIN_ALL = 2;

    private static void fitBox(int[][] map, int width, int height, int bw, int bh, int u, int v, int w, int h, int d, boolean lying, int plain) {
        // {x0, y0, x1, y1, how}: top, bottom, then the four sides (east, north, west, south). How: 0 the block upright,
        // 1 turned to run along the sheep, 2 only the block's plain edge (on a TNT fleece, its stripes but no letters:
        // the face, chest and rump are too small to show "TNT" whole, so they carry the flanks' stripes round instead).
        int ends = plain != PLAIN_NONE ? 2 : 0, sides = plain == PLAIN_ALL ? 2 : lying ? 1 : 0;
        int[][] faces = {
                {u + d, v, u + d + w, v + d, ends}, {u + d + w, v, u + d + 2 * w, v + d, ends},
                {u, v + d, u + d, v + d + h, sides}, {u + d, v + d, u + d + w, v + d + h, sides},
                {u + d + w, v + d, u + 2 * d + w, v + d + h, sides}, {u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h, sides}};
        for (int fi = 0; fi < faces.length; fi++) {
            int[] f = faces[fi];
            int fw = f[2] - f[0], fh = f[3] - f[1];
            // The west flank is drawn mirrored on the model, so it's flipped back to read the right way round.
            boolean flip = lying && fi == 4;
            for (int y = f[1]; y < f[3] && y < height; y++) {
                for (int x = f[0]; x < f[2] && x < width; x++) {
                    int lx = x - f[0], ly = y - f[1];
                    int sx, sy;
                    if (f[4] == 2) {
                        // The block's edge, one column in from its border, stretched across the face.
                        sx = Math.min(bw - 1, Math.max(1, bw / 16));
                        sy = span(ly, fh, bh, Math.min(bh, fh * 5 / 3));
                    } else if (f[4] == 1) {
                        // Turned: the face's length (down the texture) is across the block, its depth up the block.
                        sx = fit(flip ? fh - 1 - ly : ly, fh, bw);
                        // Across the sheep, a slice a little taller than the face (10 of 16 rows on a TNT flank): the
                        // band and its letters with some of the red either side, only slightly squashed.
                        sy = span(lx, fw, bh, Math.min(bh, fw * 5 / 3));
                    } else {
                        sx = fit(lx, fw, bw);
                        sy = fit(ly, fh, bh);
                    }
                    map[y * width + x] = new int[]{Math.min(bw - 1, sx), Math.min(bh - 1, sy)};
                }
            }
        }
    }

    /** How much of the block's own contrast a plain fleece keeps (the rest is its average colour). */
    static final double CONTRAST = 0.95;
    /** How strongly the fluff's light and shade shows on a plain fleece (1: as much as on plain wool). */
    static final double FLUFF = 0.55;

    /** The vanilla fleece's boxes, as {u, v, width, height, depth}: head, legs, body. */
    private static final int[][] BOXES = {{0, 0, 6, 6, 6}, {0, 16, 4, 6, 4}, {28, 8, 8, 16, 6}};

    /** For each pixel of the fleece texture, {x, y, width, height} within the box face it's on, or null if on none. */
    private static int[][] faceMap(int width, int height) {
        int[][] map = new int[width * height][];
        for (int[] b : BOXES) {
            int u = b[0], v = b[1], w = b[2], h = b[3], d = b[4];
            int[][] faces = {{u + d, v, w, d}, {u + d + w, v, w, d}, {u, v + d, d, h}, {u + d, v + d, w, h},
                    {u + d + w, v + d, d, h}, {u + 2 * d + w, v + d, w, h}};
            for (int[] f : faces) {
                for (int y = f[1]; y < f[1] + f[3] && y < height; y++)
                    for (int x = f[0]; x < f[0] + f[2] && x < width; x++)
                        map[y * width + x] = new int[]{x - f[0], y - f[1], f[2], f[3]};
            }
        }
        return map;
    }

    /** {@code i} folded into {@code 0..n-1}, mirroring back at each end, so a repeat has no seam. */
    static int mirror(int i, int n) {
        int period = 2 * n;
        i = Math.floorMod(i, period);
        return i < n ? i : period - 1 - i;
    }

    /** The average colour of the block's opaque pixels inside its frame. */
    static int averageColour(NativeImage source, int border, int iw, int ih) {
        long r = 0, g = 0, b = 0, n = 0;
        for (int y = 0; y < ih; y++) {
            for (int x = 0; x < iw; x++) {
                int p = source.getPixel(border + x, border + y);
                if (ARGB.alpha(p) < 128) continue;
                r += ARGB.red(p); g += ARGB.green(p); b += ARGB.blue(p); n++;
            }
        }
        return n == 0 ? 0xFFFFFFFF : ARGB.color(255, (int) (r / n), (int) (g / n), (int) (b / n));
    }

    /** The average brightness of the fluff texture's drawn pixels. */
    private static double meanGrey(NativeImage wool) {
        long sum = 0, n = 0;
        for (int y = 0; y < wool.getHeight(); y++)
            for (int x = 0; x < wool.getWidth(); x++)
                if (ARGB.alpha(wool.getPixel(x, y)) > 0) { sum += ARGB.red(wool.getPixel(x, y)); n++; }
        return n == 0 ? 255 : (double) sum / n;
    }

    /**
     * A plain fleece's pixel: the block's colour pulled towards its average (softer, so its pattern reads as dyed wool
     * rather than a stuck-on block), then lit and shaded by the fluff round its own average brightness.
     */
    static int woolly(int pixel, int average, int grey, double meanFluff) {
        return woolly(pixel, average, grey, meanFluff, FLUFF);
    }

    /** {@link #woolly(int, int, int, double)} with the fluff's strength given ({@link BlockWoolSprites}' items use more). */
    static int woolly(int pixel, int average, int grey, double meanFluff, double fluff) {
        double light = Math.max(0.7, Math.min(1.25, 1 + fluff * (grey / meanFluff - 1)));
        int r = channel(ARGB.red(pixel), ARGB.red(average), light);
        int g = channel(ARGB.green(pixel), ARGB.green(average), light);
        int b = channel(ARGB.blue(pixel), ARGB.blue(average), light);
        return ARGB.color(255, r, g, b);
    }

    private static int channel(int value, int average, double light) {
        return (int) Math.max(0, Math.min(255, (average + (value - average) * CONTRAST) * light));
    }

    /** The block's colour, darkened a little where the wool's fluff is in shadow, so it still looks woolly. */
    private static int shade(int pixel, int grey) {
        float f = 0.72F + 0.28F * grey / 255F;
        return ARGB.color(255, (int) (ARGB.red(pixel) * f), (int) (ARGB.green(pixel) * f), (int) (ARGB.blue(pixel) * f));
    }
}
