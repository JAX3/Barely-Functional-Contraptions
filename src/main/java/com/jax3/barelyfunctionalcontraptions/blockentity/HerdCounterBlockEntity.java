package com.jax3.barelyfunctionalcontraptions.blockentity;

import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.entity.SheepStats;
import com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/**
 * The Herd Counter: counts the sheep in the pen in front of its screen and puts the count on a comparator. It needs no
 * power.
 *
 * <ul>
 *     <li><b>Area:</b> {@code radius} (3) blocks out, so the 7x7 in front of its screen, from a block below it to three
 *     above. Every {@code interval} (a second) it counts the sheep in it.</li>
 *     <li><b>Counts:</b> all of them, the grown ones and the lambs, the grown ones ready to shear (fleece on) and the
 *     sheared ones, the ones low on infusion, how many of each resource, and their average and best stats.</li>
 *     <li><b>Mode:</b> what its screen shows and its comparator reads ({@link Mode}): every sheep, the ones ready to
 *     shear, the sheared ones, the lambs, the ones low on infusion, or Full (15 once there are as many as its target).
 *     Each sheep counted adds {@code signalPerSheep} (1), up to 15.</li>
 *     <li><b>Filter:</b> a resource wool or spawn egg (or plain wool, or a plain sheep's egg) narrows every mode to the
 *     sheep of that resource.</li>
 * </ul>
 */
public class HerdCounterBlockEntity extends BlockEntity implements AreaDisplay, net.minecraft.world.MenuProvider {
    public static final int AREA_COLOR = 0xFFE8ECF5;
    /** The filter key for sheep with no infusion. */
    public static final String PLAIN = "plain";
    /** Sheep it must count at once for the players near it to earn Count Your Sheep. */
    public static final int ADVANCEMENT_SHEEP = 20;

    /**
     * One resource in its pen: how many sheep, how many of those are ready to shear, and their average stats. {@link #key}
     * is the resource's id, or {@link #PLAIN}.
     */
    public record Row(String key, int count, int ready, float yield, float growth, float endurance) {
        void write(CompoundTag tag) {
            tag.putString("key", key);
            tag.putInt("count", count);
            tag.putInt("ready", ready);
            tag.putFloat("yield", yield);
            tag.putFloat("growth", growth);
            tag.putFloat("endurance", endurance);
        }

        static Row read(CompoundTag tag) {
            return new Row(tag.getStringOr("key", PLAIN), tag.getIntOr("count", 0), tag.getIntOr("ready", 0),
                    tag.getFloatOr("yield", 1), tag.getFloatOr("growth", 1), tag.getFloatOr("endurance", 1));
        }
    }

    /** What its screen shows and its comparator reads. */
    public enum Mode {
        COUNT(s -> true),
        READY(s -> !s.isBaby() && !s.isSheared()),
        SHEARED(s -> !s.isBaby() && s.isSheared()),
        LAMBS(Sheep::isBaby),
        LOW_INFUSION(HerdCounterBlockEntity::lowOnInfusion),
        FULL(s -> true);

        final Predicate<Sheep> counts;

        Mode(Predicate<Sheep> counts) {
            this.counts = counts;
        }

        public static Mode byId(int id) {
            Mode[] all = values();
            return all[Math.floorMod(id, all.length)];
        }

        public Mode next() {
            return byId(ordinal() + 1);
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Horizontal speed (blocks a tick) above which a sheep may be counted twice. */
    public static final double DASH_SPEED = 0.2;

    private Mode mode = Mode.COUNT;
    /** Whether it averages its counts over {@code steadySeconds}, smoothing out double counts. */
    private boolean steady;
    private final java.util.ArrayDeque<Integer> history = new java.util.ArrayDeque<>();
    /** Whether its last count had a sheep counted twice. */
    private boolean doubled;
    private ItemStack filter = ItemStack.EMPTY;
    private int target = -1;
    private boolean showArea;
    private int cooldown;
    private int lastSignal;

    /** What it counted last time. */
    private int total, lambs, ready, sheared, low, value;
    private final Map<String, Integer> byResource = new LinkedHashMap<>();
    private float averageYield, averageGrowth, averageEndurance;
    private SheepStats best = SheepStats.WILD;
    /** Each resource in its pen, most first (synced to clients for its window). */
    private List<Row> rows = List.of();
    /** What clients last heard, so it only sends when something changed. */
    private int syncedHash;

    public HerdCounterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HERD_COUNTER.get(), pos, state);
    }

