package com.jax3.barelyfunctionalcontraptions.sheep.client;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolBaleBlockEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import org.jspecify.annotations.Nullable;

/**
 * A placed Wool Bale: the model for the resource it's made of (a Bale of Iron Wool has Block of Iron worked into its
 * wool, see {@link BlockWoolSprites}), read from its block entity when the chunk is built; any other resource uses
 * the tinted {@code model}. Referenced from the blockstate as
 * {@code {"type": "barelyfunctionalcontraptions:wool_bale", "model": ..., "resources": {resource: model}, "x": 90}}.
 */
public final class WoolBaleModel implements DynamicBlockStateModel {
    public static final Identifier TYPE = BarelyFunctionalContraptions.id("wool_bale");

    private final BlockStateModelPart fallback;
    private final Map<Identifier, BlockStateModelPart> byResource;

    private WoolBaleModel(BlockStateModelPart fallback, Map<Identifier, BlockStateModelPart> byResource) {
        this.fallback = fallback;
        this.byResource = byResource;
    }

    private BlockStateModelPart part(BlockAndTintGetter level, BlockPos pos) {
        Identifier resource = level.getBlockEntity(pos) instanceof WoolBaleBlockEntity be ? be.resource() : null;
        return resource == null ? fallback : byResource.getOrDefault(resource, fallback);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
        output.add(part(level, pos));
    }

    @Override
    public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return part(level, pos);
    }

    @Override
    @Deprecated
    public Material.Baked particleMaterial() {
        return fallback.particleMaterial();
    }

    @Override
    @Deprecated
    public int materialFlags() {
        int flags = fallback.materialFlags();
        for (BlockStateModelPart part : byResource.values()) flags |= part.materialFlags();
        return flags;
    }

    public record Unbaked(Identifier model, Map<Identifier, Identifier> resources, Variant.SimpleModelState state) implements CustomUnbakedBlockStateModel {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("model").forGetter(Unbaked::model),
                Codec.unboundedMap(Identifier.CODEC, Identifier.CODEC).optionalFieldOf("resources", Map.of()).forGetter(Unbaked::resources),
                Variant.SimpleModelState.MAP_CODEC.forGetter(Unbaked::state)
        ).apply(i, Unbaked::new));

        private Variant variant(Identifier location) {
            return new Variant(location, state);
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            variant(model).resolveDependencies(resolver);
            resources.values().forEach(m -> variant(m).resolveDependencies(resolver));
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            Map<Identifier, BlockStateModelPart> parts = new HashMap<>();
            resources.forEach((resource, m) -> parts.put(resource, variant(m).bake(baker)));
            return new WoolBaleModel(variant(model).bake(baker), Map.copyOf(parts));
        }
    }
}
