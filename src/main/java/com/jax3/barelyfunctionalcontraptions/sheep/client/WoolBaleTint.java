package com.jax3.barelyfunctionalcontraptions.sheep.client;

import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolBaleBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tint layers of a placed Wool Bale: 0 is the wool colour of the resource it is made of, 1 (its upper half) the
 * resource's second wool colour if it has one (the Magnet sheep's blue), else the same wool colour.
 */
public enum WoolBaleTint implements BlockTintSource {
    INSTANCE, SECOND;

    private static final int BLANK = 0xFFE6E6E6;

    @Override
    public int color(BlockState state) {
        return BLANK;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof WoolBaleBlockEntity be) {
            return SheepResourceRegistry.client().byId(be.resource()).map(r -> ARGB.opaque(this == SECOND ? r.appearance().secondWoolColor().orElse(r.woolColor()) : r.woolColor())).orElse(BLANK);
        }
        return BLANK;
    }
}
