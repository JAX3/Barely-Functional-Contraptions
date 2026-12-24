package com.jax3.barelyfunctionalcontraptions.item;

import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import com.jax3.barelyfunctionalcontraptions.registry.ModTags;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Carries one sheep. Used on a sheep, it takes it in whole, with everything the sheep saves; used on a block, it lets
 * it out there. Its quirk: the sheep's wool keeps growing while a player carries the sack, and after
 * {@code splitMinutes} it splits the sack, dropping the sheep and some loose wool wherever the player is. Time in a
 * chest or crate doesn't count.
 */
public class WoolSackItem extends Item {
    /** How often the time carried is counted, in ticks (and so how often the stack changes). */
    static final int COUNT_EVERY = 100;
    /** Past this share of the split time, the sack looks strained. */
    static final double TIGHT = 0.55;
    /** Past this share, the tooltip says it's about to split. */
    static final double ABOUT_TO_SPLIT = 0.85;

    public WoolSackItem(Properties properties) {
        super(properties);
    }

    // ------------------------------------------------------------------ taking a sheep in

    /** Whether a Wool Sack takes {@code entity}: a sheep (or anything infusable), alive, riding nothing and carrying nothing. */
    public static boolean takes(Entity entity) {
        return entity instanceof Mob mob && (mob instanceof Sheep || ModTags.isInfusable(mob)) && mob.isAlive()
                && !mob.isPassenger() && !mob.isVehicle();
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (stack.has(ModDataComponents.SACKED_SHEEP.get()) || !takes(target)) return InteractionResult.PASS;
        if (!(player.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        bag(stack, (Mob) target, level);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Puts {@code sheep} into the empty sack {@code stack} and takes it out of the world. */
    public static void bag(ItemStack stack, Mob sheep, ServerLevel level) {
        if (sheep.isLeashed()) sheep.dropLeash();
        var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        sheep.saveWithoutId(out);
        Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(sheep.getType());
        stack.set(ModDataComponents.SACKED_SHEEP.get(), new SackedSheep(type, out.buildResult(),
                SheepInfusionEvents.getInfusion(sheep).resource(), SheepInfusionEvents.getStats(sheep), 0));
        stack.remove(ModDataComponents.SACK_TIGHT.get());
        level.sendParticles(ParticleTypes.POOF, sheep.getX(), sheep.getY() + 0.6, sheep.getZ(), 12, 0.35, 0.3, 0.35, 0.02);
        level.playSound(null, sheep.getX(), sheep.getY(), sheep.getZ(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
        sheep.discard();
    }

    // ------------------------------------------------------------------ letting it out

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        SackedSheep sacked = stack.get(ModDataComponents.SACKED_SHEEP.get());
        if (sacked == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        BlockPos at = level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.relative(context.getClickedFace());
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();
        float yaw = player != null ? Mth.wrapDegrees(player.getYRot() + 180) : 0;
        if (release(server, sacked, Vec3.atBottomCenterOf(at), yaw) == null) {
            if (player != null) player.sendOverlayMessage(Component.translatable("item.barelyfunctionalcontraptions.wool_sack.no_room"));
            return InteractionResult.FAIL;
        }
        empty(stack);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Takes the sheep out of {@code stack}, leaving an empty sack. */
    static void empty(ItemStack stack) {
        stack.remove(ModDataComponents.SACKED_SHEEP.get());
        stack.remove(ModDataComponents.SACK_TIGHT.get());
    }

    /**
     * Puts the sacked sheep back in the world, standing at {@code pos}, as it was when it went in (with a new UUID, so
     * a copied sack can't clash with the original). Null, and nothing changes, if there's no room for it there.
     */
    public static @Nullable Entity release(ServerLevel level, SackedSheep sacked, Vec3 pos, float yaw) {
        Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(sacked.type());
        if (type.isEmpty() || !level.noCollision(type.get().getSpawnAABB(pos.x, pos.y, pos.z))) return null;
        Entity entity = type.get().create(level, EntitySpawnReason.LOAD);
        if (entity == null) return null;
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), sacked.data()));
        entity.setUUID(UUID.randomUUID());
        entity.snapTo(pos.x, pos.y, pos.z, yaw, 0);
        entity.setYHeadRot(yaw);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.resetFallDistance();
        if (!level.addFreshEntity(entity)) return null;
        level.sendParticles(ParticleTypes.POOF, pos.x, pos.y + 0.6, pos.z, 12, 0.35, 0.3, 0.35, 0.02);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1.0F, 1.1F);
        return entity;
    }

    // ------------------------------------------------------------------ the quirk: it fills up and splits

    /** Ticks a sheep can be carried before it splits the sack; 0 = never. */
    static int splitTicks() {
        return ModConfigs.get(ModConfigs.SERVER.woolSackSplitMinutes) * 60 * 20;
    }

    /** How full the sack is, 0 to 1 (0 for an empty sack, or when sacks never split). */
    public static double fill(ItemStack stack) {
        SackedSheep sacked = stack.get(ModDataComponents.SACKED_SHEEP.get());
        int limit = splitTicks();
        if (sacked == null || limit <= 0) return 0;
        return Math.min(1, sacked.carried() / (double) limit);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot slot) {
        if (!(holder instanceof Player player) || level.getGameTime() % COUNT_EVERY != 0) return;
        carry(stack, level, player, COUNT_EVERY);
    }

    /** Counts {@code ticks} more of {@code player} carrying {@code stack}, and splits it once it's full. */
    public static void carry(ItemStack stack, ServerLevel level, Player player, int ticks) {
        SackedSheep sacked = stack.get(ModDataComponents.SACKED_SHEEP.get());
        int limit = splitTicks();
        if (sacked == null || limit <= 0) return;
        sacked = sacked.withCarried(sacked.carried() + ticks);
        stack.set(ModDataComponents.SACKED_SHEEP.get(), sacked);
        if (sacked.carried() >= limit * TIGHT) stack.set(ModDataComponents.SACK_TIGHT.get(), Unit.INSTANCE);
        if (sacked.carried() >= limit) split(stack, level, player, sacked);
    }

    /**
     * The sack bursts: the sheep tumbles out next to {@code player} (or on top of them, if there's no room beside),
     * with 2 to 4 wool of its colour, and the sack is gone.
     */
    static void split(ItemStack stack, ServerLevel level, Player player, SackedSheep sacked) {
        Entity sheep = null;
        Vec3 here = player.position();
        for (Direction side : new Direction[] {player.getDirection(), Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP}) {
            sheep = release(level, sacked, Vec3.atBottomCenterOf(player.blockPosition().relative(side)), player.getYRot());
            if (sheep != null) break;
        }
        if (sheep == null) sheep = releaseAnyway(level, sacked, here);
        net.minecraft.world.item.DyeColor colour = sheep instanceof Sheep s ? s.getColor() : net.minecraft.world.item.DyeColor.WHITE;
        int wool = 2 + level.getRandom().nextInt(3);
        ItemEntity drop = new ItemEntity(level, here.x, here.y + 0.5, here.z, new ItemStack(Vanilla.wool(colour), wool));
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        level.sendParticles(ParticleTypes.CLOUD, here.x, here.y + 1, here.z, 20, 0.4, 0.4, 0.4, 0.05);
        level.playSound(null, here.x, here.y, here.z, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1.2F, 0.6F);
        level.playSound(null, here.x, here.y, here.z, SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 1.0F, 0.9F);
        player.sendOverlayMessage(Component.translatable("item.barelyfunctionalcontraptions.wool_sack.split").withStyle(ChatFormatting.GOLD));
        stack.shrink(1);
    }

    /** Lets the sheep out at {@code pos} even if something's in the way, so a split never loses it. */
    private static @Nullable Entity releaseAnyway(ServerLevel level, SackedSheep sacked, Vec3 pos) {
        Entity entity = BuiltInRegistries.ENTITY_TYPE.getOptional(sacked.type()).map(t -> (Entity) t.create(level, EntitySpawnReason.LOAD)).orElse(null);
        if (entity == null) return null;
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), sacked.data()));
        entity.setUUID(UUID.randomUUID());
        entity.snapTo(pos.x, pos.y, pos.z, 0, 0);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.resetFallDistance();
        level.addFreshEntity(entity);
        return entity;
    }

    // ------------------------------------------------------------------ appearance

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(ModDataComponents.SACKED_SHEEP.get()) && splitTicks() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13 * (float) fill(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb((float) (1 - fill(stack)) / 3F, 1F, 1F);
    }

    /** Counting the time carried changes the stack; that shouldn't bob the item in the player's hand. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem())
                || oldStack.has(ModDataComponents.SACKED_SHEEP.get()) != newStack.has(ModDataComponents.SACKED_SHEEP.get());
    }

    @Override
    @SuppressWarnings("deprecation") // the TooltipDisplay overload is the current (deprecated-for-components) item hook
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        SackedSheep sacked = stack.get(ModDataComponents.SACKED_SHEEP.get());
        if (sacked == null) {
            tooltip.accept(Component.translatable("item.barelyfunctionalcontraptions.wool_sack.desc").withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable("item.barelyfunctionalcontraptions.wool_sack.flavor").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
            return;
        }
        Component what = BuiltInRegistries.ENTITY_TYPE.getOptional(sacked.type()).map(EntityType::getDescription)
                .orElse(Component.literal(sacked.type().toString()));
        tooltip.accept(Component.translatable("item.barelyfunctionalcontraptions.wool_sack.holding", what).withStyle(ChatFormatting.GRAY));
        sacked.resource().ifPresent(id -> {
            Component name = SheepResourceRegistry.client().byId(id).map(r -> (Component) r.name().copy().withColor(r.woolColor()))
                    .orElse(Component.literal(id.toString()));
            tooltip.accept(Component.translatable("jade.barelyfunctionalcontraptions.infused", name));
        });
        if (!sacked.stats().isWild()) tooltip.accept(SheepInfusionEvents.statsLine(sacked.stats()));
        if (splitTicks() > 0) {
            double fill = fill(stack);
            int bars = (int) Math.round(fill * 10);
            String state = fill >= ABOUT_TO_SPLIT ? "about_to_split" : fill >= TIGHT ? "tight" : "snug";
            ChatFormatting colour = fill >= ABOUT_TO_SPLIT ? ChatFormatting.RED : fill >= TIGHT ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
            tooltip.accept(Component.translatable("item.barelyfunctionalcontraptions.wool_sack.fleece", "▮".repeat(bars) + "▯".repeat(10 - bars),
                    Component.translatable("item.barelyfunctionalcontraptions.wool_sack." + state)).withStyle(colour));
        }
        tooltip.accept(Component.translatable("item.barelyfunctionalcontraptions.wool_sack.release").withStyle(ChatFormatting.DARK_GRAY));
    }
}