    public static int radius() {
        return Tuning.HERD_COUNTER_RADIUS;
    }

    /** The pen it watches: the square {@code radius} out, in front of its screen. */
    public static AABB area(BlockPos pos, Direction facing) {
        int r = radius();
        BlockPos centre = pos.relative(facing, r + 1);
        return new AABB(centre.getX() - r, pos.getY() - 1, centre.getZ() - r, centre.getX() + r + 1, pos.getY() + 4, centre.getZ() + r + 1);
    }

    /** Whether {@code sheep} has an infusion with less than {@code lowInfusion} of its uses left. */
    public static boolean lowOnInfusion(Sheep sheep) {
        SheepInfusion infusion = SheepInfusionEvents.getInfusion(sheep);
        if (!infusion.isInfused()) return false;
        return SheepInfusionEvents.getInfusedResource(sheep)
                .map(r -> infusion.usesRemaining() < Tuning.HERD_COUNTER_LOW_INFUSION * SheepInfusionEvents.infusionUses(sheep, r))
                .orElse(false);
    }

    /** The resource a sheep is counted under: its infusion's id, or {@link #PLAIN}. */
    public static String resourceKey(Sheep sheep) {
        return SheepInfusionEvents.getInfusion(sheep).resource().map(Identifier::toString).orElse(PLAIN);
    }

    /**
     * The resource an item stands for as a filter: a resource wool or spawn egg its resource, plain wool or a sheep's
     * spawn egg {@link #PLAIN}; anything else null (not a filter).
     */
    public static @Nullable String filterKey(ItemStack stack) {
        if (stack.isEmpty()) return null;
        Identifier wool = ResourceWoolItem.getResourceId(stack);
        if (wool != null) return wool.toString();
        if (stack.getItem() instanceof ResourceSheepSpawnEggItem) {
            Identifier egg = stack.get(ModDataComponents.SHEEP_RESOURCE.get());
            return egg == null ? null : egg.toString();
        }
        if (stack.is(ItemTags.WOOL) || stack.is(Items.SHEEP_SPAWN_EGG)) return PLAIN;
        return null;
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, HerdCounterBlockEntity be) {
        if (--be.cooldown > 0) return;
        be.cooldown = Tuning.HERD_COUNTER_INTERVAL;
        be.count(level, pos, state);
    }

