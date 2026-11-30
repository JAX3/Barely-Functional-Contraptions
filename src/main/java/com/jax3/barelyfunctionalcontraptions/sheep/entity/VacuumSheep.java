package com.jax3.barelyfunctionalcontraptions.sheep.entity;

import com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.machine.Quirks;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepAppearance.Feature;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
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
 * The Vacuum sheep (any sheep whose resource has the {@link Feature#VACUUM vacuum} feature), infused with a Breeze Rod.
 *
 * <ul>
 *     <li><b>Pulls:</b> every {@link #INTERVAL} ticks a grown sheep with its fleece on draws the loose items within
 *     {@code radius} (4) blocks towards it, and takes the ones that reach it into its fleece, which holds
 *     {@code bagStacks} (9) stacks and puffs up as it fills. It leaves items that can't be picked up yet (just
 *     dropped or thrown) and, if {@code pullsPlayerDrops} is off, anything a player threw. It never takes items out of
 *     containers or pipes.</li>
 *     <li><b>Empties:</b> shearing it (by hand, a dispenser or Automatic Shears) gives everything in its fleece along
 *     with its wool ({@link InfusedWoolLootModifier}); dying drops it.</li>
 *     <li><b>Its quirk, the sneeze:</b> when the fleece is full, or now and then after pulling something in
 *     ({@code sneezeChance}), it sneezes: everything in it blows out in every direction, things right next to it are
 *     knocked back, and it pulls nothing for {@code restSeconds} (30).</li>
 * </ul>
 * At most {@link #MAX_PER_PULL} items are handled a pull, and nothing is looked for while it rests, so a pen of them
 * stays cheap.
 */
public final class VacuumSheep {
    private VacuumSheep() {}

    /** Ticks between its pulls. */
    public static final int INTERVAL = 10;
    /** Most loose items it deals with in one pull. */
    public static final int MAX_PER_PULL = 16;
    /** How close an item must come to be taken in: within this many blocks of the sheep's body. */
    public static final double TAKE_REACH = 0.9;
    /** Ticks an item it sneezes out can't be picked up (by anyone). */
    public static final int SNEEZE_PICKUP_DELAY = 40;

    /** Sneezing sheep, and the game time they may pull again. Not saved: a reloaded sheep simply starts pulling. */
    private static final Map<Sheep, Long> RESTING = new WeakHashMap<>();
    /** Sneeze odds for one sheep alone (GameTests). */
    private static final Map<Sheep, Double> SNEEZE_OVERRIDE = new WeakHashMap<>();

    public static boolean isVacuumSheep(Entity entity) {
        return SheepFeatureEvents.has(entity, Feature.VACUUM);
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
        return ModConfigs.getInt(ModConfigs.SERVER.vacuumSheepBagStacks);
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

    /** Sets one sheep's own sneeze odds (GameTests); a negative value goes back to the config. */
    public static void setSneezeChanceOverride(Sheep sheep, double chance) {
        if (chance < 0) SNEEZE_OVERRIDE.remove(sheep);
        else SNEEZE_OVERRIDE.put(sheep, chance);
    }

    public static boolean isResting(Sheep sheep, long now) {
        Long until = RESTING.get(sheep);
        return until != null && now < until;
    }

    /** Whether it pulls this tick: a grown Vacuum sheep with its fleece on, not resting from a sneeze. */
    private static boolean pulls(Sheep sheep, long now) {
        return !sheep.isBaby() && !sheep.isSheared() && sheep.isAlive() && isVacuumSheep(sheep) && !isResting(sheep, now);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Sheep sheep)) return;
        if (sheep.level().isClientSide()) {
            // A soft swirl drawn in towards its snout while it's working.
            if (!sheep.isSheared() && !sheep.isBaby() && sheep.getRandom().nextInt(6) == 0 && isVacuumSheep(sheep)) {
                Vec3 mouth = mouth(sheep);
                double a = sheep.getRandom().nextDouble() * Math.PI * 2, r = 1.0 + sheep.getRandom().nextDouble();
                double x = mouth.x + Math.cos(a) * r, z = mouth.z + Math.sin(a) * r, y = mouth.y + sheep.getRandom().nextDouble() * 0.6 - 0.3;
                sheep.level().addParticle(ParticleTypes.WHITE_SMOKE, x, y, z, (mouth.x - x) * 0.1, (mouth.y - y) * 0.1, (mouth.z - z) * 0.1);
            }
            return;
        }
        if (!(sheep.level() instanceof ServerLevel level)) return;
        if ((sheep.tickCount + sheep.getId()) % INTERVAL != 0 || !pulls(sheep, level.getGameTime())) return;
        pull(level, sheep);
    }

    /** Where its snout is, roughly: in front of its head. */
    private static Vec3 mouth(Sheep sheep) {
        Vec3 look = Vec3.directionFromRotation(0, sheep.getYHeadRot());
        return sheep.position().add(look.x * 0.75, sheep.getBbHeight() * 0.75, look.z * 0.75);
    }

    /** One pull: draws loose items in, and takes those close enough into its fleece. */
    public static void pull(ServerLevel level, Sheep sheep) {
        int radius = ModConfigs.getInt(ModConfigs.SERVER.vacuumSheepRadius);
        boolean playerDrops = ModConfigs.getBool(ModConfigs.SERVER.vacuumSheepPullsPlayerDrops);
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
                    sneeze(level, sheep);
                    return;
                }
            } else {
                // A hop towards it each pull, harder from further off (ground friction eats most of it).
                Vec3 offset = centre.subtract(item.position());
                double distance = offset.length();
                Vec3 flat = new Vec3(offset.x, 0, offset.z).normalize().scale(Math.min(0.45, 0.15 + distance * 0.08));
                item.setDeltaMovement(flat.x, 0.18, flat.z);
            }
        }
        if (took) {
            level.playSound(null, sheep, SoundEvents.BREEZE_INHALE, SoundSource.NEUTRAL, 0.35F, 1.5F + sheep.getRandom().nextFloat() * 0.3F);
            if (bag(sheep).size() >= bagStacks() && isFull(sheep)) {
                sneeze(level, sheep);
                return;
            }
            double chance = Quirks.chance(ModConfigs.getDouble(ModConfigs.SERVER.vacuumSheepSneezeChance),
                    SNEEZE_OVERRIDE.getOrDefault(sheep, Quirks.NONE));
            if (chance > 0 && sheep.getRandom().nextDouble() < chance) sneeze(level, sheep);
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
     * Its quirk: it sneezes. Everything in its fleece blows out in every direction (no one can pick it up for a moment),
     * things right next to it are knocked back, and it rests from pulling for {@code restSeconds}.
     */
    public static void sneeze(ServerLevel level, Sheep sheep) {
        Vec3 from = sheep.position().add(0, sheep.getBbHeight() * 0.6, 0);
        for (ItemStack stack : empty(sheep)) {
            ItemEntity item = new ItemEntity(level, from.x, from.y, from.z, stack);
            double a = sheep.getRandom().nextDouble() * Math.PI * 2;
            item.setDeltaMovement(Math.cos(a) * 0.35, 0.3 + sheep.getRandom().nextDouble() * 0.2, Math.sin(a) * 0.35);
            item.setPickUpDelay(SNEEZE_PICKUP_DELAY);
            level.addFreshEntity(item);
        }
        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, sheep.getBoundingBox().inflate(1.5), e -> e != sheep && e.isAlive())) {
            Vec3 away = near.position().subtract(sheep.position()).multiply(1, 0, 1);
            Vec3 push = (away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize()).scale(0.5);
            near.push(push.x, 0.25, push.z);
        }
        level.playSound(null, sheep, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.NEUTRAL, 0.8F, 1.3F);
        level.sendParticles(ParticleTypes.GUST, from.x, from.y, from.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.CLOUD, from.x, from.y, from.z, 16, 0.4, 0.3, 0.4, 0.08);
        RESTING.put(sheep, level.getGameTime() + ModConfigs.getInt(ModConfigs.SERVER.vacuumSheepRestSeconds) * 20L);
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
