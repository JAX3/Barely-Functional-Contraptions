package com.jax3.barelyfunctionalcontraptions.blockentity;

import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.block.BlazeFurnaceBlock;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.furnace.FurnaceBoostDataMap;
import com.jax3.barelyfunctionalcontraptions.furnace.FurnaceHeat;
import com.jax3.barelyfunctionalcontraptions.furnace.FurnaceHeatManager;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;

/**
 * The Blaze Sheep Furnace: makes Forge Energy from the heat of the sheep around it.
 *
 * <ul>
 *     <li><b>Heat:</b> every half second it looks for heat sources ({@link FurnaceHeat}, data-driven; the Blaze sheep
 *     by default) with their feet in {@link #heatingArea}: the 3x3 columns centred on the furnace, at its own height
 *     and the block above (so sheep standing on it and right around it count). A sheared sheep or a lamb has no flames
 *     and gives nothing until its fleece grows back.</li>
 *     <li><b>Falloff:</b> the hottest {@code maxHeatSources} count, and each one after the first adds a little less
 *     (80, 150, 210, 260 FE/t for 1-4 Blaze sheep). A source in water or rain gives its {@code wet_multiplier} (half).</li>
 *     <li><b>Boost:</b> boost items ({@link FurnaceBoostDataMap}; a Blaze Rod doubles the output for 30 seconds) go in
 *     its one slot by hand, hopper or pipe. One burns at a time, only while there is heat to boost.</li>
 * </ul>
 * It stores {@code capacity} FE and pushes it into every block around it; cables and machines can also pull from it.
 * Its comparator signal is one level per 20 FE/t it is making.
 */
public class BlazeFurnaceBlockEntity extends com.jax3.barelyfunctionalcontraptions.machine.MachineFrame implements com.jax3.barelyfunctionalcontraptions.machine.InventoryHolder, AreaDisplay, net.minecraft.world.MenuProvider {
    /** Ticks between looks for heat sources. */
    public static final int SCAN_INTERVAL = 10;
    /** FE/t per comparator level. */
    public static final int FE_PER_SIGNAL = 20;
    public static final int AREA_COLOR = 0xFFFF8A1F;
    /** Number of values synced to the window ({@link com.jax3.barelyfunctionalcontraptions.menu.BlazeFurnaceMenu}). */
    public static final int DATA_COUNT = 18;

    // Its modules: a power buffer (out on every side) and the boost slot (in only: hoppers and pipes can't take it back).
    private final GeneratorEnergy energy = install(com.jax3.barelyfunctionalcontraptions.machine.EnergyModule.of(new GeneratorEnergy(20_000, this::setChanged))).handler();
    /** Its I/O panel: what hoppers and pipes may do with its items on each face (every face both ways at first). */
    private final com.jax3.barelyfunctionalcontraptions.machine.SideConfig sides = install(new com.jax3.barelyfunctionalcontraptions.machine.SideConfig(this));
    private final com.jax3.barelyfunctionalcontraptions.machine.MachineInventory inventory = install(com.jax3.barelyfunctionalcontraptions.machine.MachineInventory.builder()
            .input("boost_items", this::acceptsBoost).build());
    private int boostTicks;
    /** How long the boost burning now lasts in all, for the window's countdown. */
    private int boostDuration;
    private double boostMultiplier = 1.0;
    private boolean showArea;

    /** FE/t from heat alone, set on each scan. */
    private int heat;
    /** FE/t made on the last tick, boost included. */
    private int generating;
    /** The entities heating it, by id: synced to clients for the flame particles. */
    private int[] heaters = new int[0];
    private int scanCooldown;
    private int lastSignal;

