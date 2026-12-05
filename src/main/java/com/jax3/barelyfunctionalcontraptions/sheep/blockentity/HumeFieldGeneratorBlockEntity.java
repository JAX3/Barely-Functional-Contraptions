package com.jax3.barelyfunctionalcontraptions.sheep.blockentity;

import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.HumeFieldGeneratorBlock;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * The Hume Field Generator's workings, held by its bottom north-west block.
 *
 * <ul>
 *     <li>Every {@code ticksPerRoll} ticks (a second) its field rolls a <b>random</b> amount of FE from its range now
 *     (see the Sculk sheep below), and makes that much every tick until the next roll.</li>
 *     <li>It has <b>no energy buffer</b>: that tick's FE goes straight into whatever touches any of its twelve blocks
 *     (cables, cubes, machines), and whatever they don't take is lost. Nothing can be pulled from it.</li>
 *     <li>It offers the FE to its neighbours in turn, starting with a different one each tick, so no one of them always
 *     gets first pick.</li>
 *     <li><b>Sculk sheep</b> (any sheep whose resource has the {@code sculk} feature) within {@code sculkRadius} blocks
 *     <b>tune</b> its field: with none it rolls between {@code untunedMin} and {@code untunedMax} (0-800), and each one,
 *     up to {@code maxSculkSheep}, raises the low end by {@code minPerSheep} and the high end by {@code maxPerSheep}
 *     (four: 600-1,200). More sheep, more power and smaller swings.</li>
 *     <li>Every {@code pulseInterval} ticks its field <b>pulses</b>: a burst of purple particles and a deep hum (just
 *     for show).</li>
 * </ul>
 *
 * It's on the machine frame with no modules switched on: nothing to save, store or connect.
 */
