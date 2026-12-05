package com.jax3.barelyfunctionalcontraptions.sheep.client;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

/**
 * Atlas sprites made of a block's texture worked into a wool texture, the same way as a plain sheep's fleece
 * ({@link BlockWoolTextures}): the resource wool items (a ball of Iron Wool is Block of Iron), the Wool Bale's sides
 * and ends, and the woolly part of the spawn eggs. Made when the atlas is built, from whatever block textures are loaded, so resource packs carry through.
 *
 * <pre>{@code {
 *   "type": "barelyfunctionalcontraptions:block_wool",
 *   "mask": "barelyfunctionalcontraptions:item/resource_wool_base",
 *   "fluff": 0.8,
 *   "sprites": { "barelyfunctionalcontraptions:item/block_wool/iron": "minecraft:block/iron_block" }
 * }}</pre>
 *
 * <p>The mask is a greyscale wool texture: its shape (alpha) and its light and shade (grey) are kept, and pixels no
 * brighter than {@code outline} are its outline, drawn as a shade ({@code outline_shade}) of the block's average colour. Each sprite is
 * the mask's size; the block is scaled to it, without its frame, mirrored where needed.</p>
 */
public record BlockWoolSprites(Identifier mask, double fluff, int outline, double outlineShade, Map<Identifier, Identifier> sprites) implements SpriteSource {
    public static final Identifier TYPE = BarelyFunctionalContraptions.id("block_wool");
    /** Default for {@code outline_shade}: how dark a mask's outline is drawn, as a share of the block's average colour. */
    static final double OUTLINE_SHADE = 0.4;

    public static final MapCodec<BlockWoolSprites> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Identifier.CODEC.fieldOf("mask").forGetter(BlockWoolSprites::mask),
            Codec.DOUBLE.optionalFieldOf("fluff", BlockWoolTextures.FLUFF).forGetter(BlockWoolSprites::fluff),
            Codec.INT.optionalFieldOf("outline", -1).forGetter(BlockWoolSprites::outline),
            Codec.DOUBLE.optionalFieldOf("outline_shade", OUTLINE_SHADE).forGetter(BlockWoolSprites::outlineShade),
            Codec.unboundedMap(Identifier.CODEC, Identifier.CODEC).fieldOf("sprites").forGetter(BlockWoolSprites::sprites)
    ).apply(i, BlockWoolSprites::new));

    @Override
    public void run(ResourceManager resourceManager, Output output) {
        Optional<Resource> maskResource = resourceManager.getResource(TEXTURE_ID_CONVERTER.idToFile(mask));
        if (maskResource.isEmpty()) {
            BarelyFunctionalContraptions.LOGGER.warn("Missing block wool mask {}", mask);
            return;
        }
        sprites.forEach((sprite, block) -> {
            Optional<Resource> blockResource = resourceManager.getResource(TEXTURE_ID_CONVERTER.idToFile(block));
            if (blockResource.isEmpty()) {
                BarelyFunctionalContraptions.LOGGER.warn("Missing block texture {} for {}", block, sprite);
                return;
            }
            output.add(sprite, (DiscardableLoader) loader -> make(sprite, maskResource.get(), blockResource.get()));
        });
    }

    private @Nullable SpriteContents make(Identifier sprite, Resource maskResource, Resource blockResource) {
        try (InputStream maskIn = maskResource.open(); NativeImage maskImage = NativeImage.read(maskIn);
             InputStream blockIn = blockResource.open(); NativeImage block = NativeImage.read(blockIn)) {
            NativeImage out = compose(maskImage, block, fluff, outline, outlineShade);
            return new SpriteContents(sprite, new FrameSize(out.getWidth(), out.getHeight()), out);
        } catch (Exception e) {
            BarelyFunctionalContraptions.LOGGER.warn("Couldn't make block wool sprite {}: {}", sprite, e.toString());
            return null;
        }
    }

    /** The block (its first frame, if animated) worked into the mask. */
    static NativeImage compose(NativeImage mask, NativeImage block, double fluff, int outline, double outlineShade) {
        int bw = block.getWidth(), bh = Math.min(block.getHeight(), bw); // animated textures stack frames downwards
        int border = Math.max(1, Math.min(bw, bh) / 16);
        int iw = Math.max(1, bw - 2 * border), ih = Math.max(1, bh - 2 * border);
        int average = BlockWoolTextures.averageColour(block, border, iw, ih);
        int mw = mask.getWidth(), mh = mask.getHeight();
        long sum = 0, n = 0;
        for (int y = 0; y < mh; y++) {
            for (int x = 0; x < mw; x++) {
                int p = mask.getPixel(x, y);
                if (ARGB.alpha(p) > 0 && ARGB.red(p) > outline) { sum += ARGB.red(p); n++; }
            }
        }
        double meanFluff = n == 0 ? 255 : (double) sum / n;
        NativeImage out = new NativeImage(mw, mh, true);
        for (int y = 0; y < mh; y++) {
            for (int x = 0; x < mw; x++) {
                int p = mask.getPixel(x, y);
                int alpha = ARGB.alpha(p), grey = ARGB.red(p);
                int colour;
                if (alpha == 0) {
                    colour = 0;
                } else if (grey <= outline) {
                    colour = ARGB.color(alpha, (int) (ARGB.red(average) * outlineShade),
                            (int) (ARGB.green(average) * outlineShade), (int) (ARGB.blue(average) * outlineShade));
                } else {
                    int sx = border + BlockWoolTextures.mirror(x * bw / mw - border, iw);
                    int sy = border + BlockWoolTextures.mirror(y * bh / mh - border, ih);
                    int pixel = block.getPixel(sx, sy);
                    // A see-through bit of the block: the plain wool, lit as the mask has it.
                    if (ARGB.alpha(pixel) < 128) pixel = average;
                    int c = BlockWoolTextures.woolly(pixel, average, grey, meanFluff, fluff);
                    colour = ARGB.color(alpha, ARGB.red(c), ARGB.green(c), ARGB.blue(c));
                }
                out.setPixel(x, y, colour);
            }
        }
        return out;
    }

    @Override
    public MapCodec<BlockWoolSprites> codec() {
        return MAP_CODEC;
    }
}
