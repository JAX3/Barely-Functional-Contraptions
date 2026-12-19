package com.jax3.barelyfunctionalcontraptions.entity;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModTags;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResource;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Replaces the wool from shearing loot tables with resource wool when the sheared entity is infused.
 *
 * <p>Vanilla sheep (and NeoForge's {@code IShearable}, which shears and dispensers both go through) generate their
 * drops from the {@code minecraft:shearing/sheep} loot table, so hooking the loot is the one place that covers hand
 * shears, dispensers and modded shearing tools alike. The infusion is consumed here, exactly once per loot roll,
 * which also prevents double drops.</p>
 *
 * <p>The JSON instance ({@code data/barelyfunctionalcontraptions/loot_modifiers/infused_wool.json}) restricts it to tables whose
 * path starts with {@code table_prefix} (default {@code shearing/}), so modded sheep that use their own shearing
 * tables also work once their entity type is added to {@code #barelyfunctionalcontraptions:infusable}.</p>
 */
public final class InfusedWoolLootModifier extends com.jax3.barelyfunctionalcontraptions.compat.CompatLootModifier {
    public static final MapCodec<InfusedWoolLootModifier> CODEC = RecordCodecBuilder.mapCodec(i -> baseFields(i).and(
            Codec.STRING.optionalFieldOf("table_prefix", "shearing/").forGetter(m -> m.tablePrefix)
    ).apply(i, InfusedWoolLootModifier::new));

    private final String tablePrefix;

    public InfusedWoolLootModifier(Base base, String tablePrefix) {
        super(base);
        this.tablePrefix = tablePrefix;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!context.getQueriedLootTableId().getPath().startsWith(tablePrefix)) return loot;
        Entity entity = com.jax3.barelyfunctionalcontraptions.compat.Mc.lootParam(context, LootContextParams.THIS_ENTITY);
        if (entity == null || !ModTags.isInfusable(entity)) return loot;

        SheepInfusion infusion = SheepInfusionEvents.getInfusion(entity);
        SheepStats stats = SheepInfusionEvents.getStats(entity);
        if (!infusion.isInfused()) return withYield(loot, stats, context);
        Optional<SheepResource> resource = SheepResourceRegistry.server().byId(infusion.resource().get());
        if (resource.isEmpty()) {
            // The wool type isn't loaded right now (its data pack was removed or disabled, or its mod is missing).
            // Keep the infusion untouched so the sheep is infused again as soon as the definition comes back;
            // until then it shears like a normal sheep. Feeding it a resource replaces the stale infusion.
            BarelyFunctionalContraptions.LOGGER.debug("Infusion {} on {} is not loaded; shearing normally and keeping it", infusion.resource().get(), entity);
            return withYield(loot, stats, context);
        }

        loot.removeIf(stack -> stack.is(ModTags.REPLACEABLE_WOOL));
        // A Quantum sheep's fleece is the wool it settled on when it last came back, at half the amount.
        SheepResource wool = resource.get();
        boolean quantum = wool.appearance().has(com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Feature.QUANTUM);
        if (quantum) wool = QuantumSheep.settled(entity).filter(QuantumSheep::canSettleOn).orElse(wool);
        int count = stats.woolCount(wool.effectiveWoolDropCount(), context.getRandom());
        if (context.getRandom().nextDouble() < Tuning.SHEEP_SHEARING_BONUS_CHANCE) {
            count += Tuning.SHEEP_SHEARING_BONUS_AMOUNT;
        }
        if (quantum && wool != resource.get()) count = Math.max(1, (int) Math.ceil(count * Tuning.QUANTUM_SHEEP_YIELD_FACTOR));
        while (count > 0) {
            int n = Math.min(count, 64);
            loot.add(ResourceWoolItem.create(wool.id(), n));
            count -= n;
        }

        // A Magnet sheep's fleece comes off with everything it pulled in.
        if (resource.get().appearance().has(com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Feature.MAGNET)) {
            loot.addAll(MagnetSheep.empty(entity));
        }

        SheepInfusionEvents.setInfusion(entity, infusion.afterShearing(context.getLevel().getGameTime(),
                Tuning.SHEEP_INFUSION_COOLDOWN_TICKS));
        return loot;
    }

    /** A sheep that isn't infused still gets its Yield: more of its plain wool. */
    private static ObjectArrayList<ItemStack> withYield(ObjectArrayList<ItemStack> loot, SheepStats stats, LootContext context) {
        if (stats.yield() <= 1) return loot;
        ObjectArrayList<ItemStack> out = new ObjectArrayList<>();
        for (ItemStack stack : loot) {
            if (!stack.is(ModTags.REPLACEABLE_WOOL)) {
                out.add(stack);
                continue;
            }
            int count = stats.woolCount(stack.getCount(), context.getRandom());
            while (count > 0) {
                int n = Math.min(count, stack.getMaxStackSize());
                out.add(stack.copyWithCount(n));
                count -= n;
            }
        }
        return out;
    }

    @Override
    public MapCodec<? extends LootModifier> codec() {
        return CODEC;
    }
}
