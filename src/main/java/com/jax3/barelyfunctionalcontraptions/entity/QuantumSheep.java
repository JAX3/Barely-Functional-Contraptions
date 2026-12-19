package com.jax3.barelyfunctionalcontraptions.entity;

import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Feature;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Quantum sheep (any sheep whose resource has the {@link Feature#QUANTUM quantum} feature), infused with an Ender
 * Pearl.
 *
 * <ul>
 *     <li><b>It blinks:</b> a grown one stays for {@link Tuning#QUANTUM_SHEEP_VISIBLE_MIN_SECONDS 30 to 90} seconds,
 *     then vanishes and is gone for {@link Tuning#QUANTUM_SHEEP_GONE_MIN_SECONDS 5 to 20}. While it's gone it can't be
 *     seen, sheared, hit, hurt or led; sparks gather where it will come back for its last second, and it comes back on
 *     safe ground up to {@code jumpRadius} (8) blocks away. Fences and walls don't stop it.</li>
 *     <li><b>Its fleece settles:</b> each time it comes back, its fleece settles on the wool of one of the plain resource
 *     sheep within {@link Tuning#QUANTUM_SHEEP_ENTANGLE_RADIUS 8} blocks (not themed or legendary sheep), chosen at
 *     random, one chance per sheep. Shearing it gives that wool, at {@link Tuning#QUANTUM_SHEEP_YIELD_FACTOR half} the
 *     amount ({@link InfusedWoolLootModifier}); with no such sheep near, it grows its own wool.</li>
 *     <li><b>Its quirk, being watched:</b> a Herd Counter counting it observes it ({@code countersObserve}): it doesn't
 *     blink, so it stays in its pen, but its fleece stays on what it last settled on. Left unwatched, it changes, and
 *     sooner or later it turns up outside its pen.</li>
 * </ul>
 * A sheep on a lead, riding or being ridden doesn't blink either. While it's gone it is the same entity, hidden: it is
 * made invisible, its AI is paused and it's marked sheared (so nothing can shear it), and all three are put back as
 * they were when it returns. That state is saved with it ({@link QuantumState}), so a sheep saved while gone loads gone
 * and comes back.
 */
public final class QuantumSheep {
    private QuantumSheep() {}

    /** Ticks between its checks. */
    public static final int INTERVAL = 5;
    /** Ticks before it comes back that sparks gather where it will. */
    public static final int GATHER_TICKS = 20;
    /** Its fleece's violet, and the cyan of its shimmer. */
    public static final int VIOLET = 0x7A4FE0, CYAN = 0x5EF2E0;
    /** Tries at finding a safe spot to come back to. */
    private static final int SPOT_TRIES = 24;

    /** Sheep a Herd Counter has just counted, and the game time it stops watching them. Not saved: counting goes on every second. */
    private static final Map<Sheep, Long> OBSERVED = new WeakHashMap<>();
    /** How far ahead the observed time sent to clients reaches, in ticks. */
    private static final int OBSERVED_SYNC_TICKS = 80;

    public static boolean isQuantumSheep(Entity entity) {
        return entity instanceof Sheep && entity.hasData(ModAttachments.SHEEP_INFUSION)
                && SheepInfusionEvents.getInfusedResource(entity).map(r -> r.appearance().has(Feature.QUANTUM)).orElse(false);
    }

    public static QuantumState state(Entity sheep) {
        return sheep.hasData(ModAttachments.QUANTUM_STATE) ? sheep.getData(ModAttachments.QUANTUM_STATE) : QuantumState.NONE;
    }

    private static void setState(Entity sheep, QuantumState state) {
        if (state.equals(QuantumState.NONE)) {
            if (sheep.hasData(ModAttachments.QUANTUM_STATE)) sheep.removeData(ModAttachments.QUANTUM_STATE);
        } else {
            sheep.setData(ModAttachments.QUANTUM_STATE, state);
        }
    }

    /** Whether it has blinked out. */
    public static boolean isGone(Entity sheep) {
        return sheep.hasData(ModAttachments.QUANTUM_STATE) && sheep.getData(ModAttachments.QUANTUM_STATE).isGone();
    }

    /** The resource its fleece settled on, if it's one that's loaded; empty for its own fleece. */
    public static Optional<SheepResource> settled(Entity sheep) {
        Optional<Identifier> id = state(sheep).settled();
        return id.isEmpty() ? Optional.empty()
                : com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.get(sheep.level()).byId(id.get());
    }

    /** A Herd Counter counts it: it doesn't blink for the next {@code ticks}. */
    public static void observe(Level level, Sheep sheep, int ticks) {
        if (!ModConfigs.getBool(ModConfigs.SERVER.quantumSheepCountersObserve) || !isQuantumSheep(sheep)) return;
        long now = level.getGameTime();
        OBSERVED.put(sheep, now + ticks);
        // Clients draw an observed one without its glitching: tell them, a few seconds at a time.
        QuantumState state = state(sheep);
        if (!state.isGone() && state.observedUntil() < now + OBSERVED_SYNC_TICKS / 2) setState(sheep, state.withObservedUntil(now + OBSERVED_SYNC_TICKS));
    }

    /** Whether clients should draw it as observed (no glitching). */
    public static boolean looksObserved(Entity sheep, long now) {
        return state(sheep).observedUntil() > now;
    }

    /**
     * Whether it stands in a Herd Counter's area (Jade, on the client, where the counting isn't known): the counters
     * within reach, each checked against its own area.
     */
    public static boolean inCounterArea(Sheep sheep) {
        if (!ModConfigs.getBool(ModConfigs.SERVER.quantumSheepCountersObserve)) return false;
        BlockPos at = sheep.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-8, -4, -8), at.offset(8, 1, 8))) {
            if (sheep.level().getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity counter
                    && counter.displayedArea().contains(sheep.position())) return true;
        }
        return false;
    }

    public static boolean isObserved(Sheep sheep, long now) {
        Long until = OBSERVED.get(sheep);
        return until != null && now < until;
    }

    /** Whether it may blink: a grown one, not on a lead, not riding or ridden. */
    private static boolean canBlink(Sheep sheep) {
        return sheep.isAlive() && !sheep.isBaby() && !sheep.isLeashed() && !sheep.isPassenger() && !sheep.isVehicle();
    }

    /**
     * Whether its fleece can settle on this resource: plain resource sheep only, not themed or legendary ones (they
     * do something, and it only copies wool), so never another Quantum sheep either.
     */
    public static boolean canSettleOn(SheepResource resource) {
        return resource.appearance().features().isEmpty() && resource.altar().tier() < 2;
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Sheep sheep)) return;
        if (sheep.level().isClientSide()) {
            if (!sheep.isInvisible() && !sheep.isBaby() && (sheep.tickCount & 3) == 0 && isQuantumSheep(sheep)) shimmer(sheep);
            return;
        }
        if (!(sheep.level() instanceof ServerLevel level) || (sheep.tickCount + sheep.getId()) % INTERVAL != 0) return;
        tick(level, sheep);
    }

    /** One check: blinks it out or brings it back when it's due. */
    public static void tick(ServerLevel level, Sheep sheep) {
        QuantumState state = state(sheep);
        if (!isQuantumSheep(sheep)) {
            // No longer a Quantum sheep (its infusion was taken away) while it was gone: it comes back where it is.
            if (state.isGone()) comeBack(level, sheep, false);
            if (!state(sheep).equals(QuantumState.NONE)) setState(sheep, QuantumState.NONE);
            return;
        }
        long now = level.getGameTime();
        if (state.isGone()) {
            if (now >= state.goneUntil()) {
                comeBack(level, sheep, true);
            } else {
                // Still hidden: keep it so (a command or another mod may have changed it), and gather sparks for its return.
                hide(sheep);
                if (state.goneUntil() - now <= GATHER_TICKS) {
                    Vec3 at = sheep.position().add(0, sheep.getBbHeight() * 0.5, 0);
                    level.sendParticles(ParticleTypes.PORTAL, at.x, at.y, at.z, 6, 0.4, 0.4, 0.4, 0.6);
                    level.sendParticles(new DustParticleOptions(VIOLET, 0.9F), at.x, at.y, at.z, 2, 0.35, 0.3, 0.35, 0);
                }
            }
            return;
        }
        if (!canBlink(sheep)) return;
        if (state.nextBlink() == 0 || isObserved(sheep, now) && now >= state.nextBlink()) {
            // Not scheduled yet, or watched when it was due: it stays a while longer.
            setState(sheep, state.withNextBlink(now + visibleTicks(sheep.getRandom())));
            return;
        }
        if (now >= state.nextBlink()) blinkOut(level, sheep);
    }

    private static int visibleTicks(RandomSource random) {
        return 20 * (Tuning.QUANTUM_SHEEP_VISIBLE_MIN_SECONDS
                + random.nextInt(Tuning.QUANTUM_SHEEP_VISIBLE_MAX_SECONDS - Tuning.QUANTUM_SHEEP_VISIBLE_MIN_SECONDS + 1));
    }

    private static int goneTicks(RandomSource random) {
        return 20 * (Tuning.QUANTUM_SHEEP_GONE_MIN_SECONDS
                + random.nextInt(Tuning.QUANTUM_SHEEP_GONE_MAX_SECONDS - Tuning.QUANTUM_SHEEP_GONE_MIN_SECONDS + 1));
    }

    /**
     * It vanishes: hidden where it is, then moved at once to where it will come back. With no safe spot in reach it
     * stays, and tries again a little later.
     */
    public static boolean blinkOut(ServerLevel level, Sheep sheep) {
        return blinkOut(level, sheep, ModConfigs.getInt(ModConfigs.SERVER.quantumSheepJumpRadius));
    }

    /** {@link #blinkOut(ServerLevel, Sheep)} with its own jump range (GameTests, in a small structure). */
    public static boolean blinkOut(ServerLevel level, Sheep sheep, int radius) {
        QuantumState state = state(sheep);
        Vec3 to = safeSpot(level, sheep, radius);
        if (to == null) {
            setState(sheep, state.withNextBlink(level.getGameTime() + 20L * Tuning.QUANTUM_SHEEP_GONE_MIN_SECONDS));
            return false;
        }
        Vec3 from = sheep.position().add(0, sheep.getBbHeight() * 0.5, 0);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, from.x, from.y, from.z, 30, 0.4, 0.5, 0.4, 0.05);
        level.sendParticles(new DustParticleOptions(VIOLET, 1.0F), from.x, from.y, from.z, 10, 0.4, 0.4, 0.4, 0);
        level.playSound(null, sheep.getX(), sheep.getY(), sheep.getZ(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.NEUTRAL, 0.7F, 1.4F);
        int flags = (sheep.isSheared() ? QuantumState.WAS_SHEARED : 0) | (sheep.isInvisible() ? QuantumState.WAS_INVISIBLE : 0)
                | (sheep.isNoAi() ? QuantumState.HAD_NO_AI : 0);
        setState(sheep, state.gone(level.getGameTime() + goneTicks(sheep.getRandom()), flags));
        hide(sheep);
        sheep.getNavigation().stop();
        sheep.setDeltaMovement(Vec3.ZERO);
        sheep.teleportTo(to.x, to.y, to.z);
        return true;
    }

    private static void hide(Sheep sheep) {
        if (!sheep.isInvisible()) sheep.setInvisible(true);
        if (!sheep.isNoAi()) sheep.setNoAi(true);
        if (!sheep.isSheared()) sheep.setSheared(true);
    }

    /**
     * It comes back where it is, as it was before it vanished; with {@code settle}, its fleece settles on one of the
     * infused sheep round it.
     */
    public static void comeBack(ServerLevel level, Sheep sheep, boolean settle) {
        QuantumState state = state(sheep);
        if (!state.isGone()) return;
        sheep.setSheared(state.had(QuantumState.WAS_SHEARED));
        // Invisibility isn't saved with an entity, so after a reload this puts back what it was before this session.
        sheep.setInvisible(state.had(QuantumState.WAS_INVISIBLE));
        sheep.setNoAi(state.had(QuantumState.HAD_NO_AI));
        Optional<Identifier> settled = settle ? pick(sheep, sheep.getRandom()) : state.settled();
        setState(sheep, state.back(settled, level.getGameTime() + visibleTicks(sheep.getRandom())));
        Vec3 at = sheep.position().add(0, sheep.getBbHeight() * 0.5, 0);
        level.sendParticles(ParticleTypes.PORTAL, at.x, at.y, at.z, 30, 0.4, 0.5, 0.4, 0.4);
        level.sendParticles(new DustParticleOptions(CYAN, 1.0F), at.x, at.y, at.z, 8, 0.4, 0.4, 0.4, 0);
        level.playSound(null, sheep.getX(), sheep.getY(), sheep.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.6F, 1.6F);
    }

    /** What its fleece could settle on here: each plain resource sheep within reach, one chance each. */
    public static List<Identifier> superposition(Sheep sheep) {
        List<Identifier> choices = new ArrayList<>();
        AABB reach = sheep.getBoundingBox().inflate(Tuning.QUANTUM_SHEEP_ENTANGLE_RADIUS);
        for (Sheep other : sheep.level().getEntitiesOfClass(Sheep.class, reach, s -> s != sheep && s.isAlive() && !isGone(s))) {
            if (!SheepInfusionEvents.getInfusion(other).isInfused()) continue;
            SheepInfusionEvents.getInfusedResource(other).filter(QuantumSheep::canSettleOn).ifPresent(r -> choices.add(r.id()));
        }
        return choices;
    }

    /** Its superposition as each resource's share, most first (Jade). */
    public static Map<Identifier, Integer> shares(Sheep sheep) {
        Map<Identifier, Integer> counts = new LinkedHashMap<>();
        for (Identifier id : superposition(sheep)) counts.merge(id, 1, Integer::sum);
        List<Map.Entry<Identifier, Integer>> sorted = new ArrayList<>(counts.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());
        Map<Identifier, Integer> out = new LinkedHashMap<>();
        for (var e : sorted) out.put(e.getKey(), e.getValue());
        return out;
    }

    private static Optional<Identifier> pick(Sheep sheep, RandomSource random) {
        List<Identifier> choices = superposition(sheep);
        return choices.isEmpty() ? Optional.empty() : Optional.of(choices.get(random.nextInt(choices.size())));
    }

    /**
     * A random spot within {@code radius} blocks, at least 2 away, it can stand in: a full top face to stand on (not
     * magma or a campfire), no fluid, fire or block in the way, in a loaded chunk. Fences don't count: it can't stand on
     * one, but it can come back on the other side of it. Null if none turns up.
     */
    public static @Nullable Vec3 safeSpot(ServerLevel level, Sheep sheep, int radius) {
        RandomSource random = sheep.getRandom();
        BlockPos from = sheep.blockPosition();
        for (int attempt = 0; attempt < SPOT_TRIES; attempt++) {
            int dx = random.nextInt(radius * 2 + 1) - radius, dz = random.nextInt(radius * 2 + 1) - radius;
            if (dx * dx + dz * dz < 4 || dx * dx + dz * dz > radius * radius) continue;
            for (int dy = 3; dy >= -3; dy--) {
                BlockPos feet = from.offset(dx, dy, dz);
                if (!level.hasChunkAt(feet)) break;
                if (standsAt(level, sheep, feet)) return Vec3.atBottomCenterOf(feet);
            }
        }
        return null;
    }

    /** Whether it can come back with its feet in {@code feet}. */
    public static boolean standsAt(ServerLevel level, Sheep sheep, BlockPos feet) {
        BlockPos below = feet.below();
        BlockState floor = level.getBlockState(below);
        if (!floor.isFaceSturdy(level, below, Direction.UP) || floor.is(Blocks.MAGMA_BLOCK) || floor.is(BlockTags.CAMPFIRES)) return false;
        Vec3 at = Vec3.atBottomCenterOf(feet);
        AABB box = sheep.getBoundingBox().move(at.subtract(sheep.position()));
        if (!level.noCollision(sheep, box) || level.containsAnyLiquid(box)) return false;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            BlockState state = level.getBlockState(p);
            if (state.is(BlockTags.FIRE) || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.CACTUS)) return false;
        }
        return true;
    }

    /** Client: a faint shimmer round it, violet and cyan, with now and then a wisp of portal. */
    private static void shimmer(Sheep sheep) {
        RandomSource random = sheep.getRandom();
        double x = sheep.getX() + (random.nextDouble() - 0.5) * sheep.getBbWidth() * 1.4;
        double y = sheep.getY() + random.nextDouble() * sheep.getBbHeight();
        double z = sheep.getZ() + (random.nextDouble() - 0.5) * sheep.getBbWidth() * 1.4;
        sheep.level().addParticle(new DustParticleOptions(random.nextBoolean() ? VIOLET : CYAN, 0.6F), x, y, z, 0, 0, 0);
        if (random.nextInt(6) == 0) sheep.level().addParticle(ParticleTypes.PORTAL, x, y, z, 0, 0.1, 0);
    }

    // ------------------------------------------------------------------ gone: out of reach

    /** A sheep loaded while gone is hidden again as it joins the world (the game doesn't save invisibility). */
    @SubscribeEvent
    public static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Sheep sheep && isGone(sheep)) hide(sheep);
    }

    /** Nothing hurts it while it's gone (except {@code /kill} and the like). */
    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (isGone(event.getEntity()) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setCanceled(true);
    }

    /** Nor can a player hit it... */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (isGone(event.getTarget())) event.setCanceled(true);
    }

    /** ...or use anything on it (shears, a lead, dye, a name tag). */
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!isGone(event.getTarget())) return;
        event.setCancellationResult(InteractionResult.FAIL);
        event.setCanceled(true);
    }

}