    private final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int index) {
            int maxHeat = maxHeat();
            int best = bestPower();
            return switch (index) {
                case 0 -> energy.getAmountAsInt() & 0xFFFF;
                case 1 -> energy.getAmountAsInt() >>> 16;
                case 2 -> energy.getCapacityAsInt() & 0xFFFF;
                case 3 -> energy.getCapacityAsInt() >>> 16;
                case 4 -> generating & 0xFFFF;
                case 5 -> generating >>> 16;
                case 6 -> heat & 0xFFFF;
                case 7 -> heat >>> 16;
                case 8 -> maxHeat & 0xFFFF;
                case 9 -> maxHeat >>> 16;
                case 10 -> heaters.length;
                case 11 -> ModConfigs.getInt(ModConfigs.SERVER.blazeFurnaceMaxHeaters);
                case 12 -> Math.min(0xFFFF, boostTicks);
                case 13 -> Math.min(0xFFFF, boostDuration);
                case 14 -> (int) Math.round(boostMultiplier() * 100);
                case 15 -> showArea ? 1 : 0;
                case 16 -> best & 0xFFFF;
                case 17 -> best >>> 16;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Server-authoritative; the client-side menu keeps its own SimpleContainerData copy.
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    /** The hottest loaded heat source's power: what one of the best heat sources gives. */
    public static int bestPower() {
        int best = 0;
        for (var entry : FurnaceHeatManager.sources()) best = Math.max(best, entry.getValue().power());
        return best;
    }

    /** Most heat a furnace can get from the hottest heat sources (before a boost): the top of the window's column. */
    public static int maxHeat() {
        int max = ModConfigs.getInt(ModConfigs.SERVER.blazeFurnaceMaxHeaters);
        return combine(java.util.Collections.nCopies(max, (double) bestPower()), max, Tuning.BLAZE_FURNACE_FALLOFF);
    }

    public BlazeFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLAZE_FURNACE.get(), pos, state);
    }

    /**
     * The heating area: the columns within {@code [blaze_furnace] radius} blocks of the furnace (5x5 at the default
     * radius 2), at its height and the block above. A mob counts when its feet are inside. The area outline shows the
     * same box. The config is synced, so clients draw the outline at the server's radius.
     */
    public static AABB heatingArea(BlockPos pos) {
        return heatingArea(pos, ModConfigs.getInt(ModConfigs.SERVER.blazeFurnaceRadius));
    }

    /** The heating area at {@code radius}: (2 radius + 1) x (2 radius + 1) columns, two blocks tall. */
    public static AABB heatingArea(BlockPos pos, int radius) {
        int r = Math.max(0, radius);
        return new AABB(pos.getX() - r, pos.getY(), pos.getZ() - r, pos.getX() + r + 1, pos.getY() + 2, pos.getZ() + r + 1);
    }

    /**
     * FE/t from heat sources giving {@code powers} FE/t each: the hottest {@code max} of them, each one after the first
     * adding {@code falloff} less of its power than the one before.
     */
    public static int combine(List<Double> powers, int max, double falloff) {
        List<Double> sorted = new ArrayList<>(powers);
        sorted.sort(Comparator.reverseOrder());
        double total = 0;
        for (int i = 0; i < Math.min(max, sorted.size()); i++) {
            total += sorted.get(i) * Math.max(0.0, 1.0 - falloff * i);
        }
        return (int) Math.round(total);
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, BlazeFurnaceBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(ServerLevel level, BlockPos pos, BlockState state) {
        energy.resize(Tuning.BLAZE_FURNACE_CAPACITY);
        if (--scanCooldown <= 0) {
            scanCooldown = SCAN_INTERVAL;
            scan(level, pos, state);
            if (heat > 0) maybeSpark(level, pos);
        }
        // A boost item burns only while there is heat to boost.
        if (boostTicks <= 0 && heat > 0) startBoost();
        double multiplier = boostTicks > 0 ? boostMultiplier : 1.0;
        if (boostTicks > 0 && heat > 0) {
            boostTicks--;
            if (boostTicks == 0) {
                boostMultiplier = 1.0;
                setChanged();
            }
        }
        generating = (int) Math.round(heat * multiplier);
        energy.generate(generating);
        push(level, pos);
        int signal = comparatorSignal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
        boolean lit = generating > 0;
        if (state.getValue(BlazeFurnaceBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(BlazeFurnaceBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    /** Looks for heat sources in the area and works out the heat. */
    public void scan(ServerLevel level, BlockPos pos, BlockState state) {
        AABB area = heatingArea(pos);
        List<Double> powers = new ArrayList<>();
        List<Entity> found = new ArrayList<>();
        for (Entity entity : level.getEntities((Entity) null, area, e -> area.contains(e.position()))) {
            Optional<FurnaceHeat> source = FurnaceHeatManager.heatOf(entity);
            if (source.isEmpty()) continue;
            powers.add(source.get().powerFor(entity));
            found.add(entity);
        }
        int max = ModConfigs.getInt(ModConfigs.SERVER.blazeFurnaceMaxHeaters);
        // Keep its Blaze sheep close: call strays back while it has room for more heat.
        SheepAttraction.claim(found, level.getGameTime());
        if (attractsSheep()) SheepAttraction.attract(level, area, s -> FurnaceHeatManager.heatOf(s).isPresent(), max - found.size(), level.getGameTime());
        int newHeat = combine(powers, max, Tuning.BLAZE_FURNACE_FALLOFF);
        int[] ids = found.stream().limit(max).mapToInt(Entity::getId).sorted().toArray();
        boolean changed = !Arrays.equals(ids, heaters);
        heat = newHeat;
        heaters = ids;
        if (changed) {
            setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            if (ids.length > 0) {
                com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.awardNearby(level, pos,
                        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.AUTO_SHEAR_RADIUS,
                        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.BLAZE_FURNACE);
            }
        }
    }

    /** This furnace's own fire odds, for tests ({@link com.jax3.barelyfunctionalcontraptions.machine.Quirks#NONE}: the config's). */
    private double fireChanceOverride = com.jax3.barelyfunctionalcontraptions.machine.Quirks.NONE;

    public void setFireChanceOverride(double chance) {
        fireChanceOverride = chance;
    }

    /** Fires the furnace's sparks have lit since it was loaded. */
    private int fires;

    /**
     * Now and then ({@code fireChance} a scan) a spark from its burning sheep lands beside something flammable in or
     * round its area and lights a fire there. It tries a few spots; stone and metal round it are safe.
     */
    private void maybeSpark(ServerLevel level, BlockPos pos) {
        double chance = com.jax3.barelyfunctionalcontraptions.machine.Quirks.chance(ModConfigs.getDouble(ModConfigs.SERVER.blazeFurnaceFireChance), fireChanceOverride);
        if (chance <= 0 || level.getRandom().nextDouble() >= chance) return;
        int r = ModConfigs.getInt(ModConfigs.SERVER.blazeFurnaceRadius) + 1;
        var random = level.getRandom();
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos at = pos.offset(random.nextIntBetweenInclusive(-r, r), random.nextIntBetweenInclusive(-1, 2), random.nextIntBetweenInclusive(-r, r));
            if (lightFireAt(level, at)) {
                fires++;
                return;
            }
        }
    }

    /** Lights a fire at {@code at} if it's air beside something flammable and fire can stand there. */
    public static boolean lightFireAt(ServerLevel level, BlockPos at) {
        if (!level.getBlockState(at).isAir()) return false;
        boolean flammable = false;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            BlockPos next = at.relative(dir);
            if (level.getBlockState(next).isFlammable(level, next, dir.getOpposite())) {
                flammable = true;
                break;
            }
        }
        if (!flammable) return false;
        BlockState fire = net.minecraft.world.level.block.BaseFireBlock.getState(level, at);
        if (!fire.canSurvive(level, at)) return false;
        level.setBlock(at, fire, Block.UPDATE_ALL);
        level.playSound(null, at, net.minecraft.sounds.SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 1.4F);
        return true;
    }

    /** Fires it has lit since it was loaded. */
    public int fires() {
        return fires;
    }

    private void startBoost() {
        ItemStack boostItems = inventory.get(0);
        FurnaceBoostDataMap.Boost boost = FurnaceBoostDataMap.of(boostItems);
        if (boost == null) return;
        boostItems.shrink(1);
        boostTicks = boost.duration();
        boostDuration = boost.duration();
        boostMultiplier = boost.multiplier();
        setChanged();
    }

    private void push(ServerLevel level, BlockPos pos) {
        energy.pushToNeighbours(level, pos, Tuning.BLAZE_FURNACE_OUTPUT_PER_TICK, (dir, target) -> level.getBlockEntity(target) instanceof BlazeFurnaceBlockEntity); // furnaces don't charge each other
    }

    // ------------------------------------------------------------------ accessors

    public EnergyHandler getEnergyHandler() {
        return energy;
    }

    /** FE/t made on the last tick, boost included. */
    public int generating() {
        return generating;
    }

    /** FE/t from heat alone. */
    public int heat() {
        return heat;
    }

    /** How many heat sources it is using. */
    public int heaterCount() {
        return heaters.length;
    }

    /** Ids of the entities heating it (client side too). */
    public int[] heaters() {
        return heaters;
    }

    public int boostTicks() {
        return boostTicks;
    }

    public double boostMultiplier() {
        return boostTicks > 0 ? boostMultiplier : 1.0;
    }

    public ItemStack boostItems() {
        return inventory.get(0);
    }

    public int comparatorSignal() {
        return Math.min(15, (generating + FE_PER_SIGNAL - 1) / FE_PER_SIGNAL);
    }

    /**
     * Puts boost items from {@code stack} into the slot. Returns how many went in (the stack is shrunk by that many,
     * unless {@code player} is in creative mode).
     */
    public int insertBoost(ItemStack stack, @Nullable Player player) {
        if (!canPlaceItem(0, stack)) return 0;
        ItemStack boostItems = inventory.get(0);
        int room = boostItems.isEmpty() ? stack.getMaxStackSize() : boostItems.getMaxStackSize() - boostItems.getCount();
        int move = Math.min(room, stack.getCount());
        if (move <= 0) return 0;
        if (boostItems.isEmpty()) inventory.set(0, stack.copyWithCount(move));
        else boostItems.grow(move);
        if (player == null || !player.getAbilities().instabuild) stack.shrink(move);
        setChanged();
        return move;
    }

    /** It calls its sheep back only while a Sheep Attractor is fitted to it. */
    @Override
    public boolean takesAttractor() {
        return true;
    }

    @Override
    public boolean attractsSheep() {
        return level != null && com.jax3.barelyfunctionalcontraptions.block.SheepAttractorBlock.fitted(level, worldPosition);
    }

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
        return heatingArea(worldPosition);
    }

    @Override
    public int areaColor() {
        return AREA_COLOR;
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.barelyfunctionalcontraptions.blaze_furnace");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory, Player player) {
        return new com.jax3.barelyfunctionalcontraptions.menu.BlazeFurnaceMenu(containerId, inventory, this, data);
    }

    // ------------------------------------------------------------------ the boost slot (its inventory module)

    @Override
    public com.jax3.barelyfunctionalcontraptions.machine.MachineInventory inventory() {
        return inventory;
    }

    /** Only boost items go in, and only on top of the same item. */
    private boolean acceptsBoost(ItemStack stack) {
        ItemStack boostItems = inventory.get(0);
        return FurnaceBoostDataMap.of(stack) != null && (boostItems.isEmpty() || ItemStack.isSameItemSameComponents(boostItems, stack));
    }

    // ------------------------------------------------------------------ persistence and sync

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input); // its modules: energy and the boost slot
        boostTicks = input.getIntOr("boost_ticks", 0);
        boostDuration = input.getIntOr("boost_duration", boostTicks);
        boostMultiplier = input.getDoubleOr("boost_multiplier", 1.0);
        showArea = input.getBooleanOr("show_area", false);
        heaters = input.getIntArray("heaters").orElse(new int[0]);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output); // its modules
        output.putInt("boost_ticks", boostTicks);
        output.putInt("boost_duration", boostDuration);
        output.putDouble("boost_multiplier", boostMultiplier);
        output.putBoolean("show_area", showArea);
    }

    /** Clients get the area setting and the heaters (for the flames); entity ids only make sense while loaded. */
    @Override
    protected void writeClientData(CompoundTag tag) {
        tag.putBoolean("show_area", showArea);
        tag.putIntArray("heaters", heaters);
    }
}
