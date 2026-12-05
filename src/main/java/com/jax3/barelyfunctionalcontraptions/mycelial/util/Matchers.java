package com.jax3.barelyfunctionalcontraptions.mycelial.util;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/**
 * What the Mycelial Generator takes and changes: water in its tank, and dirt it turns into mycelium. These were config
 * lists until 1.5.32.
 */
public final class Matchers {
    private Matchers() {
    }

    public static boolean isAcceptedFluid(FluidResource resource) {
        return !resource.isEmpty() && resource.typeHolder().value() == Fluids.WATER;
    }

    public static boolean isConvertible(BlockState state) {
        return state.is(Blocks.DIRT);
    }

    /** The block placed by a successful conversion. */
    public static BlockState conversionResult() {
        return Blocks.MYCELIUM.defaultBlockState();
    }
}
