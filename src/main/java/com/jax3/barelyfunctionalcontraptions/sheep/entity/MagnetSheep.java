package com.jax3.barelyfunctionalcontraptions.sheep.entity;

import com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.machine.Quirks;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepAppearance.Feature;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * The Magnet sheep (any sheep whose resource has the {@link Feature#MAGNET magnet} feature), infused with a Lodestone Rod.
 *
 * <ul>
 *     <li><b>Pulls:</b> every {@link #INTERVAL} ticks a grown sheep with its fleece on draws the loose items within
 *     {@code radius} (4) blocks towards it, and takes the ones that reach it into its fleece, which holds
 *     {@code bagStacks} (9) stacks and puffs up as it fills. It leaves items that can't be picked up yet (just
 *     dropped or thrown) and, if {@code pullsPlayerDrops} is off, anything a player threw. It never takes items out of
 *     containers or pipes.</li>
 *     <li><b>Empties:</b> shearing it (by hand, a dispenser or Automatic Shears) gives everything in its fleece along
 *     with its wool ({@link InfusedWoolLootModifier}); dying drops it.</li>
 *     <li><b>Its quirk, the flip:</b> when the fleece is full, or now and then after pulling something in
 *     ({@code flipChance}), it flips: everything in it blows out in every direction, things right next to it are
 *     knocked back, and it pulls nothing for {@code restSeconds} (30).</li>
 * </ul>
 * At most {@link #MAX_PER_PULL} items are handled a pull, and nothing is looked for while it rests, so a pen of them
 * stays cheap.
 */
public final class MagnetSheep {
    private MagnetSheep() {}

    /** Ticks between its pulls. */
    public static final int INTERVAL = 10;
    /** Most loose items it deals with in one pull. */
    public static final int MAX_PER_PULL = 16;
    /** How close an item must come to be taken in: within this many blocks of the sheep's body. */
    public static final double TAKE_REACH = 0.9;
    /** Ticks an item it flips out can't be picked up (by anyone). */
    public static final int FLIP_PICKUP_DELAY = 40;

    /** Sheep whose poles flipped, and the game time they may pull again. Not saved: a reloaded sheep simply starts pulling. */
    private static final Map<Sheep, Long> RESTING = new WeakHashMap<>();
    /** Flip odds for one sheep alone (GameTests). */
    private static final Map<Sheep, Double> FLIP_OVERRIDE = new WeakHashMap<>();

    public static boolean isMagnetSheep(Entity entity) {
        return SheepFeatureEvents.has(entity, Feature.MAGNET);
    }

    /** What's in its fleece. */
    public static List<ItemStack> bag(Entity sheep) {
        return sheep.hasData(ModAttachments.SHEEP_BAG) ? sheep.getData(ModAttachments.SHEEP_BAG) : List.of();
    }

    private static void setBag(Entity sheep, List<ItemStack> bag) {
        if (bag.isEmpty()) {
            if (sheep.hasData(ModAttachments.SHEEP_BAG)) sheep.removeData(ModAttachments.SHEEP_BAG);
        } else {
            sheep.setData(ModAttachments.SHEEP_BAG, List.copyOf(bag));
        }
    }

    /** Items in its fleece. */
    public static int itemCount(Entity sheep) {
        int n = 0;
        for (ItemStack stack : bag(sheep)) n += stack.getCount();
        return n;
    }

    public static int bagStacks() {
        return ModConfigs.getInt(ModConfigs.SERVER.magnetSheepBagStacks);
    }

    /** How full its fleece is, 0 to 1, by stacks used (what makes it puff up). */
    public static float fullness(Entity sheep) {
        int stacks = bagStacks();
        return stacks <= 0 ? 0F : Math.min(1F, bag(sheep).size() / (float) stacks);
    }

    /** Takes everything out of its fleece (shearing, death): the items, which the caller drops or hands on. */
    public static List<ItemStack> empty(Entity sheep) {
        List<ItemStack> items = new ArrayList<>();
        for (ItemStack stack : bag(sheep)) if (!stack.isEmpty()) items.add(stack.copy());
        setBag(sheep, List.of());
        return items;
    }

    /** Sets one sheep's own flip odds (GameTests); a negative value goes back to the config. */
    public static void setFlipChanceOverride(Sheep sheep, double chance) {
        if (chance < 0) FLIP_OVERRIDE.remove(sheep);
        else FLIP_OVERRIDE.put(sheep, chance);
    }

    public static boolean isResting(Sheep sheep, long now) {
        Long until = RESTING.get(sheep);
        return until != null && now < until;
    }

    /** Whether it pulls this tick: a grown Magnet sheep with its fleece on, not resting from a flip. */
    private static boolean pulls(Sheep sheep, long now) {
        return !sheep.isBaby() && !sheep.isSheared() && sheep.isAlive() && isMagnetSheep(sheep) && !isResting(sheep, now);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Sheep sheep)) return;
        if (sheep.level().isClientSide()) {
            if (!sheep.isSheared() && !sheep.isBaby() && !sheep.isInvisible() && isMagnetSheep(sheep)) fieldLines(sheep);
            return;
        }
        if (!(sheep.level() instanceof ServerLevel level)) return;
        if ((sheep.tickCount + sheep.getId()) % INTERVAL != 0 || !pulls(sheep, level.getGameTime())) return;
        pull(level, sheep);
    }

    /** Its north pole's red, at its head end, and its south pole's blue, at its rump. */
    public static final int NORTH_RED = 0xE8302C;
    public static final int SOUTH_BLUE = 0x2E6BE6;
    /**
     * Its field lines, as (sideways bulge, height) in blocks: arcs from its head end over and round its body to its
     * rump. The first is always shown; the rest come in as its fleece fills, all of them when it is full.
     */
    private static final double[][] FIELD_LINES = {
            {0.0, 0.45}, {0.5, 0.25}, {-0.5, 0.25}, {0.0, 0.8}, {0.85, 0.1}, {-0.85, 0.1}, {0.35, 0.6}, {-0.35, 0.6},
    };

    /** Where its poles are: over its head end ({@code north}) or its rump, a little above the fleece's middle. */
    private static Vec3 pole(Sheep sheep, boolean north) {
        Vec3 forward = Vec3.directionFromRotation(0, sheep.yBodyRot);
        double along = (north ? 0.55 : -0.55) * sheep.getScale();
        return sheep.position().add(forward.x * along, sheep.getBbHeight() * 0.8, forward.z * along);
    }

    /**
     * Client: sparks running along its field lines from pole to pole (red leaving the north pole, blue reaching the south), a line more for each part of its
     * fleece that fills, every line lit when it is full.
     */
    private static void fieldLines(Sheep sheep) {
        if ((sheep.tickCount & 1) != 0) return;
        Vec3 north = pole(sheep, true), south = pole(sheep, false);
        Vec3 forward = Vec3.directionFromRotation(0, sheep.yBodyRot);
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        double size = sheep.getScale();
        int lines = 1 + Math.round(fullness(sheep) * (FIELD_LINES.length - 1));
        for (int i = 0; i < lines; i++) {
            // Each line carries a spark from north to south; the sparks are staggered so the lines don't pulse together.
            double t = ((sheep.tickCount + sheep.getId() * 7) * 0.045 + i * 0.37) % 1.0;
            double bulge = Math.sin(Math.PI * t);
            Vec3 at = north.lerp(south, t).add(side.scale(FIELD_LINES[i][0] * bulge * size)).add(0, FIELD_LINES[i][1] * bulge * size, 0);
            sheep.level().addParticle(new DustParticleOptions(t < 0.5 ? NORTH_RED : SOUTH_BLUE, 0.8F), at.x, at.y, at.z, 0, 0, 0);
        }
        // When it's full, its poles crackle.
        if (lines == FIELD_LINES.length && sheep.getRandom().nextInt(4) == 0) {
            Vec3 at = sheep.getRandom().nextBoolean() ? north : south;
            sheep.level().addParticle(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 0, 0.05, 0);
        }
    }

    /** One pull: draws loose items in, and takes those close enough into its fleece. */
    public static void pull(ServerLevel level, Sheep sheep) {
        int radius = ModConfigs.getInt(ModConfigs.SERVER.magnetSheepRadius);
        boolean playerDrops = ModConfigs.getBool(ModConfigs.SERVER.magnetSheepPullsPlayerDrops);
        AABB area = sheep.getBoundingBox().inflate(radius);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, area,
                e -> e.isAlive() && !e.hasPickUpDelay() && !e.getItem().isEmpty() && (playerDrops || !(e.getOwner() instanceof Player)));
        if (items.isEmpty()) return;
        Vec3 centre = sheep.position().add(0, sheep.getBbHeight() * 0.5, 0);
        items.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(centre)));
        boolean took = false;
        int handled = 0;
        AABB reach = sheep.getBoundingBox().inflate(TAKE_REACH);
        for (ItemEntity item : items) {
            if (handled++ >= MAX_PER_PULL) break;
            if (reach.intersects(item.getBoundingBox())) {
                ItemStack left = add(sheep, item.getItem());
                if (left.getCount() != item.getItem().getCount()) took = true;
                if (left.isEmpty()) item.discard();
                else {
                    item.setItem(left);
                    // It couldn't take it all: its fleece is full.
                    flip(level, sheep);
                    return;
                }
            } else {
                // A hop towards it each pull, harder from further off (ground friction eats most of it).
                Vec3 offset = centre.subtract(item.position());
                double distance = offset.length();
                Vec3 flat = new Vec3(offset.x, 0, offset.z).normalize().scale(Math.min(0.45, 0.15 + distance * 0.08));
                item.setDeltaMovement(flat.x, 0.18, flat.z);
                boolean nearNorth = item.distanceToSqr(pole(sheep, true)) < item.distanceToSqr(pole(sheep, false));
                level.sendParticles(new DustParticleOptions(nearNorth ? NORTH_RED : SOUTH_BLUE, 0.7F), item.getX(), item.getY() + 0.2, item.getZ(), 1, 0.05, 0.05, 0.05, 0);
            }
        }
        if (took) {
            level.playSound(null, sheep, SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 0.4F, 1.4F + sheep.getRandom().nextFloat() * 0.3F);
            if (bag(sheep).size() >= bagStacks() && isFull(sheep)) {
                flip(level, sheep);
                return;
            }
            double chance = Quirks.chance(ModConfigs.getDouble(ModConfigs.SERVER.magnetSheepFlipChance),
                    FLIP_OVERRIDE.getOrDefault(sheep, Quirks.NONE));
            if (chance > 0 && sheep.getRandom().nextDouble() < chance) flip(level, sheep);
        }
    }

    /** Whether every stack in its fleece is full and it holds as many stacks as it can. */
    private static boolean isFull(Sheep sheep) {
        List<ItemStack> bag = bag(sheep);
        if (bag.size() < bagStacks()) return false;
        for (ItemStack stack : bag) if (stack.getCount() < stack.getMaxStackSize()) return false;
        return true;
    }

    /** Puts {@code stack} into its fleece, topping up matching stacks then starting new ones; returns what didn't fit. */
    public static ItemStack add(Entity sheep, ItemStack stack) {
        List<ItemStack> bag = new ArrayList<>();
        for (ItemStack s : bag(sheep)) bag.add(s.copy());
        ItemStack left = stack.copy();
        for (ItemStack s : bag) {
            if (left.isEmpty()) break;
            if (ItemStack.isSameItemSameComponents(s, left) && s.getCount() < s.getMaxStackSize()) {
                int n = Math.min(left.getCount(), s.getMaxStackSize() - s.getCount());
                s.grow(n);
                left.shrink(n);
            }
        }
        while (!left.isEmpty() && bag.size() < bagStacks()) {
            int n = Math.min(left.getCount(), left.getMaxStackSize());
            bag.add(left.split(n));
        }
        setBag(sheep, bag);
        return left;
    }

    /**
     * Its quirk: its poles flip. What it held is repelled: everything in its fleece is thrown out in every direction (no
     * one can pick it up for a moment), things right next to it are knocked back, and it rests from pulling for
     * {@code restSeconds}.
     */
    public static void flip(ServerLevel level, Sheep sheep) {
        Vec3 from = sheep.position().add(0, sheep.getBbHeight() * 0.6, 0);
        for (ItemStack stack : empty(sheep)) {
            ItemEntity item = new ItemEntity(level, from.x, from.y, from.z, stack);
            double a = sheep.getRandom().nextDouble() * Math.PI * 2;
            item.setDeltaMovement(Math.cos(a) * 0.35, 0.3 + sheep.getRandom().nextDouble() * 0.2, Math.sin(a) * 0.35);
            item.setPickUpDelay(FLIP_PICKUP_DELAY);
            level.addFreshEntity(item);
        }
        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, sheep.getBoundingBox().inflate(1.5), e -> e != sheep && e.isAlive())) {
            Vec3 away = near.position().subtract(sheep.position()).multiply(1, 0, 1);
            Vec3 push = (away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize()).scale(0.5);
            near.push(push.x, 0.25, push.z);
        }
        level.playSound(null, sheep, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.NEUTRAL, 0.8F, 1.3F);
        level.sendParticles(new DustParticleOptions(NORTH_RED, 1.0F), from.x, from.y, from.z, 14, 0.5, 0.3, 0.5, 0);
        level.sendParticles(new DustParticleOptions(SOUTH_BLUE, 1.0F), from.x, from.y, from.z, 14, 0.5, 0.3, 0.5, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, from.x, from.y, from.z, 12, 0.4, 0.3, 0.4, 0.3);
        RESTING.put(sheep, level.getGameTime() + ModConfigs.getInt(ModConfigs.SERVER.magnetSheepRestSeconds) * 20L);
    }

    /** Dying drops what's in its fleece. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Sheep sheep) || !(sheep.level() instanceof ServerLevel level)) return;
        if (!sheep.hasData(ModAttachments.SHEEP_BAG)) return;
        for (ItemStack stack : empty(sheep)) {
            level.addFreshEntity(new ItemEntity(level, sheep.getX(), sheep.getY() + 0.5, sheep.getZ(), stack));
        }
    }
}
