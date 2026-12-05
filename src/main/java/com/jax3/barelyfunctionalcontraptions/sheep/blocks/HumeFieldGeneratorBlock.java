package com.jax3.barelyfunctionalcontraptions.sheep.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities;
import org.jspecify.annotations.Nullable;

/**
 * The Hume Field Generator, a late-game 2x2 machine two and a half blocks tall,
 * built like the Echo Chamber: a steel plinth and lid on four chunky corner pillars lit with Hume purple, a window in
 * each wall onto a core that flickers between "on" and "off" inside three field coils, and an emitter on the lid
 * that watches it.
 *
 * <p>Its field makes a random amount of FE each tick and pushes it straight into whatever touches it, with no buffer
 * to keep what isn't taken, and its field pulses every few seconds, making players nearby nauseous
 * ({@link HumeFieldGeneratorBlockEntity}, held by corner 0 of layer 0).</p>
 *
 * <p>It's twelve blocks, as a bed is two: {@link #PART} says which corner (0 is the north-west one that was placed, 1
 * east of it, 2 south, 3 south-east) and {@link #LAYER} how high (0-2). Corner 0 of layer 0 draws the lower two blocks
 * of the model and corner 0 of layer 2 the cap, since a block model can't be more than two blocks tall. Placing it
 * fills the other eleven (it won't place unless they're free), and breaking any of them removes them all.</p>
 */
public class HumeFieldGeneratorBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);
    public static final IntegerProperty LAYER = IntegerProperty.create("layer", 0, 2);
    public static final int LAYERS = 3;

    /** The whole machine in pixels across its 2x2 area (0-32), 44 tall. */
    private static final VoxelShape WHOLE = Shapes.or(
            Block.box(0, 0, 0, 32, 4, 32),      // plinth
            Block.box(0, 4, 0, 32, 34, 32),     // pillars and walls
            Block.box(0, 34, 0, 32, 38, 32),    // lid
            Block.box(10, 38, 10, 22, 44, 22)); // emitter
    private static final VoxelShape[][] SHAPES = new VoxelShape[4][LAYERS];

    static {
        VoxelShape cell = Shapes.block();
        for (int part = 0; part < 4; part++) {
            for (int layer = 0; layer < LAYERS; layer++) {
                SHAPES[part][layer] = Shapes.join(WHOLE.move(-dx(part), -layer, -dz(part)), cell, BooleanOp.AND);
            }
        }
    }

    public HumeFieldGeneratorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, 0).setValue(LAYER, 0));
    }

    static int dx(int part) {
        return part & 1;
    }

    static int dz(int part) {
        return part >> 1;
    }

    /** The bottom corner placed first (part 0, layer 0), which the others hang off. */
    public static BlockPos origin(BlockPos pos, BlockState state) {
        int part = state.getValue(PART);
        return pos.offset(-dx(part), -state.getValue(LAYER), -dz(part));
    }

    private static BlockPos at(BlockPos origin, int part, int layer) {
        return origin.offset(dx(part), layer, dz(part));
    }

    /** Whether {@code state} is the block that holds the block entity: the bottom north-west corner. */
    public static boolean isCore(BlockState state) {
        return state.getValue(PART) == 0 && state.getValue(LAYER) == 0;
    }

    /** The machine's block entity, from any of its blocks. */
    public static @Nullable HumeFieldGeneratorBlockEntity entity(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof HumeFieldGeneratorBlock && level.getBlockEntity(origin(pos, state)) instanceof HumeFieldGeneratorBlockEntity be ? be : null;
    }

    @Override
    public net.minecraft.world.level.block.entity.@Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new HumeFieldGeneratorBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.@Nullable BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel) || !isCore(state) || type != ModBlockEntities.HUME_FIELD_GENERATOR.get()) return null;
        return (l, pos, s, be) -> HumeFieldGeneratorBlockEntity.serverTick(serverLevel, pos, s, (HumeFieldGeneratorBlockEntity) be);
    }

    /** Right-click any of its blocks to open its window. */
    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide()) return net.minecraft.world.InteractionResult.SUCCESS;
        HumeFieldGeneratorBlockEntity be = entity(level, pos, state);
        if (be == null) return net.minecraft.world.InteractionResult.PASS;
        player.openMenu(be, be.getBlockPos());
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, LAYER);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(PART)][state.getValue(LAYER)];
    }

    /** Places as the bottom north-west corner only when the 2x2x3 space east, south and above it is free. */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        for (int part = 0; part < 4; part++) {
            for (int layer = 0; layer < LAYERS; layer++) {
                if (part == 0 && layer == 0) continue;
                BlockPos other = at(pos, part, layer);
                if (!level.getBlockState(other).canBeReplaced(context) || !level.getWorldBorder().isWithinBounds(other)
                        || other.getY() >= level.getMaxY()) return null;
            }
        }
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        for (int part = 0; part < 4; part++) {
            for (int layer = 0; layer < LAYERS; layer++) {
                if (part != 0 || layer != 0) level.setBlockAndUpdate(at(pos, part, layer), state.setValue(PART, part).setValue(LAYER, layer));
            }
        }
    }

    /** A block whose neighbouring block of the machine has gone goes too, so breaking any of them removes the lot. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        BlockPos origin = origin(pos, state);
        for (int part = 0; part < 4; part++) {
            for (int layer = 0; layer < LAYERS; layer++) {
                if (!neighbourPos.equals(at(origin, part, layer))) continue;
                if (!neighbourState.is(this) || neighbourState.getValue(PART) != part || neighbourState.getValue(LAYER) != layer) {
                    return Blocks.AIR.defaultBlockState();
                }
            }
        }
        return super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbourState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos origin = origin(pos, state);
            // The core first, quietly (no drops, no knock-on updates), so it drops the one item whichever block broke.
            BlockState coreState = level.getBlockState(origin);
            if (!origin.equals(pos) && coreState.is(this)) {
                boolean drops = !player.getAbilities().instabuild && player.hasCorrectToolForDrops(coreState, level, origin);
                if (drops) dropResources(coreState, level, origin, level.getBlockEntity(origin), player, player.getMainHandItem());
                level.setBlock(origin, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
            for (int part = 0; part < 4; part++) {
                for (int layer = 0; layer < LAYERS; layer++) {
                    BlockPos other = at(origin, part, layer);
                    if (!other.equals(pos) && level.getBlockState(other).is(this)) level.setBlock(other, Blocks.AIR.defaultBlockState(), 35);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
        return entity(level, pos, state) instanceof HumeFieldGeneratorBlockEntity be ? be.comparatorSignal() : 0;
    }
}
