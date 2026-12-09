package com.jax3.barelyfunctionalcontraptions.blockentity;

import com.jax3.barelyfunctionalcontraptions.block.TidalBasinBlock;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.machine.Quirks;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

/**
 * The Tidal Basin: a sluice gate at the edge of a pool, making Forge Energy from a tide that Tide sheep swimming in the
 * pool raise. The tide comes in and goes out twice a Minecraft day (high at noon and midnight, low at dawn and dusk), so
 * what it makes follows a wave round its average:
 *
 * <ul>
 *     <li><b>Average:</b> {@code meanPerSheep} FE/t for each Tide sheep swimming in its pool (up to
 *     {@link Tuning#TIDAL_BASIN_MAX_SHEEP}), times how full its pool is (half at the least it needs, all at a full
 *     7x7x4).</li>
 *     <li><b>Swing:</b> {@code swingPerSheep} FE/t either side of that for each sheep, times the pool, times the moon: one
 *     and a half at full moon down to a half at new moon. The moon never changes the average.</li>
 * </ul>
 * In a dimension with no day (no default clock) the water lies flat: it makes its average and no more.
 *
 * <p>Its quirk: near high tide with its buffer full, the water has nowhere to go and the basin overflows, now and then
 * putting a water source on an empty block round the rim of its pool.</p>
 */
