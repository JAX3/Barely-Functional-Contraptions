package com.jax3.barelyfunctionalcontraptions.compat.jade;

import com.jax3.barelyfunctionalcontraptions.util.Numbers;
import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.registry.ModTags;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResource;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Shows a sheep's infusion. Purely client-side: the infusion attachment is already synced to clients, so no extra
 * server request is needed.
 */
public enum SheepInfusionProvider implements IEntityComponentProvider {
    INSTANCE;

    public static final Identifier UID = BarelyFunctionalContraptions.id("sheep_infusion");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        Entity entity = accessor.getEntity();
        if (!ModTags.isInfusable(entity)) return;
        var stats = SheepInfusionEvents.getStats(entity);
        if (!stats.isWild()) tooltip.add(SheepInfusionEvents.statsLine(stats));
        SheepInfusion infusion = SheepInfusionEvents.getInfusion(entity);
        long now = accessor.getLevel().getGameTime();
        if (!infusion.isInfused()) {
            if (infusion.onCooldown(now)) {
                tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.cooldown", Numbers.secondsLeft(infusion.cooldownUntil() - now))
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }
        Optional<SheepResource> resource = SheepInfusionEvents.getInfusedResource(entity);
        Component name = resource.map(r -> (Component) r.name().copy().withColor(r.woolColor()))
                .orElse(Component.literal(infusion.resource().get().toString()));
        tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.infused", name));
        if (infusion.usesRemaining() < 0) {
            tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.permanent").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.uses_left", infusion.usesRemaining()).withStyle(ChatFormatting.GRAY));
        }
        // An Energy sheep: the charge in its fleece.
        if (resource.map(r -> r.appearance().has(com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Feature.CHARGED)).orElse(false)) {
            tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.sheep_charge",
                    String.format(java.util.Locale.ROOT, "%,d", com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.charge(entity)),
                    String.format(java.util.Locale.ROOT, "%,d", com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.capacity())).withColor(0xFFE14A));
            if (com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.isPaused(entity)) {
                tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.sheep_paused").withStyle(ChatFormatting.GRAY));
            }
        }
        // A Magnet sheep: what's in its fleece.
        if (resource.map(r -> r.appearance().has(com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Feature.MAGNET)).orElse(false)) {
            var bag = com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bag(entity);
            tooltip.add((bag.isEmpty() ? Component.translatable("jade.barelyfunctionalcontraptions.sheep_bag_empty")
                    : Component.translatable("jade.barelyfunctionalcontraptions.sheep_bag",
                    String.format(java.util.Locale.ROOT, "%,d", com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.itemCount(entity)),
                    bag.size(), com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bagStacks())).withColor(0xE8302C));
        }
        // A Quantum sheep: what its fleece settled on, what it could settle on next, and whether a counter holds it.
        if (resource.map(r -> r.appearance().has(com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Feature.QUANTUM)).orElse(false)
                && entity instanceof net.minecraft.world.entity.animal.sheep.Sheep sheep) {
            var settled = com.jax3.barelyfunctionalcontraptions.entity.QuantumSheep.settled(sheep);
            tooltip.add(settled.map(r -> Component.translatable("jade.barelyfunctionalcontraptions.quantum_settled",
                            r.name().copy().withColor(r.woolColor())))
                    .orElse(Component.translatable("jade.barelyfunctionalcontraptions.quantum_own")).withColor(0x7A4FE0));
            var shares = com.jax3.barelyfunctionalcontraptions.entity.QuantumSheep.shares(sheep);
            if (shares.isEmpty()) {
                tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.quantum_nothing").withStyle(ChatFormatting.GRAY));
            } else {
                int total = shares.values().stream().mapToInt(Integer::intValue).sum();
                net.minecraft.network.chat.MutableComponent line = Component.empty();
                int shown = 0;
                for (var e : shares.entrySet()) {
                    if (shown == 3) {
                        line.append(Component.translatable("jade.barelyfunctionalcontraptions.quantum_more", shares.size() - 3));
                        break;
                    }
                    if (shown > 0) line.append(", ");
                    var r = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.get(entity.level()).byId(e.getKey());
                    Component rName = r.map(x -> (Component) x.name().copy().withColor(x.woolColor())).orElse(Component.literal(e.getKey().getPath()));
                    line.append(Component.translatable("jade.barelyfunctionalcontraptions.quantum_share", rName, Math.round(100F * e.getValue() / total)));
                    shown++;
                }
                tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.quantum_could", line).withStyle(ChatFormatting.GRAY));
            }
            if (com.jax3.barelyfunctionalcontraptions.entity.QuantumSheep.inCounterArea(sheep)) {
                tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.quantum_observed").withColor(0x5EF2E0));
            }
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