public class HumeFieldGeneratorBlockEntity extends com.jax3.barelyfunctionalcontraptions.sheep.machine.MachineFrame
        implements net.minecraft.world.MenuProvider {
    /** How many rolls its window's trace shows (the last one the roll now), and how many its average is over. */
    public static final int HISTORY = 28, AVERAGE_OVER = 10;
    /** Values synced to the window: generated, delivered, average, min and max (two shorts each), status, receivers, the trace. */
    public static final int DATA_COUNT = 14 + HISTORY;
    /** Where the trace starts in its synced values. */
    public static final int TRACE_DATA = 14;

    /** How its power is going, for the window, Jade and the status lamp. */
    public enum Status {
        /** Nothing touching it takes power: all it makes is lost. */
        NOTHING_CONNECTED(0xFFE35D5D),
        /** Its neighbours took some, the rest was lost (they're full, or can't take that much a tick). */
        WASTING(0xFFE8B23A),
        /** Its neighbours took everything it made. */
        DELIVERING(0xFF55D66B),
        /** Its field makes nothing (both ends of its range are 0). */
        IDLE(0xFFAEB4C6);

        public final int color;

        Status(int color) {
            this.color = color;
        }

        public static Status byId(int id) {
            Status[] all = values();
            return id >= 0 && id < all.length ? all[id] : NOTHING_CONNECTED;
        }
    }

    /** Each block touching the machine, relative to this block, and the face of it the machine touches. */
    private static final List<Neighbour> NEIGHBOURS = neighbours();

    private record Neighbour(BlockPos offset, Direction side) {}

    private int generated;
    /** The comparator signal last sent to neighbours. */
    private int lastSignal;
    private int delivered;
    private long totalDelivered;
    private int start;
    private int pulses;
    private int receivers;
    /** Sculk sheep steadying its field, counted at each roll. */
    private int sculk;
    private Status status = Status.NOTHING_CONNECTED;
    /** The last {@link #HISTORY} ticks, oldest first from {@link #head}: what it made and what was taken. */
    private final int[] madeHistory = new int[HISTORY], takenHistory = new int[HISTORY];
    /** The trace's slot for the roll now; the ones before it are the rolls before. */
    private int head;
    /** Ticks until its field rolls a new amount, and the FE taken so far during this roll (over how many ticks). */
    private int untilRoll;
    private long rollTaken;
    private int rollTicks;
    /** Ticks until its field next pulses. */
    private int untilPulse = -1;

    private final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int index) {
            if (index >= TRACE_DATA) return sample(index - TRACE_DATA);
            return switch (index) {
                case 0 -> generated & 0xFFFF;
                case 1 -> generated >>> 16;
                case 2 -> delivered & 0xFFFF;
                case 3 -> delivered >>> 16;
                case 4 -> average() & 0xFFFF;
                case 5 -> average() >>> 16;
                case 6 -> steadyMin() & 0xFFFF;
                case 7 -> steadyMin() >>> 16;
                case 8 -> steadyMax() & 0xFFFF;
                case 9 -> steadyMax() >>> 16;
                case 10 -> status.ordinal();
                case 11 -> receivers;
                case 12 -> Math.min(Short.MAX_VALUE, Math.max(0, untilPulse));
                case 13 -> sculk;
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

    public HumeFieldGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HUME_FIELD_GENERATOR.get(), pos, state);
    }

    private static List<Neighbour> neighbours() {
        List<Neighbour> list = new ArrayList<>();
        for (int part = 0; part < 4; part++) {
            for (int layer = 0; layer < HumeFieldGeneratorBlock.LAYERS; layer++) {
                BlockPos inside = new BlockPos(part & 1, layer, part >> 1);
                for (Direction dir : Direction.values()) {
                    BlockPos out = inside.relative(dir);
                    boolean ownBlock = out.getX() >= 0 && out.getX() <= 1 && out.getZ() >= 0 && out.getZ() <= 1
                            && out.getY() >= 0 && out.getY() < HumeFieldGeneratorBlock.LAYERS;
                    if (!ownBlock) list.add(new Neighbour(out, dir.getOpposite()));
                }
            }
        }
        return List.copyOf(list);
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, HumeFieldGeneratorBlockEntity be) {
        if (--be.untilRoll <= 0 || be.generated < rangeMin() || be.generated > rangeMax()) be.newRoll(level, pos);
        be.receivers = 0;
        be.delivered = be.generated > 0 ? be.offer(level, pos, be.generated) : 0;
        if (be.generated <= 0) be.receivers = be.countReceivers(level, pos);
        be.totalDelivered += be.delivered;
        be.status = be.generated <= 0 ? Status.IDLE : be.receivers == 0 ? Status.NOTHING_CONNECTED
                : be.delivered < be.generated ? Status.WASTING : Status.DELIVERING;
        be.tickPulse(level, pos);
        int signal = be.comparatorSignal();
        if (signal != be.lastSignal) {
            be.lastSignal = signal;
            // Any of its twelve blocks gives the signal, so tell the neighbours of every one.
            for (int layer = 0; layer < HumeFieldGeneratorBlock.LAYERS; layer++) {
                for (int dx = 0; dx < 2; dx++) {
                    for (int dz = 0; dz < 2; dz++) level.updateNeighbourForOutputSignal(pos.offset(dx, layer, dz), state.getBlock());
                }
            }
        }
        // This roll's slot in the trace: what it makes, and what was taken on average over its ticks so far.
        be.rollTaken += be.delivered;
        be.rollTicks++;
        be.madeHistory[be.head] = be.generated;
        be.takenHistory[be.head] = (int) (be.rollTaken / be.rollTicks);
    }

    /** Its field rolls a new amount (the trace moves on to a new slot), held for {@code ticksPerRoll} ticks. */
    private void newRoll(ServerLevel level, BlockPos origin) {
        if (rollTicks > 0) head = (head + 1) % HISTORY;
        sculk = countSculk(level, origin);
        generated = roll(level, steadyMin(), steadyMax());
        untilRoll = Math.max(1, ModConfigs.getInt(ModConfigs.SERVER.humeFieldTicksPerRoll));
        rollTaken = 0;
        rollTicks = 0;
    }

    /** Ticks until its field rolls a new amount. */
    public int untilRoll() {
        return Math.max(0, untilRoll);
    }

    /** Counts down to its field's next pulse, and pulses when it gets there (never, with {@code pulseInterval} 0). */
    private void tickPulse(ServerLevel level, BlockPos origin) {
        int interval = ModConfigs.getInt(ModConfigs.SERVER.humeFieldPulseInterval);
        if (interval <= 0) {
            untilPulse = 0;
            return;
        }
        if (untilPulse < 0 || untilPulse > interval) untilPulse = interval;
        if (--untilPulse <= 0) {
            pulse(level, origin);
            untilPulse = interval;
        }
    }

    /** The middle of the machine, where its pulse comes from. */
    public static net.minecraft.world.phys.Vec3 centre(BlockPos origin) {
        return new net.minecraft.world.phys.Vec3(origin.getX() + 1.0, origin.getY() + 1.4, origin.getZ() + 1.0);
    }

    /** Its field pulses: purple particles burst from its core and it hums. Just for show. */
    public void pulse(ServerLevel level, BlockPos origin) {
        var centre = centre(origin);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, centre.x, centre.y, centre.z, 60, 0.9, 1.1, 0.9, 0.08);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH, centre.x, centre.y + 1.2, centre.z, 16, 0.6, 0.3, 0.6, 0.02);
        // The Sculk sheep steadying it soak up a little of the pulse.
        for (var sheep : sculkSheep(level, origin)) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SCULK_SOUL, sheep.getX(), sheep.getY() + sheep.getBbHeight(), sheep.getZ(), 2, 0.2, 0.1, 0.2, 0.02);
        }
        level.playSound(null, origin.offset(1, 1, 1), net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT, net.minecraft.sounds.SoundSource.BLOCKS,
                1.2F, 0.55F + level.getRandom().nextFloat() * 0.1F);
        pulses++;
    }

    /** The field's untuned ends (no Sculk sheep), the smaller first. */
    private static int untunedMin() {
        return Math.min(ModConfigs.getInt(ModConfigs.SERVER.humeFieldUntunedMin), ModConfigs.getInt(ModConfigs.SERVER.humeFieldUntunedMax));
    }

    private static int untunedMax() {
        return Math.max(ModConfigs.getInt(ModConfigs.SERVER.humeFieldUntunedMin), ModConfigs.getInt(ModConfigs.SERVER.humeFieldUntunedMax));
    }

    /** The whole span its rolls can come from: the untuned low end up to the high end with every Sculk sheep counted. */
    public static int rangeMin() {
        return steadyMin(0);
    }

    public static int rangeMax() {
        return steadyMax(ModConfigs.getInt(ModConfigs.SERVER.humeFieldMaxSculk));
    }

    /** Whether this is a Sculk sheep, which steadies the field. */
    public static boolean isSculkSheep(net.minecraft.world.entity.Entity entity) {
        return com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepFeatureEvents.has(entity,
                com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepAppearance.Feature.SCULK);
    }

    /** The space round the machine where Sculk sheep steady it. */
    public static net.minecraft.world.phys.AABB fieldArea(BlockPos origin) {
        int r = Tuning.HUME_FIELD_SCULK_RADIUS;
        return new net.minecraft.world.phys.AABB(origin.getX(), origin.getY(), origin.getZ(),
                origin.getX() + 2, origin.getY() + HumeFieldGeneratorBlock.LAYERS, origin.getZ() + 2).inflate(r);
    }

    private static List<net.minecraft.world.entity.animal.sheep.Sheep> sculkSheep(ServerLevel level, BlockPos origin) {
        if (ModConfigs.getInt(ModConfigs.SERVER.humeFieldMaxSculk) <= 0) return List.of();
        return level.getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, fieldArea(origin), HumeFieldGeneratorBlockEntity::isSculkSheep);
    }

    /** Sculk sheep near it, up to {@code maxSculkSheep}. */
    public static int countSculk(ServerLevel level, BlockPos origin) {
        return Math.min(ModConfigs.getInt(ModConfigs.SERVER.humeFieldMaxSculk), sculkSheep(level, origin).size());
    }

    /** The low end of the range its rolls come from with this many Sculk sheep tuning it: each raises it by {@code minPerSheep}. */
    public static int steadyMin(int sculk) {
        int n = Math.max(0, Math.min(sculk, ModConfigs.getInt(ModConfigs.SERVER.humeFieldMaxSculk)));
        return Math.min(untunedMin() + n * ModConfigs.getInt(ModConfigs.SERVER.humeFieldMinPerSheep), steadyMaxRaw(n));
    }

    /** The high end with this many Sculk sheep: each raises it by {@code maxPerSheep}. */
    public static int steadyMax(int sculk) {
        return steadyMaxRaw(Math.max(0, Math.min(sculk, ModConfigs.getInt(ModConfigs.SERVER.humeFieldMaxSculk))));
    }

    private static int steadyMaxRaw(int n) {
        return untunedMax() + n * ModConfigs.getInt(ModConfigs.SERVER.humeFieldMaxPerSheep);
    }

    public int steadyMin() {
        return steadyMin(sculk);
    }

    public int steadyMax() {
        return steadyMax(sculk);
    }

    /** Sculk sheep steadying its field (counted at its last roll). */
    public int sculk() {
        return sculk;
    }

    /** How many blocks touching it take power, without offering any. */
    private int countReceivers(ServerLevel level, BlockPos origin) {
        int found = 0;
        for (Neighbour n : NEIGHBOURS) {
            BlockPos at = origin.offset(n.offset());
            if (level.isLoaded(at) && level.getCapability(Capabilities.Energy.BLOCK, at, n.side()) != null) found++;
        }
        return found;
    }

    /**
     * Tick {@code i} of the trace (0 the oldest) packed in 16 bits for the window: the high byte what it made as a
     * share of the range's top (0-255), the low byte the share of that its neighbours took (0-255).
     */
    private int sample(int i) {
        int at = (head + 1 + i) % HISTORY; // oldest first, the roll now last
        int made = madeHistory[at], taken = takenHistory[at];
        int top = Math.max(1, rangeMax());
        int height = Math.min(255, (int) Math.round(255.0 * made / top));
        int share = made <= 0 ? 0 : Math.min(255, (int) Math.round(255.0 * taken / made));
        return (height << 8) | share;
    }

    /** FE/t it made on average over its last {@link #AVERAGE_OVER} rolls (the roll now and those before it it's had). */
    public int average() {
        long sum = 0;
        int count = 0;
        for (int i = 0; i < AVERAGE_OVER; i++) {
            int made = madeHistory[Math.floorMod(head - i, HISTORY)];
            if (made <= 0 && i > 0) break; // not that many rolls yet
            sum += made;
            count++;
        }
        return count == 0 ? 0 : (int) (sum / count);
    }

    /** A roll's FE per tick: a random amount between {@code min} and {@code max}. */
    private static int roll(ServerLevel level, int min, int max) {
        return level.getRandom().nextIntBetweenInclusive(Math.min(min, max), Math.max(min, max));
    }

    /** Offers {@code amount} FE to the blocks touching the machine in turn; how much they took (the rest is lost). */
    private int offer(ServerLevel level, BlockPos origin, int amount) {
        int left = amount;
        int count = NEIGHBOURS.size();
        start = (start + 1) % count;
        for (int i = 0; i < count; i++) {
            Neighbour n = NEIGHBOURS.get((start + i) % count);
            BlockPos at = origin.offset(n.offset());
            if (!level.isLoaded(at)) continue;
            EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, at, n.side());
            if (target == null) continue;
            receivers++; // counted even once it's all gone, for the window
            if (left <= 0) continue;
            try (Transaction tx = Transaction.openRoot()) {
                int taken = target.insert(left, tx);
                tx.commit();
                left -= Math.max(0, taken);
            }
        }
        return amount - left;
    }

    // ------------------------------------------------------------------ readouts

    /** FE its field made on the last tick. */
    /**
     * The comparator signal: what this roll makes against the most the field can make (four Sculk sheep's best), up
     * to 15, and at least 1 while it makes anything. It changes with every roll, so a circuit can follow the field.
     */
    public int comparatorSignal() {
        int most = Math.max(1, rangeMax());
        return generated <= 0 ? 0 : Math.min(15, (int) (((long) generated * 15 + most - 1) / most));
    }

    public int generated() {
        return generated;
    }

    /** FE its neighbours took on the last tick (the rest of {@link #generated} was lost). */
    public int delivered() {
        return delivered;
    }

    /** FE lost on the last tick: made, but nothing took it. */
    public int lost() {
        return generated - delivered;
    }

    /** How many of the blocks touching it take power. */
    public int receivers() {
        return receivers;
    }

    public Status status() {
        return status;
    }

    /** Ticks until its field next pulses (0 if it never does). */
    public int untilPulse() {
        return Math.max(0, untilPulse);
    }

    /** How many times its field has pulsed since it was loaded. */
    public int pulses() {
        return pulses;
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.barelyfunctionalcontraptions.hume_field_generator");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory,
                                                                         net.minecraft.world.entity.player.Player player) {
        return new com.jax3.barelyfunctionalcontraptions.sheep.menu.HumeFieldGeneratorMenu(containerId, inventory, this, data);
    }

    /** FE its neighbours have taken since it was loaded. */
    public long totalDelivered() {
        return totalDelivered;
    }
}