    /** Counts the sheep in its area, then updates its screen and its comparator. */
    public void count(ServerLevel level, BlockPos pos, BlockState state) {
        AABB area = area(pos, state.getValue(HerdCounterBlock.FACING));
        // A Quantum sheep that has blinked out isn't there to count.
        List<Sheep> sheep = level.getEntitiesOfClass(Sheep.class, area, s -> s.isAlive() && area.contains(s.position())
                && !com.jax3.barelyfunctionalcontraptions.entity.QuantumSheep.isGone(s));
        // Counting a Quantum sheep observes it: it stays put until the next count.
        for (Sheep s : sheep) com.jax3.barelyfunctionalcontraptions.entity.QuantumSheep.observe(level, s, Tuning.HERD_COUNTER_INTERVAL + 10);
        total = sheep.size();
        lambs = ready = sheared = low = 0;
        byResource.clear();
        long yield = 0, growth = 0, endurance = 0;
        int bestYield = 1, bestGrowth = 1, bestEndurance = 1;
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, float[]> sums = new LinkedHashMap<>(); // ready, yield, growth, endurance
        String key = filterKey(filter);
        int matched = 0;
        boolean glitch = ModConfigs.SERVER.herdDoubleCount.get();
        doubled = false;
        for (Sheep s : sheep) {
            if (s.isBaby()) lambs++;
            else if (s.isSheared()) sheared++;
            else ready++;
            if (lowOnInfusion(s)) low++;
            counts.merge(resourceKey(s), 1, Integer::sum);
            SheepStats stats = SheepInfusionEvents.getStats(s);
            float[] sum = sums.computeIfAbsent(resourceKey(s), k -> new float[4]);
            if (!s.isBaby() && !s.isSheared()) sum[0]++;
            sum[1] += stats.yield();
            sum[2] += stats.growth();
            sum[3] += stats.endurance();
            yield += stats.yield();
            growth += stats.growth();
            endurance += stats.endurance();
            bestYield = Math.max(bestYield, stats.yield());
            bestGrowth = Math.max(bestGrowth, stats.growth());
            bestEndurance = Math.max(bestEndurance, stats.endurance());
            if ((key == null || key.equals(resourceKey(s))) && mode.counts.test(s)) {
                matched++;
                // Barely functional: a sheep dashing past its screen is sometimes counted twice.
                if (glitch && s.getDeltaMovement().horizontalDistance() > DASH_SPEED && level.getRandom().nextBoolean()) {
                    matched++;
                    doubled = true;
                }
            }
        }
        sorted.addAll(counts.entrySet());
        sorted.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        List<Row> newRows = new ArrayList<>();
        for (var e : sorted) {
            byResource.put(e.getKey(), e.getValue());
            float[] sum = sums.get(e.getKey());
            int n = e.getValue();
            newRows.add(new Row(e.getKey(), n, (int) sum[0], sum[1] / n, sum[2] / n, sum[3] / n));
        }
        rows = List.copyOf(newRows);
        averageYield = total == 0 ? 0 : yield / (float) total;
        averageGrowth = total == 0 ? 0 : growth / (float) total;
        averageEndurance = total == 0 ? 0 : endurance / (float) total;
        best = new SheepStats(bestYield, bestGrowth, bestEndurance);
        if (steady) {
            history.addLast(matched);
            int samples = Math.max(1, Tuning.HERD_COUNTER_STEADY_SECONDS * 20 / Tuning.HERD_COUNTER_INTERVAL);
            while (history.size() > samples) history.removeFirst();
            double sum = 0;
            for (int n : history) sum += n;
            matched = (int) Math.round(sum / history.size());
        } else {
            history.clear();
        }
        if (matched != value) {
            value = matched;
            setChanged();
        }
        int hash = java.util.Objects.hash(value, total, lambs, ready, sheared, low, rows, averageYield, averageGrowth, averageEndurance, best, steady);
        if (hash != syncedHash) {
            syncedHash = hash;
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        int signal = comparatorSignal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
        if (total >= ADVANCEMENT_SHEEP) ModAdvancements.awardNearby(level, pos, ModAdvancements.AUTO_SHEAR_RADIUS, ModAdvancements.COUNT_YOUR_SHEEP);
    }

    // ------------------------------------------------------------------ settings

    public Mode mode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        cooldown = 0; // recount at once
        sync();
    }

    public ItemStack filter() {
        return filter;
    }

    public boolean steady() {
        return steady;
    }

    public void setSteady(boolean on) {
        steady = on;
        history.clear();
        cooldown = 0;
        sync();
    }

    /** Whether its last count had a sheep counted twice. */
    public boolean doubled() {
        return doubled;
    }

    /** Filters to {@code stack}'s resource (a copy of one is kept), or clears the filter with an empty stack. */
    public void setFilter(ItemStack stack) {
        filter = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        cooldown = 0;
        sync();
    }

    /** How many sheep Full mode waits for. */
    public int target() {
        return target > 0 ? target : Tuning.HERD_COUNTER_FULL_TARGET;
    }