public class TidalBasinBlockEntity extends com.jax3.barelyfunctionalcontraptions.machine.MachineFrame
        implements AreaDisplay, net.minecraft.world.MenuProvider {
    /** Its pool's reach, the same as the Fleece Trawler's: 7 wide, 7 out from its front, 4 down. */
    public static final int POOL_HALF_WIDTH = 3, POOL_LENGTH = 7, POOL_DEPTH = 4;
    /** A pool this big (7x7x4) counts in full. */
    public static final int FULL_POOL = (POOL_HALF_WIDTH * 2 + 1) * POOL_LENGTH * POOL_DEPTH;
    /** Ticks in a Minecraft day; the tide comes in twice in one. */
    public static final int DAY = 24_000;

    public enum Status { FLOWING, NO_WATER, NO_SHEEP, FULL, OVERFLOWING }

    /** Its pool's outline colour: a deep sea blue. */
    public static final int AREA_COLOR = 0xFF3FA6E0;
    public static final int DATA_COUNT = 11;

    /** Its one module, a power buffer: it only fills itself. */
    private final GeneratorEnergy energy = install(com.jax3.barelyfunctionalcontraptions.machine.EnergyModule.of(
            new GeneratorEnergy(Tuning.TIDAL_BASIN_CAPACITY, this::setChanged))).handler();
    private Status status = Status.NO_WATER;
    private int pool, sheep, generating, lastSignal;
    /** The tide, -1 (lowest) to 1 (highest), and the moon's index (0 full to 4 new), as of its last tick. */
    private float tide;
    private int moon;
    /** Where in the day it is, 0 to 23,999, or -1 in a dimension with no day. */
    private int dayPos = -1;
    private boolean showArea;
    /** Ticks towards the next overflow while it's overflowing. */
    private int overflowTicks;
    /** Water sources it has spilt (for its window and the tests). */
    private int spills;
    /** For tests: a fixed time of day and moon (-1 = the world's), and the overflow's odds (Quirks.NONE = config). */
    private long timeOverride = -1;
    private int moonOverride = -1;
    private double overflowOverride = Quirks.NONE;

    /** What its window shows: status, sheep, most sheep, pool, FE/t (two halves), tide x1000, moon, area shown, buffer %, time of day (-1 with no day). */
    private final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> status.ordinal();
                case 1 -> sheep;
                case 2 -> Tuning.TIDAL_BASIN_MAX_SHEEP;
                case 3 -> pool;
                case 4 -> generating & 0xFFFF;
                case 5 -> generating >>> 16;
                case 6 -> Math.round(tide * 1000);
                case 7 -> moon;
                case 8 -> showArea ? 1 : 0;
                case 9 -> bufferPercent();
                case 10 -> dayPos;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public TidalBasinBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TIDAL_BASIN.get(), pos, state);
    }

    // ------------------------------------------------------------------ the tide

    /** Whether the tide is coming in at {@code dayTime} (from dawn to noon, and from dusk to midnight). */
    public static boolean rising(long dayTime) {
        return Mth.sin((float) (Math.floorMod(dayTime, DAY) * 2 * Math.PI * 2 / DAY)) > 0;
    }

    /** The tide's lang key at {@code dayTime}: high or low within a few minutes of the turn, otherwise rising or falling. */
    public static String tideKey(long dayTime) {
        float tide = tide(dayTime);
        return tide >= 0.98F ? "tide.high" : tide <= -0.98F ? "tide.low" : rising(dayTime) ? "tide.rising" : "tide.falling";
    }

    /** The tide at {@code dayTime}: -1 at dawn and dusk (low), 1 at noon and midnight (high). */
    public static float tide(long dayTime) {
        return -Mth.cos((float) (Math.floorMod(dayTime, DAY) * 2 * Math.PI * 2 / DAY));
    }

    /** How much the moon swells the tide: 1.5 at full moon (index 0), 1 at the quarters, 0.5 at new moon (index 4). */
    public static double moonFactor(int moonIndex) {
        return 1 + (Tuning.TIDAL_BASIN_FULL_MOON - 1) * Math.cos(Math.floorMod(moonIndex, 8) * Math.PI / 4);
    }

    /** How much its pool counts: 0 under the least it needs, then a half rising to all at a full 7x7x4. */
    public static double poolFactor(int pool) {
        if (pool < Tuning.TIDAL_BASIN_MIN_POOL) return 0;
        return 0.5 + 0.5 * Math.min(1.0, pool / (double) FULL_POOL);
    }

    /** FE/t from {@code sheep} Tide sheep in a pool of {@code pool} sources, at tide {@code tide} under moon {@code moonIndex}. */
    public static int power(int sheep, int pool, float tide, int moonIndex) {
        int counted = Math.clamp(sheep, 0, Tuning.TIDAL_BASIN_MAX_SHEEP);
        double share = counted * poolFactor(pool);
        double mean = ModConfigs.getInt(ModConfigs.SERVER.tidalMeanPerSheep) * share;
        double swing = ModConfigs.getInt(ModConfigs.SERVER.tidalSwingPerSheep) * share * moonFactor(moonIndex);
        return (int) Math.max(0, Math.round(mean + swing * tide));
    }

    /** The most it could ever make: four sheep in a full pool at a full-moon high tide. */
    public static int mostPower() {
        return power(Tuning.TIDAL_BASIN_MAX_SHEEP, FULL_POOL, 1, 0);
    }

    // ------------------------------------------------------------------ its pool and its sheep

    /** The box its pool is looked for in: the 7x7 in front of it, from its own level to three blocks below. */
    public AABB poolBox() {
        Direction facing = getBlockState().getValue(TidalBasinBlock.FACING);
        Direction side = facing.getClockWise();
        BlockPos near = worldPosition.relative(facing).relative(side, -POOL_HALF_WIDTH).below(POOL_DEPTH - 1);
        BlockPos far = worldPosition.relative(facing, POOL_LENGTH).relative(side, POOL_HALF_WIDTH);
        return AABB.encapsulatingFullBlocks(near, far);
    }

    /** How many water source blocks are in its pool. */
    public int countPool(ServerLevel level) {
        AABB box = poolBox();
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed((int) box.minX, (int) box.minY, (int) box.minZ, (int) box.maxX - 1, (int) box.maxY - 1, (int) box.maxZ - 1)) {
            var fluid = level.getFluidState(p);
            if (fluid.is(FluidTags.WATER) && fluid.isSource()) count++;
        }
        return count;
    }

    /** The Tide sheep swimming in its pool (up to the most that count). */
    public int countSheep(ServerLevel level) {
        List<Sheep> swimming = level.getEntitiesOfClass(Sheep.class, poolBox().expandTowards(0, 2, 0),
                s -> FleeceTrawlerBlockEntity.isTideSheep(s) && s.isInWater());
        return Math.min(swimming.size(), Tuning.TIDAL_BASIN_MAX_SHEEP);
    }

    // ------------------------------------------------------------------ ticking

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, TidalBasinBlockEntity be) {
        boolean recount = level.getGameTime() % 20 == Math.floorMod(pos.asLong(), 20);
        if (recount) {
            be.pool = be.countPool(level);
            be.sheep = be.countSheep(level);
        }
        be.dayPos = be.timeOverride >= 0 ? (int) Math.floorMod(be.timeOverride, (long) DAY)
                : level.dimensionType().defaultClock().isPresent() ? (int) Math.floorMod(level.getDefaultClockTime(), (long) DAY) : -1;
        be.tide = be.dayPos < 0 ? 0 : tide(be.dayPos);
        be.moon = be.moonOverride >= 0 ? be.moonOverride
                : level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.MOON_PHASE, pos).index();
        be.generating = power(be.sheep, be.pool, be.tide, be.moon);
        be.energy.generate(be.generating);
        be.energy.pushToNeighbours(level, pos, Tuning.TIDAL_BASIN_OUTPUT_PER_TICK,
                (dir, target) -> dir == state.getValue(TidalBasinBlock.FACING)); // not into its own pool
        boolean full = be.energy.getAmountAsInt() >= be.energy.getCapacityAsInt();
        Status before = be.status;
        be.status = be.pool < Tuning.TIDAL_BASIN_MIN_POOL ? Status.NO_WATER : be.sheep <= 0 ? Status.NO_SHEEP
                : full && be.tide >= Tuning.TIDAL_BASIN_HIGH_WATER ? Status.OVERFLOWING : full ? Status.FULL : Status.FLOWING;
        if (be.status == Status.OVERFLOWING) be.overflow(level);
        else be.overflowTicks = 0;
        if (be.status != before || recount) { // once a second, so Jade's output and tide keep up
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        int signal = be.comparatorSignal();
        if (signal != be.lastSignal) {
            be.lastSignal = signal;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
        if (be.generating > 0 && level.getGameTime() % 40 == 0) {
            var middle = net.minecraft.world.phys.Vec3.atCenterOf(pos.relative(state.getValue(TidalBasinBlock.FACING), 4));
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, middle.x, pos.getY() - 0.5, middle.z, 3 + Math.round(be.tide * 2 + 2), 2.5, 0.3, 2.5, 0.05);
        }
    }

    /**
     * Overflowing: every {@code overflowSeconds} (0 = never) it puts a water source on an empty block round the rim of
     * its pool, at the water's level, standing on something solid. Off in GameTests unless a test turns it on.
     */
    private void overflow(ServerLevel level) {
        int seconds = ModConfigs.getInt(ModConfigs.SERVER.tidalOverflowSeconds);
        if (seconds <= 0 || Quirks.off(overflowOverride)) return;
        if (++overflowTicks < seconds * 20) return;
        overflowTicks = 0;
        spill(level);
    }

    /** Puts one water source on a random empty block round the rim of its pool; whether it found one. */
    public boolean spill(ServerLevel level) {
        List<BlockPos> rim = rim(level);
        if (rim.isEmpty()) return false;
        BlockPos at = rim.get(level.getRandom().nextInt(rim.size()));
        level.setBlock(at, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
        level.sendParticles(ParticleTypes.SPLASH, at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, 24, 0.4, 0.2, 0.4, 0.1);
        level.playSound(null, at, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.3F);
        spills++;
        setChanged();
        return true;
    }

    /** The empty blocks round the rim of its pool, at its top level, with something solid under them. */
    public List<BlockPos> rim(ServerLevel level) {
        AABB box = poolBox();
        int y = (int) box.maxY - 1;
        List<BlockPos> rim = new ArrayList<>();
        for (int x = (int) box.minX - 1; x <= (int) box.maxX; x++) {
            for (int z = (int) box.minZ - 1; z <= (int) box.maxZ; z++) {
                boolean edge = x == (int) box.minX - 1 || x == (int) box.maxX || z == (int) box.minZ - 1 || z == (int) box.maxZ;
                if (!edge) continue;
                BlockPos p = new BlockPos(x, y, z);
                if (p.equals(worldPosition)) continue;
                if (level.getBlockState(p).isAir() && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) rim.add(p);
            }
        }
        return rim;
    }

    // ------------------------------------------------------------------ for players, windows, panels and tests

    public EnergyHandler getEnergyHandler() {
        return energy;
    }

    public Status status() {
        return status;
    }

    public String statusKey() {
        return status.name().toLowerCase(Locale.ROOT);
    }

    public int generating() {
        return generating;
    }

    public int pool() {
        return pool;
    }

    public int sheepCount() {
        return sheep;
    }

    public float tide() {
        return tide;
    }

    public int moon() {
        return moon;
    }

    public int spills() {
        return spills;
    }

    public int bufferPercent() {
        int capacity = energy.getCapacityAsInt();
        return capacity <= 0 ? 0 : (int) (100L * energy.getAmountAsInt() / capacity);
    }

    /** The comparator reads the tide: 1 at the lowest to 15 at the highest, and 0 while it makes nothing. */
    public int comparatorSignal() {
        return generating <= 0 ? 0 : 1 + Math.round(14 * (tide + 1) / 2);
    }

    /** Tests: a fixed time of day (-1 = the world's). */
    public void setTimeOverride(long time) {
        this.timeOverride = time;
    }

    /** Tests: a fixed moon (0 full to 4 new; -1 = the world's). */
    public void setMoonOverride(int moon) {
        this.moonOverride = moon;
    }

    /** Tests: overflow even with the quirks off ({@link Quirks#NONE} = as configured). */
    public void setOverflowOverride(double override) {
        this.overflowOverride = override;
    }

    /** Tests: fills its buffer. */
    public void fill() {
        energy.generate(energy.getCapacityAsInt());
    }

    // ------------------------------------------------------------------ its pool's outline, and its window

    @Override
    public boolean showsArea() {
        return showArea;
    }

    @Override
    public void setShowsArea(boolean show) {
        showArea = show;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public AABB displayedArea() {
        return poolBox();
    }

    @Override
    public int areaColor() {
        return AREA_COLOR;
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.barelyfunctionalcontraptions.tidal_basin");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory, Player player) {
        return new com.jax3.barelyfunctionalcontraptions.menu.TidalBasinMenu(containerId, inventory, this, data);
    }

    // ------------------------------------------------------------------ saving and syncing

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input); // its module: energy
        status = Status.values()[Math.floorMod(input.getIntOr("status", Status.NO_WATER.ordinal()), Status.values().length)];
        pool = input.getIntOr("pool", 0);
        sheep = input.getIntOr("sheep", 0);
        generating = input.getIntOr("generating", 0);
        tide = input.getFloatOr("tide", 0);
        moon = input.getIntOr("moon", 0);
        spills = input.getIntOr("spills", 0);
        showArea = input.getBooleanOr("show_area", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output); // its module
        output.putInt("status", status.ordinal());
        output.putInt("pool", pool);
        output.putInt("sheep", sheep);
        output.putInt("generating", generating);
        output.putFloat("tide", tide);
        output.putInt("moon", moon);
        output.putInt("spills", spills);
        output.putBoolean("show_area", showArea);
    }

    /** Clients get everything it saves (Jade reads it). */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }
}
