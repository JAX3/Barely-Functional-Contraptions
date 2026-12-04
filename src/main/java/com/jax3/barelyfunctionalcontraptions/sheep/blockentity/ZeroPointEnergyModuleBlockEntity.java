package com.jax3.barelyfunctionalcontraptions.sheep.blockentity;

import com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock;
import com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModBlockEntities;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * A Zero Point Energy Module. Every few ticks it looks along its facing (up or down) for a partner: the nearest module
 * in the same column that faces back at it, with only see-through blocks in between and at least {@code minGap}
 * blocks of open space. A linked pair makes {@code energyPerBlock} FE/t for every block of gap, half going into each
 * module's buffer. The two buffers act as one pool: the energy capability of either module reaches both, and each
 * module pushes from the pool into its neighbours, so the pair's full output can be taken from either end.
 *
 * <p>The link distance and rate are synced to the client, which draws the beam and shows them in Jade. Stained glass
 * (blocks or panes) in the gap colours the whole beam, mixed like a beacon beam's: the first one sets the colour, and
 * every different one after that mixes with the colour so far. The floor module, which draws the beam, works out the
 * colour sections and syncs them too; the beam is drawn in the last (fully mixed) one.</p>
 *
 * <p>The beam is dangerous: the floor module hurts every living thing touching it ({@code beamDamage}, with its own
 * "vaporised by a Zero Point beam" death message) and sets it on fire for {@code beamBurnSeconds}.</p>
 *
 * <p><b>Power comes from a Dragon sheep</b> (any sheep whose resource has {@link com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepAppearance.Feature#WINGS
 * wings}). The beam catches one that touches it and holds it, floating, sending it back and forth from one module to
 * the other at {@code shuttleSpeed} blocks a second. While it holds one the pair makes {@code energyPerBlock} FE/t for
 * every block of gap; with none it makes nothing. Dragon sheep aren't burned. The lead module holds the sheep and moves
 * it; its partner reads the lead's. The sheep is let go (it drops, and walks as before) when the link breaks or a
 * module is removed; a sheep left floating by a module that's gone lets itself go ({@link #onSheepTick}).</p>
 */
public class ZeroPointEnergyModuleBlockEntity extends com.jax3.barelyfunctionalcontraptions.sheep.machine.MachineFrame implements net.minecraft.world.MenuProvider {
    private static final int SCAN_INTERVAL = 5;

    /** Its one module, its own buffer (saved with it); cables see the pair's ({@link #energyFor}). */
    private final Storage energy = install(com.jax3.barelyfunctionalcontraptions.sheep.machine.EnergyModule.of(new Storage())).handler();
    /** What neighbours see on every face: this module's buffer plus its partner's. */
    private final PairEnergy pairEnergy = new PairEnergy();
    /** Distance in blocks to the partner (2 = one block of gap), or 0 when not linked. */
    private int linkDistance;
    /** The comparator signal last sent to neighbours. */
    private int lastSignal;
    /** 1 while the beam holds a Dragon sheep, else 0 (the lead module holds it; its partner copies this). */
    private int dragons;
    /** The Dragon sheep the beam holds (lead module only), or null. */
    private java.util.@org.jspecify.annotations.Nullable UUID held;
    /** How far along the beam the held sheep is, 0 (by the lead module) to 1 (by its partner), and which way it's going. */
    private double travel;
    private boolean outward = true;
    /** Ticks the held sheep has been missing (its chunk not loaded yet): after a while the beam gives up on it. */
    private int missingTicks;
    /** FE this module adds to its own buffer every tick (its half of the pair's output). */
    private int generating;
    private long lastTickPushed;
    private ZeroPointLink link = ZeroPointLink.NO_MODULE;
    /** The beam's colour sections, as pairs of (start, in blocks above this module; ARGB colour). Floor module only. */
    private int[] beamSections = new int[0];
    /** How far along the column the last scan stopped (the partner, the blocking block or the range limit). */
    private int stoppedAt;
    /** FE that left this module's buffer this second (through either module), and the last second's average. */
    private int outThisSecond;
    private int outRate;
    private final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> pairEnergy.getAmountAsInt() & 0xFFFF;
                case 1 -> pairEnergy.getAmountAsInt() >>> 16;
                case 2 -> pairEnergy.getCapacityAsInt() & 0xFFFF;
                case 3 -> pairEnergy.getCapacityAsInt() >>> 16;
                case 4 -> generating & 0xFFFF;
                case 5 -> generating >>> 16;
                case 6 -> getPairOutput() & 0xFFFF;
                case 7 -> getPairOutput() >>> 16;
                case 8 -> linkDistance;
                case 9 -> getPairOutRate() & 0xFFFF;
                case 10 -> getPairOutRate() >>> 16;
                case 11 -> getBlockState().getValue(ZeroPointEnergyModuleBlock.FACING).get3DDataValue();
                case 12 -> link.ordinal();
                case 13 -> stoppedAt;
                case 14 -> ModConfigs.getInt(ModConfigs.SERVER.zpeMaxRange);
                case 15 -> dragons;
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
    public static final int DATA_COUNT = 16;

    public ZeroPointEnergyModuleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ZERO_POINT_ENERGY_MODULE.get(), pos, state);
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        energy.refreshLimits();
        if (Math.floorMod(level.getGameTime() + pos.asLong(), SCAN_INTERVAL) == 0) {
            updateLink(level, pos, state);
        }
        if (generating > 0) energy.generate(generating);
        pushEnergy(level, pos);
        int signal = comparatorSignal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
        if (linkDistance > 0 && isLead(state.getValue(ZeroPointEnergyModuleBlock.FACING))) {
            burnEntitiesInBeam(level, pos);
            tickShuttle(level, pos, state.getValue(ZeroPointEnergyModuleBlock.FACING));
        }
        if (level.getGameTime() % 20 == 0) {
            outRate = outThisSecond / 20;
            outThisSecond = 0;
        }
    }

    /**
     * Client-side tick handler, set by the client entry point (the hum is a client-only sound instance, so this class
     * mustn't refer to it directly). Does nothing on a dedicated server.
     */
    public static java.util.function.Consumer<ZeroPointEnergyModuleBlockEntity> clientTickHandler = be -> {};

    /** Called every client tick: starts the energy hum while linked (see ZeroPointHumSound). */
    public void clientTick() {
        clientTickHandler.accept(this);
    }

    /** Rescans the column and stores the result, syncing it to clients when it changes. */
    public void updateLink(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(ZeroPointEnergyModuleBlock.FACING);
        ZeroPointLink.Scan scan = scan(level, pos, facing);
        link = scan.link();
        stoppedAt = scan.stoppedAt();
        int distance = scan.distance();
        if (distance <= 0 && held != null) releaseHeld(level);
        int dragonCount = distance <= 0 ? 0 : isLead(facing) ? (held != null ? 1 : 0)
                : level.getBlockEntity(pos.relative(facing, distance)) instanceof ZeroPointEnergyModuleBlockEntity lead ? lead.dragons : 0;
        int pairRate = pairOutput(distance, dragonCount);
        // The lead module keeps the odd FE so the pair adds up to exactly pairRate.
        int share = isLead(facing) ? (pairRate + 1) / 2 : pairRate / 2;
        int[] sections = isLead(facing) ? beamSections(level, pos, facing, distance) : new int[0];
        if (distance == linkDistance && share == generating && dragonCount == dragons && java.util.Arrays.equals(sections, beamSections)) return;
        dragons = dragonCount;
        linkDistance = distance;
        generating = share;
        beamSections = sections;
        boolean linked = distance > 0;
        if (state.getValue(ZeroPointEnergyModuleBlock.LINKED) != linked) {
            level.setBlock(pos, state.setValue(ZeroPointEnergyModuleBlock.LINKED, linked), Block.UPDATE_ALL);
        }
        setChanged();
        level.sendBlockUpdated(pos, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** Distance to the module this one links with, or 0. */
    public static int findPartner(Level level, BlockPos pos, Direction facing) {
        return scan(level, pos, facing).distance();
    }

    /**
     * Scans the column in front of the emitter. The beam passes through air, glass and anything else that does not
     * fully block the view; the first module or solid block ends the search, and the result says which it was.
     */
    public static ZeroPointLink.Scan scan(Level level, BlockPos pos, Direction facing) {
        int maxRange = ModConfigs.getInt(ModConfigs.SERVER.zpeMaxRange);
        int minGap = ModConfigs.getInt(ModConfigs.SERVER.zpeMinGap);
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int i = 1; i <= maxRange; i++) {
            cursor.move(facing);
            if (!level.isLoaded(cursor) || level.isOutsideBuildHeight(cursor)) return new ZeroPointLink.Scan(0, ZeroPointLink.NO_MODULE, i);
            BlockState state = level.getBlockState(cursor);
            if (state.is(ModBlocks.ZERO_POINT_ENERGY_MODULE.get())) {
                if (state.getValue(ZeroPointEnergyModuleBlock.FACING) != facing.getOpposite()) return new ZeroPointLink.Scan(0, ZeroPointLink.WRONG_FACING, i);
                if (i - 1 < minGap) return new ZeroPointLink.Scan(0, ZeroPointLink.TOO_CLOSE, i);
                return new ZeroPointLink.Scan(i, ZeroPointLink.LINKED, i);
            }
            if (state.canOcclude()) return new ZeroPointLink.Scan(0, ZeroPointLink.BLOCKED, i);
        }
        return new ZeroPointLink.Scan(0, ZeroPointLink.NO_MODULE, maxRange);
    }

    /**
     * Which module of a pair leads: the one pointing up, south or east (the positive way along the beam's axis). The
     * lead draws the beam, colours it, burns what touches it and keeps the odd FE, so each pair does those once.
     */
    public static boolean isLead(Direction facing) {
        return facing.getAxisDirection() == Direction.AxisDirection.POSITIVE;
    }

    /** The beam's damage type (data/barelyfunctionalcontraptions/damage_type/zero_point_beam.json). */
    public static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> BEAM_DAMAGE =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                    com.jax3.barelyfunctionalcontraptions.sheep.ResourcefulSheep.id("zero_point_beam"));
    /** Half the width of the beam's damage area: a little wider than the drawn glow (0.16), so touching it counts. */
    private static final double BEAM_HALF_WIDTH = 0.2;

    /**
     * The space the beam fills, from the lead emitter's tip (at {@code leadPos}, pointing {@code facing}) to its
     * partner's, for a pair this far apart. Both tips are at the middle of their blocks.
     */
    public static net.minecraft.world.phys.AABB beamArea(BlockPos leadPos, Direction facing, int distance) {
        net.minecraft.world.phys.Vec3 start = net.minecraft.world.phys.Vec3.atCenterOf(leadPos);
        net.minecraft.world.phys.Vec3 end = net.minecraft.world.phys.Vec3.atCenterOf(leadPos.relative(facing, distance));
        return new net.minecraft.world.phys.AABB(start, end).inflate(
                facing.getAxis() == Direction.Axis.X ? 0 : BEAM_HALF_WIDTH,
                facing.getAxis() == Direction.Axis.Y ? 0 : BEAM_HALF_WIDTH,
                facing.getAxis() == Direction.Axis.Z ? 0 : BEAM_HALF_WIDTH);
    }

    /**
     * Hurts and ignites every living thing in the beam (only the lead module does this, so each beam hits once).
     * Living things are only hurt twice a second at most by the normal hurt cooldown; creative and spectator players,
     * and anything invulnerable, are left alone by the usual damage rules.
     */
    private void burnEntitiesInBeam(ServerLevel level, BlockPos pos) {
        float damage = (float) ModConfigs.getDouble(ModConfigs.SERVER.zpeBeamDamage);
        if (damage <= 0) return;
        int burnSeconds = ModConfigs.getInt(ModConfigs.SERVER.zpeBeamBurnSeconds);
        var targets = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, beamArea(pos, getBlockState().getValue(ZeroPointEnergyModuleBlock.FACING), linkDistance),
                e -> e.isAlive() && !e.isSpectator() && !isDragonSheep(e));
        if (targets.isEmpty()) return;
        var source = level.damageSources().source(BEAM_DAMAGE);
        for (var target : targets) {
            if (target.hurtServer(level, source, damage) && burnSeconds > 0) target.igniteForSeconds(burnSeconds);
        }
    }

    /** Whether this is a Dragon sheep, which the beam doesn't burn and which boosts it. */
    public static boolean isDragonSheep(net.minecraft.world.entity.Entity entity) {
        return com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepFeatureEvents.has(entity,
                com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepAppearance.Feature.WINGS);
    }

    /** Its tag on a held sheep: the lead module's position, and whether the sheep had no AI before it was caught. */
    public static final String HELD_TAG = "barelyfunctionalcontraptions:zero_point_held";

    /** The Dragon sheep the beam holds now, if it's loaded. */
    public net.minecraft.world.entity.animal.sheep.@org.jspecify.annotations.Nullable Sheep heldSheep() {
        return held != null && level != null && level.getEntity(held) instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep ? sheep : null;
    }

    /** Whether the beam holds a Dragon sheep (either module of the pair). */
    public boolean isHolding() {
        return dragons > 0;
    }

    /**
     * The lead module's sheep: catches a Dragon sheep touching the beam if it holds none, and moves the one it holds a
     * step along the beam, turning round at each end.
     */
    private void tickShuttle(ServerLevel level, BlockPos pos, Direction facing) {
        var sheep = heldSheep();
        if (held != null && sheep == null) {
            if (++missingTicks > 200) {
                held = null;
                setChanged();
            }
            return;
        }
        if (sheep != null && (!sheep.isAlive() || !isDragonSheep(sheep))) {
            releaseHeld(level);
            return;
        }
        if (sheep == null) {
            var caught = level.getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, beamArea(pos, facing, linkDistance),
                    s -> s.isAlive() && isDragonSheep(s) && !s.getPersistentData().contains(HELD_TAG));
            if (caught.isEmpty()) return;
            sheep = caught.getFirst();
            catchSheep(level, pos, facing, sheep);
        }
        missingTicks = 0;
        double length = travelLength(facing, linkDistance, sheep);
        double step = length <= 0.01 ? 0 : ModConfigs.getDouble(ModConfigs.SERVER.zpeShuttleSpeed) / 20.0 / length;
        travel += outward ? step : -step;
        if (travel >= 1 || travel <= 0) {
            travel = Math.max(0, Math.min(1, travel));
            outward = travel <= 0;
            var end = sheep.position().add(0, sheep.getBbHeight() / 2, 0);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL, end.x, end.y, end.z, 6, 0.2, 0.2, 0.2, 0.02);
        }
        var at = shuttlePosition(pos, facing, linkDistance, travel, sheep);
        sheep.setPos(at.x, at.y, at.z);
        sheep.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        sheep.resetFallDistance();
        if (facing.getAxis().isHorizontal()) {
            float yaw = (outward ? facing : facing.getOpposite()).toYRot();
            sheep.setYRot(yaw);
            sheep.setYHeadRot(yaw);
            sheep.setYBodyRot(yaw);
        }
    }

    /** The beam takes hold of {@code sheep}: it floats, its own AI stops, and it starts where it is along the beam. */
    private void catchSheep(ServerLevel level, BlockPos pos, Direction facing, net.minecraft.world.entity.animal.sheep.Sheep sheep) {
        held = sheep.getUUID();
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putLong("Module", pos.asLong());
        tag.putBoolean("WasNoAi", sheep.isNoAi());
        sheep.getPersistentData().put(HELD_TAG, tag);
        sheep.setNoGravity(true);
        sheep.setNoAi(true);
        sheep.getNavigation().stop();
        double along = facing.getAxis().choose(sheep.getX(), sheep.getY(), sheep.getZ());
        double lo = facing.getAxis().choose(shuttlePosition(pos, facing, linkDistance, 0, sheep).x, shuttlePosition(pos, facing, linkDistance, 0, sheep).y,
                shuttlePosition(pos, facing, linkDistance, 0, sheep).z);
        double length = travelLength(facing, linkDistance, sheep);
        travel = length <= 0.01 ? 0.5 : Math.max(0, Math.min(1, (along - lo) / length));
        outward = true;
        var mid = sheep.position().add(0, sheep.getBbHeight() / 2, 0);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL, mid.x, mid.y, mid.z, 20, 0.3, 0.4, 0.3, 0.05);
        level.playSound(null, sheep, net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 1.4F);
        setChanged();
    }

    /** Lets go of the sheep the beam holds, if any: it drops and walks as before. */
    private void releaseHeld(net.minecraft.world.level.Level level) {
        var sheep = heldSheep();
        if (sheep != null) release(sheep);
        held = null;
        dragons = 0;
        setChanged();
    }

    /** Undoes a catch on {@code sheep}: gravity and its own AI (as they were) come back, and the tag goes. */
    public static void release(net.minecraft.world.entity.animal.sheep.Sheep sheep) {
        net.minecraft.nbt.CompoundTag tag = sheep.getPersistentData().getCompoundOrEmpty(HELD_TAG);
        sheep.setNoAi(tag.getBooleanOr("WasNoAi", false));
        sheep.setNoGravity(false);
        sheep.getPersistentData().remove(HELD_TAG);
    }

    /**
     * A held sheep checks now and then that the module holding it is still there and still holds it; if not (the
     * module went while the sheep's chunk wasn't loaded), it lets itself go.
     */
    public static void onSheepTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep) || !(sheep.level() instanceof ServerLevel level)) return;
        if ((sheep.tickCount + sheep.getId()) % 40 != 0 || !sheep.getPersistentData().contains(HELD_TAG)) return;
        BlockPos module = BlockPos.of(sheep.getPersistentData().getCompoundOrEmpty(HELD_TAG).getLongOr("Module", 0L));
        if (!level.isLoaded(module)) return;
        if (!(level.getBlockEntity(module) instanceof ZeroPointEnergyModuleBlockEntity be) || !sheep.getUUID().equals(be.held)) release(sheep);
    }

    /** How far the held sheep travels from one end to the other, in blocks. */
    private static double travelLength(Direction facing, int distance, net.minecraft.world.entity.animal.sheep.Sheep sheep) {
        double room = facing.getAxis() == Direction.Axis.Y ? distance - 1 - sheep.getBbHeight() : distance - 1 - sheep.getBbWidth();
        return Math.max(0, room);
    }

    /**
     * Where the held sheep stands (its feet) {@code travel} of the way along a beam from the lead module at
     * {@code leadPos}: centred on the beam, which runs through its body; along a vertical beam it rises from the lower
     * module to just under the upper one.
     */
    public static net.minecraft.world.phys.Vec3 shuttlePosition(BlockPos leadPos, Direction facing, int distance, double travel,
                                                               net.minecraft.world.entity.animal.sheep.Sheep sheep) {
        net.minecraft.world.phys.Vec3 centre = net.minecraft.world.phys.Vec3.atCenterOf(leadPos);
        double length = travelLength(facing, distance, sheep);
        if (facing.getAxis() == Direction.Axis.Y) {
            double y = leadPos.getY() + 1 + (length <= 0 ? Math.max(0, (distance - 1 - sheep.getBbHeight()) / 2) : travel * length);
            return new net.minecraft.world.phys.Vec3(centre.x, y, centre.z);
        }
        double start = 0.5 + sheep.getBbWidth() / 2;
        double offset = length <= 0 ? (distance) / 2.0 : start + travel * length;
        // Centred on the beam, but never sunk into the floor: a beam along the floor runs through the sheep's legs.
        double feet = Math.max(centre.y - sheep.getBbHeight() / 2, leadPos.getY());
        return new net.minecraft.world.phys.Vec3(centre.x + facing.getStepX() * offset, feet, centre.z + facing.getStepZ() * offset);
    }

    /** A module that goes lets go of the sheep its beam holds, whichever module of the pair it is. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null || level.isClientSide()) return;
        if (held != null) releaseHeld(level);
        if (linkDistance > 0 && state.hasProperty(ZeroPointEnergyModuleBlock.FACING)
                && level.getBlockEntity(pos.relative(state.getValue(ZeroPointEnergyModuleBlock.FACING), linkDistance)) instanceof ZeroPointEnergyModuleBlockEntity partner
                && partner.held != null) partner.releaseHeld(level);
    }

    /** The beam's default colour, used until it passes through stained glass. */
    public static final int BEAM_COLOR = 0xFF3FC8FF;

    /**
     * Colour sections of a beam going {@code distance} blocks from {@code pos} towards {@code facing}, with a beacon's rules: the beam
     * starts {@link #BEAM_COLOR}; the first block with a beacon colour (stained glass or panes, or a modded block that
     * colours beacon beams) replaces it, and each later one with a different colour starts a section with the average
     * of the two. Returned as (start, colour) pairs; empty when not linked.
     */
    public static int[] beamSections(Level level, BlockPos pos, Direction facing, int distance) {
        if (distance <= 0) return new int[0];
        it.unimi.dsi.fastutil.ints.IntArrayList out = new it.unimi.dsi.fastutil.ints.IntArrayList();
        out.add(0);
        out.add(BEAM_COLOR);
        boolean tinted = false;
        int color = BEAM_COLOR;
        for (int i = 1; i < distance; i++) {
            BlockPos at = pos.relative(facing, i);
            Integer glass = level.getBlockState(at).getBeaconColorMultiplier(level, at, pos);
            if (glass == null || (tinted && glass == color)) continue;
            color = tinted ? net.minecraft.util.ARGB.average(color, glass) : glass;
            tinted = true;
            out.add(i);
            out.add(color);
        }
        return out.toIntArray();
    }

    /**
     * Most FE a module gives out per tick (pushed and pulled): {@code maxOutput}, raised to the pair's whole output
     * when that is larger, so one module can always deliver everything the pair makes.
     */
    public static int outputLimit(int pairOutput) {
        return Math.max(ModConfigs.getInt(ModConfigs.SERVER.zpeMaxOutput), pairOutput);
    }

    /** This module's output limit; see {@link #outputLimit(int)}. */
    public int getOutputLimit() {
        return outputLimit(getPairOutput());
    }

    /** FE/t a pair this far apart makes while its beam holds a Dragon sheep (0 when not linked). */
    public static int pairOutput(int distance) {
        return pairOutput(distance, 1);
    }

    /**
     * FE/t a pair this far apart makes: {@code energyPerBlock} for every block of gap while its beam holds a Dragon
     * sheep ({@code dragons} 1), nothing without one.
     */
    public static int pairOutput(int distance, int dragons) {
        if (distance <= 0 || dragons <= 0) return 0;
        double rate = (double) ModConfigs.getInt(ModConfigs.SERVER.zpeEnergyPerBlock) * (distance - 1);
        return (int) Math.min(Integer.MAX_VALUE, Math.round(rate));
    }

    /** Pushes from the pair's pool (this buffer first, then the partner's) into every neighbouring receiver. */
    private void pushEnergy(ServerLevel level, BlockPos pos) {
        int budget = Math.min(pairEnergy.getAmountAsInt(), getOutputLimit());
        long pushed = 0;
        for (Direction dir : Direction.values()) {
            if (budget <= 0) break;
            BlockPos target = pos.relative(dir);
            if (level.getBlockEntity(target) instanceof ZeroPointEnergyModuleBlockEntity) continue;
            EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, target, dir.getOpposite());
            if (handler == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                int inserted = handler.insert(budget, tx);
                if (inserted <= 0) continue;
                int taken = pairEnergy.extract(inserted, tx);
                if (taken != inserted) continue; // should not happen: budget never exceeds the pool; roll back
                tx.commit();
                budget -= inserted;
                pushed += inserted;
            }
        }
        lastTickPushed = pushed;
    }

    /** The linked partner's block entity, or null when unlinked, unloaded, or the partner doesn't see this link. */
    public @org.jspecify.annotations.Nullable ZeroPointEnergyModuleBlockEntity partner() {
        if (linkDistance <= 0 || level == null) return null;
        Direction facing = getBlockState().getValue(ZeroPointEnergyModuleBlock.FACING);
        BlockPos other = worldPosition.relative(facing, linkDistance);
        if (!level.isLoaded(other)) return null;
        return level.getBlockEntity(other) instanceof ZeroPointEnergyModuleBlockEntity p && p.linkDistance == linkDistance ? p : null;
    }

    /** The energy capability on every face: the pair's pooled energy, output only. */
    public EnergyHandler getEnergyHandler() {
        return pairEnergy;
    }

    /**
     * The comparator signal: the pair's gap in blocks (1-15) while its beam holds a Dragon sheep and it makes power, 0
     * when it makes nothing.
     */
    public int comparatorSignal() {
        return dragons > 0 && generating > 0 && linkDistance > 1 ? Math.min(15, linkDistance - 1) : 0;
    }

    public int getLinkDistance() {
        return linkDistance;
    }

    /** FE/t this module adds to its own buffer (half the pair's output). */
    public int getGenerating() {
        return generating;
    }

    /** The whole pair's FE/t. */
    public int getPairOutput() {
        return pairOutput(linkDistance, dragons);
    }

    /** 1 while its beam holds a Dragon sheep, else 0. */
    public int getDragons() {
        return dragons;
    }

    /** FE in this module's own buffer (not counting the partner's). */
    public int getEnergyStored() {
        return energy.getAmountAsInt();
    }

    /** FE in the pair's pool: this buffer plus the partner's. */
    public int getPairEnergyStored() {
        return pairEnergy.getAmountAsInt();
    }

    public long getLastTickPushed() {
        return lastTickPushed;
    }

    public ZeroPointLink getLink() {
        return link;
    }

    /**
     * The colour the whole beam is drawn in: the blended colour of all the stained glass in the gap (the last colour
     * section), or {@link #BEAM_COLOR} with none.
     */
    public int getBeamColor() {
        return beamSections.length >= 2 ? beamSections[beamSections.length - 1] : BEAM_COLOR;
    }

    /** The beam's colour sections as (start, colour) pairs; see {@link #beamSections}. */
    public int[] getBeamSections() {
        return beamSections;
    }

    /** FE/t that left this module's buffer, averaged over the last second. */
    public int getOutRate() {
        return outRate;
    }

    /** FE/t that left the whole pair's pool, averaged over the last second. */
    public int getPairOutRate() {
        ZeroPointEnergyModuleBlockEntity p = partner();
        return p == null ? outRate : outRate + p.outRate;
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return net.minecraft.network.chat.Component.translatable("block.barelyfunctionalcontraptions.zero_point_energy_module");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory,
                                                                         net.minecraft.world.entity.player.Player player) {
        return new com.jax3.barelyfunctionalcontraptions.sheep.menu.ZeroPointModuleMenu(containerId, inventory, getBlockPos(), data);
    }

    // ------------------------------------------------------------------ persistence and sync

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input); // its module: its buffer
        linkDistance = Math.max(0, input.getIntOr("LinkDistance", 0));
        generating = Math.max(0, input.getIntOr("Generating", 0));
        dragons = Math.max(0, Math.min(1, input.getIntOr("Dragons", 0)));
        held = input.read("Held", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        travel = Math.max(0, Math.min(1, input.read("Travel", com.mojang.serialization.Codec.DOUBLE).orElse(0.0)));
        outward = input.getBooleanOr("Outward", true);
        beamSections = input.getIntArray("BeamSections").filter(a -> a.length % 2 == 0).orElse(new int[0]);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output); // its module
        output.putInt("LinkDistance", linkDistance);
        output.putInt("Generating", generating);
        output.putInt("Dragons", dragons);
        if (held != null) output.store("Held", net.minecraft.core.UUIDUtil.CODEC, held);
        output.store("Travel", com.mojang.serialization.Codec.DOUBLE, travel);
        output.putBoolean("Outward", outward);
        output.putIntArray("BeamSections", beamSections);
    }

    /** Clients get everything it saves (the beam's sections, its link...). */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    /** Output only, on every face: the pair's pooled buffers, not just this module's. */
    @Override
    public @org.jspecify.annotations.Nullable EnergyHandler energyFor(net.minecraft.core.@org.jspecify.annotations.Nullable Direction side) {
        return pairEnergy;
    }

    /** Output-only buffer: neighbours may pull up to {@code maxOutput} FE/t, nothing can be inserted from outside. */
    private final class Storage extends SimpleEnergyHandler {
        Storage() {
            // Only reached through PairEnergy, which applies the output limit; no limit of its own on taking energy.
            super(ModConfigs.getInt(ModConfigs.SERVER.zpeCapacity), 0, Integer.MAX_VALUE);
        }

        void refreshLimits() {
            this.capacity = ModConfigs.getInt(ModConfigs.SERVER.zpeCapacity);
            if (this.energy > this.capacity) set(this.capacity);
        }

        void generate(int amount) {
            set((int) Math.min(capacity, (long) energy + amount));
        }

        void drain(int amount) {
            set(Math.max(0, energy - amount));
        }

        @Override
        protected void onEnergyChanged(int previousAmount) {
            if (energy < previousAmount) outThisSecond += previousAmount - energy; // pushed or pulled, by either module
            setChanged();
        }
    }

    /**
     * Both buffers of a linked pair as one output-only handler, so the pair's full output can be taken from either
     * module. Takes from this module's buffer first, then the partner's, at most {@code maxOutput} FE per call.
     * Unlinked, it is just this module's buffer.
     */
    private final class PairEnergy implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            ZeroPointEnergyModuleBlockEntity p = partner();
            return energy.getAmountAsLong() + (p == null ? 0 : p.energy.getAmountAsLong());
        }

        @Override
        public long getCapacityAsLong() {
            ZeroPointEnergyModuleBlockEntity p = partner();
            return energy.getCapacityAsLong() + (p == null ? 0 : p.energy.getCapacityAsLong());
        }

        @Override
        public int insert(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
            return 0;
        }

        @Override
        public int extract(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
            int limit = Math.min(amount, getOutputLimit());
            if (limit <= 0) return 0;
            int taken = energy.extract(limit, transaction);
            ZeroPointEnergyModuleBlockEntity p = partner();
            if (taken < limit && p != null) taken += p.energy.extract(limit - taken, transaction);
            return taken;
        }
    }
}