    public void setTarget(int target) {
        this.target = Math.max(1, Math.min(64, target));
        cooldown = 0;
        sync();
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    // ------------------------------------------------------------------ readings

    /** What its mode counts (with its filter): the number on its screen. */
    public int value() {
        return value;
    }

    public int total() {
        return total;
    }

    public int lambs() {
        return lambs;
    }

    public int ready() {
        return ready;
    }

    public int sheared() {
        return sheared;
    }

    public int lowInfusion() {
        return low;
    }

    /** Each resource in its pen, most first, with its ready sheep and average stats (both sides). */
    public List<Row> rows() {
        return rows;
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.barelyfunctionalcontraptions.herd_counter");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory,
                                                                          net.minecraft.world.entity.player.Player player) {
        return new com.jax3.barelyfunctionalcontraptions.menu.HerdCounterMenu(containerId, inventory, this);
    }

    /** Sheep of each resource ({@link #PLAIN} for none), most first. */
    public Map<String, Integer> byResource() {
        return byResource;
    }

    public float averageYield() {
        return averageYield;
    }

    public float averageGrowth() {
        return averageGrowth;
    }

    public float averageEndurance() {
        return averageEndurance;
    }

    public SheepStats best() {
        return best;
    }

    /** Full: 15 once it counts its target, else 0. Every other mode: {@code signalPerSheep} for each sheep, up to 15. */
    public int comparatorSignal() {
        if (mode == Mode.FULL) return value >= target() ? 15 : 0;
        return Math.min(15, value * Tuning.HERD_COUNTER_SIGNAL_PER_SHEEP);
    }

    @Override
    public boolean showsArea() {
        return showArea;
    }

    @Override
    public void setShowsArea(boolean show) {
        showArea = show;
        sync();
    }

    @Override
    public AABB displayedArea() {
        return area(worldPosition, getBlockState().getValue(HerdCounterBlock.FACING));
    }

    @Override
    public int areaColor() {
        return AREA_COLOR;
    }

    // ------------------------------------------------------------------ persistence and sync

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        mode = Mode.byId(in.getIntOr("mode", 0));
        filter = in.read("filter", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        target = in.getIntOr("target", -1);
        showArea = in.getBooleanOr("show_area", false);
        value = in.getIntOr("value", 0);
        steady = in.getBooleanOr("steady", false);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("mode", mode.ordinal());
        if (!filter.isEmpty()) out.store("filter", ItemStack.OPTIONAL_CODEC, filter);
        out.putInt("target", target);
        out.putBoolean("show_area", showArea);
        out.putInt("value", value);
        out.putBoolean("steady", steady);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Clients get what its screen shows: the count, the mode, the target, the filter's resource and the area setting. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("mode", mode.ordinal());
        tag.putInt("value", value);
        tag.putInt("target", target());
        tag.putBoolean("show_area", showArea);
        tag.putBoolean("steady", steady);
        String key = filterKey(filter);
        if (key != null) tag.putString("filter_key", key);
        tag.putIntArray("summary", new int[]{total, lambs, ready, sheared, low, best.yield(), best.growth(), best.endurance()});
        tag.putFloat("avg_yield", averageYield);
        tag.putFloat("avg_growth", averageGrowth);
        tag.putFloat("avg_endurance", averageEndurance);
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (Row row : rows) {
            CompoundTag r = new CompoundTag();
            row.write(r);
            list.add(r);
        }
        tag.put("rows", list);
        return tag;
    }

    /** The filter's resource as the client knows it (from {@link #getUpdateTag}), or null. */
    private @Nullable String clientFilter;

    @Override
    public void handleUpdateTag(ValueInput input) {
        mode = Mode.byId(input.getIntOr("mode", 0));
        value = input.getIntOr("value", 0);
        target = input.getIntOr("target", -1);
        showArea = input.getBooleanOr("show_area", false);
        steady = input.getBooleanOr("steady", false);
        clientFilter = input.getString("filter_key").orElse(null);
        int[] summary = input.getIntArray("summary").orElse(new int[8]);
        if (summary.length >= 8) {
            total = summary[0];
            lambs = summary[1];
            ready = summary[2];
            sheared = summary[3];
            low = summary[4];
            best = new SheepStats(summary[5], summary[6], summary[7]);
        }
        averageYield = input.getFloatOr("avg_yield", 0);
        averageGrowth = input.getFloatOr("avg_growth", 0);
        averageEndurance = input.getFloatOr("avg_endurance", 0);
        List<Row> list = new ArrayList<>();
        for (CompoundTag r : input.read("rows", CompoundTag.CODEC.listOf()).orElse(List.of())) list.add(Row.read(r));
        rows = List.copyOf(list);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ValueInput input) {
        handleUpdateTag(input);
    }

    /** The filter's resource key, on either side. */
    public @Nullable String filterResource() {
        String key = filterKey(filter);
        return key != null ? key : clientFilter;
    }
}
