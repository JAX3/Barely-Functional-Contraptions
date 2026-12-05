package com.jax3.barelyfunctionalcontraptions.sheep.blocks;

import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jspecify.annotations.Nullable;

/**
 * Shared shape and connection logic for Energy Cables and Fluid Pipes ("conduits"). A conduit joins every conduit of
 * the same kind it touches, and plugs into any block that {@link #canPlugInto accepts it} on the side facing it. Arms
 * reach out to joined sides, with a plug plate on each plugged-in side.
 */
public abstract class ConduitBlock extends BaseEntityBlock {
    /**
     * Minecraft 26.2 asks every block entity block for a codec; 26.3 doesn't. Not an override, so it builds for both.
     */
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return com.mojang.serialization.MapCodec.unit(this);
    }

    public static final Map<Direction, EnumProperty<CableConnection>> SIDES = new EnumMap<>(Direction.class);

    static {
        for (Direction dir : Direction.values()) {
            SIDES.put(dir, EnumProperty.create(dir.getSerializedName(), CableConnection.class));
        }
    }

    private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> PLUGS = new EnumMap<>(Direction.class);

    static {
        ARMS.put(Direction.NORTH, Block.box(6, 6, 0, 10, 10, 5));
        ARMS.put(Direction.SOUTH, Block.box(6, 6, 11, 10, 10, 16));
        ARMS.put(Direction.WEST, Block.box(0, 6, 6, 5, 10, 10));
        ARMS.put(Direction.EAST, Block.box(11, 6, 6, 16, 10, 10));
        ARMS.put(Direction.DOWN, Block.box(6, 0, 6, 10, 5, 10));
        ARMS.put(Direction.UP, Block.box(6, 11, 6, 10, 16, 10));
        PLUGS.put(Direction.NORTH, Block.box(4, 4, 0, 12, 12, 2));
        PLUGS.put(Direction.SOUTH, Block.box(4, 4, 14, 12, 12, 16));
        PLUGS.put(Direction.WEST, Block.box(0, 4, 4, 2, 12, 12));
        PLUGS.put(Direction.EAST, Block.box(14, 4, 4, 16, 12, 12));
        PLUGS.put(Direction.DOWN, Block.box(4, 0, 4, 12, 2, 12));
        PLUGS.put(Direction.UP, Block.box(4, 14, 4, 12, 16, 12));
    }

    private final Function<BlockState, VoxelShape> shapes;

    protected ConduitBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (EnumProperty<CableConnection> side : SIDES.values()) state = state.setValue(side, CableConnection.NONE);
        registerDefaultState(state);
        shapes = getShapeForEachState(ConduitBlock::buildShape);
    }

    private static VoxelShape buildShape(BlockState state) {
        VoxelShape shape = CORE;
        for (Direction dir : Direction.values()) {
            CableConnection connection = state.getValue(SIDES.get(dir));
            if (connection.connected()) shape = Shapes.or(shape, ARMS.get(dir));
            if (connection.plugged()) shape = Shapes.or(shape, PLUGS.get(dir));
        }
        return shape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        SIDES.values().forEach(builder::add);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.apply(state);
    }

    /** Whether the block at {@code other} has the right kind of connection on {@code face} (the side facing the conduit). */
    protected abstract boolean canPlugInto(Level level, BlockPos other, Direction face);

    /** How a conduit at {@code pos} joins the block on side {@code dir}: the same kind of conduit, a block it plugs into, or nothing. */
    public CableConnection connectionTo(LevelReader level, BlockPos pos, Direction dir) {
        BlockPos other = pos.relative(dir);
        if (level.getBlockState(other).getBlock() == this) return CableConnection.CABLE;
        if (level instanceof Level real && real.isLoaded(other) && canPlugInto(real, other, dir.getOpposite())) {
            PipeSide.Mode mode = level.getBlockEntity(pos) instanceof Configurable configurable ? configurable.side(dir).mode() : PipeSide.Mode.NORMAL;
            return switch (mode) {
                case NORMAL -> CableConnection.MACHINE;
                case PULL -> CableConnection.PULL;
                case PUSH -> CableConnection.PUSH;
                case DISABLED -> CableConnection.NONE;
            };
        }
        return CableConnection.NONE;
    }

    /** Whether there is a block this conduit could plug into on side {@code dir} (whatever that side's mode). */
    public boolean canPlugIntoSide(Level level, BlockPos pos, Direction dir) {
        BlockPos other = pos.relative(dir);
        return level.getBlockState(other).getBlock() != this && level.isLoaded(other) && canPlugInto(level, other, dir.getOpposite());
    }

    /**
     * The side of the conduit a click landed on: the arm or plug that was hit, or for a click on the core the face of
     * the core that was hit (so a side whose connection was turned off can still be clicked).
     */
    public static Direction clickedSide(BlockPos pos, BlockHitResult hit) {
        Vec3 local = hit.getLocation().subtract(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        double ax = Math.abs(local.x), ay = Math.abs(local.y), az = Math.abs(local.z);
        double max = Math.max(ax, Math.max(ay, az));
        if (max <= 3.2 / 16.0) return hit.getDirection();
        if (max == ax) return local.x > 0 ? Direction.EAST : Direction.WEST;
        if (max == ay) return local.y > 0 ? Direction.UP : Direction.DOWN;
        return local.z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /**
     * The Barely Functional Wrench on a pipe side (see {@code WrenchItem}):
     * <ul>
     *     <li>right-click: cycles the clicked side's mode (Normal, Pull, Push, Off);</li>
     *     <li>right-click with an item, or a filled bucket on a Fluid Pipe, in the other hand: adds it to that side's
     *     filter, or removes it if it's already there;</li>
     *     <li>sneak-right-click: opens that side's filter grid ({@code PipeFilterMenu}), where the mode can be changed and
 *     the filter cleared too.</li>
     * </ul>
     * Returns {@link InteractionResult#PASS} if the block isn't a configurable conduit or the side has nothing to plug into.
     */
    public static InteractionResult useWrench(Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ConduitBlock conduit) || !(level.getBlockEntity(pos) instanceof Configurable configurable)) return InteractionResult.PASS;
        Direction side = clickedSide(pos, hit);
        if (!conduit.canPlugIntoSide(level, pos, side)) {
            // A click on the pipe itself (its core or a pipe-to-pipe arm): use the nearest side that plugs into a block.
            Direction nearest = null;
            double best = Double.MAX_VALUE;
            for (Direction dir : Direction.values()) {
                if (!conduit.canPlugIntoSide(level, pos, dir)) continue;
                double distance = hit.getLocation().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos).relative(dir, 0.5));
                if (distance < best) {
                    best = distance;
                    nearest = dir;
                }
            }
            if (nearest == null) {
                if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("message.barelyfunctionalcontraptions.pipe.nothing_here_at_all"));
                return InteractionResult.SUCCESS;
            }
            side = nearest;
        }
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        PipeSide before = configurable.side(side);
        if (player.isSecondaryUseActive()) {
            // Sneak: open this side's filter grid.
            Direction filterSide = side;
            if (level.getBlockEntity(pos) instanceof com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeBlockEntity<?> pipe) {
                Component title = Component.translatable("gui.barelyfunctionalcontraptions.pipe_filter.title", state.getBlock().getName(), sideName(filterSide));
                player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                        (id, inventory, p) -> new com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu(id, inventory, pipe, filterSide), title),
                        buf -> {
                            buf.writeBlockPos(pos);
                            Direction.STREAM_CODEC.encode(buf, filterSide);
                        });
            }
            return InteractionResult.SUCCESS;
        } else if (!other.isEmpty()) {
            var entry = configurable.filterEntry(other);
            if (entry.isEmpty()) {
                player.sendOverlayMessage(Component.translatable("message.barelyfunctionalcontraptions.pipe.cant_filter", other.getHoverName()));
                return InteractionResult.SUCCESS;
            }
            PipeSide after = before.toggle(entry.get());
            if (after == before) {
                player.sendOverlayMessage(Component.translatable("message.barelyfunctionalcontraptions.pipe.filter_full", PipeSide.MAX_FILTER));
                return InteractionResult.SUCCESS;
            }
            configurable.setSide(side, after);
            boolean added = after.filter().contains(entry.get());
            player.sendOverlayMessage(Component.translatable(added ? "message.barelyfunctionalcontraptions.pipe.filter_added"
                    : "message.barelyfunctionalcontraptions.pipe.filter_removed", configurable.filterName(entry.get()), sideName(side), after.filter().size()));
        } else {
            PipeSide updated = before.withMode(before.mode().next());
            configurable.setSide(side, updated);
            player.sendOverlayMessage(Component.translatable("message.barelyfunctionalcontraptions.pipe.mode", sideName(side), updated.mode().displayName()));
        }
        refreshConnections(level, pos);
        return InteractionResult.SUCCESS;
    }

    /** Re-works out a conduit's plugs after one of its sides changed mode, and tells its neighbours. */
    public static void refreshConnections(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ConduitBlock conduit)) return;
        BlockState updatedState = conduit.withConnections(state, level, pos);
        if (updatedState != state) level.setBlock(pos, updatedState, Block.UPDATE_ALL);
        level.updateNeighborsAt(pos, conduit);
    }

    public static Component sideNameOf(Direction side) {
        return sideName(side);
    }

    private static Component sideName(Direction side) {
        return Component.translatable("direction.barelyfunctionalcontraptions." + side.getSerializedName());
    }

    /** The conduit's state with every side worked out from the blocks around it. */
    public BlockState withConnections(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.values()) state = state.setValue(SIDES.get(dir), connectionTo(level, pos, dir));
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (!(level instanceof Level)) {
            // World generation: only cables are known for certain.
            return neighborState.getBlock() == this ? state.setValue(SIDES.get(direction), CableConnection.CABLE) : state;
        }
        return state.setValue(SIDES.get(direction), connectionTo(level, pos, direction));
    }

    /** A neighbour that gains or loses its energy connection without changing block (rare) still updates the plugs. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (level.isClientSide()) return;
        BlockState updated = withConnections(state, level, pos);
        if (updated != state) level.setBlock(pos, updated, Block.UPDATE_ALL);
    }

    /** Any change to a conduit (placed, or a side plugging in or out) makes its network rebuild. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.getBlockEntity(pos) instanceof Conduit conduit) conduit.invalidateNetwork();
        for (Direction dir : Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof Conduit neighbour) neighbour.invalidateNetwork();
        }
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    /** A conduit's block entity: forgets its network when the conduits around it change. */
    public interface Conduit {
        void invalidateNetwork();
    }

    /** A conduit whose sides can be set to a {@link PipeSide.Mode} and filtered (Fluid and Item Pipes). */
    public interface Configurable {
        PipeSide side(Direction dir);

        void setSide(Direction dir, PipeSide side);

        /** The filter entry for what {@code stack} is or holds (the item, or a bucket's fluid), if it can be filtered. */
        java.util.Optional<net.minecraft.resources.Identifier> filterEntry(ItemStack stack);

        /** A display name for a filter entry. */
        Component filterName(net.minecraft.resources.Identifier id);
    }
}
