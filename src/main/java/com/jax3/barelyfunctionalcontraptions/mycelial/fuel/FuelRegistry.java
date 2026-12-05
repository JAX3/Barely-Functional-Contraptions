package com.jax3.barelyfunctionalcontraptions.mycelial.fuel;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Resolves the configured fuel entries, then the {@link MycelialFuelDataMap mycelial_fuel data map}, into item lookups. The single source of truth for both the
 * generator's gameplay logic and the JEI display. Rebuilt lazily whenever the config or tags change.
 */
public final class FuelRegistry {
    private static volatile Snapshot snapshot;

    private FuelRegistry() {
    }

    /** Drops the cached resolution; the next lookup re-reads the config and tags. */
    public static void invalidate() {
        snapshot = null;
    }

    /** The definition for an item stack, or {@code null} if it is not a fuel. */
    @Nullable
    public static FuelDefinition get(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem) {
            return woolFuel(stack);
        }
        Snapshot s = snapshot();
        FuelDefinition exact = s.exact.get(stack.getItem());
        if (exact != null) {
            return exact;
        }
        for (Map.Entry<TagKey<Item>, FuelDefinition> entry : s.tags) {
            if (stack.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        // Not in the config: the barelyfunctionalcontraptions:mycelial_fuel data map (data packs, KubeJS...).
        return s.dataMap.get(stack.getItem());
    }

    /**
     * Resource wool burns if what the Mechanical Separator makes of it is itself a fuel (Mushroom Wool: mushrooms): as
     * that fuel, for as long as the items one wool separates into, on average (2-4: three times as long). It skips the
     * separator, so it's worth burning the wool rather than separating it first.
     */
    @Nullable
    public static FuelDefinition woolFuel(ItemStack stack) {
        var id = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.getResourceId(stack);
        var resource = com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry.server().byId(id)
                .or(() -> com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry.client().byId(id));
        if (resource.isEmpty()) {
            return null;
        }
        var separation = resource.get().separation();
        ItemStack output = separation.primary().create();
        if (output.isEmpty() || output.getItem() instanceof com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem) {
            return null;
        }
        FuelDefinition base = get(output);
        if (base == null) {
            return null;
        }
        var range = separation.primaryRange();
        double perWool = (range.min() + range.max()) / 2.0;
        int ticks = (int) Math.min(Integer.MAX_VALUE, Math.round(base.burnTicks() * perWool));
        return new FuelDefinition(base.id(), base.tag(), ticks, base.energyMultiplier(), base.waterMultiplier(),
                base.myceliumBonus(), base.scalingBonus());
    }

    /** Every loaded resource's wool that burns (see {@link #woolFuel}), with how it burns: for the JEI fuel pages. */
    public static List<Map.Entry<ItemStack, FuelDefinition>> woolFuels(boolean clientSide) {
        List<Map.Entry<ItemStack, FuelDefinition>> result = new ArrayList<>();
        for (var resource : com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry.get(clientSide).all()) {
            ItemStack wool = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(resource.id(), 1);
            FuelDefinition definition = woolFuel(wool);
            if (definition != null) {
                result.add(Map.entry(wool, definition));
            }
        }
        return result;
    }

    public static boolean isFuel(ItemStack stack) {
        return get(stack) != null;
    }

    /** All valid definitions in config order. */
    public static List<FuelDefinition> definitions() {
        return snapshot().definitions;
    }

    /**
     * The items matched by a definition. Item entries that are shadowed by an earlier exact entry are
     * excluded so every item appears under exactly the definition the generator would use.
     */
    public static List<ItemStack> itemsFor(FuelDefinition definition) {
        List<ItemStack> result = new ArrayList<>();
        for (Item item : candidateItems(definition)) {
            if (item == Items.AIR) {
                continue;
            }
            ItemStack stack = new ItemStack(item);
            if (definition.equals(get(stack))) {
                result.add(stack);
            }
        }
        return result;
    }

    /** Re-resolves an item by registry id, for restoring saved fuel state. */
    public static Optional<FuelDefinition> byItemId(String id) {
        Identifier rl = Identifier.tryParse(id);
        if (rl == null) {
            return Optional.empty();
        }
        return BuiltInRegistries.ITEM.getOptional(rl).map(item -> get(new ItemStack(item)));
    }

    private static Set<Item> candidateItems(FuelDefinition definition) {
        Set<Item> items = new LinkedHashSet<>();
        Identifier rl = Identifier.tryParse(definition.id());
        if (rl == null) {
            return items;
        }
        if (definition.tag()) {
            TagKey<Item> key = TagKey.create(Registries.ITEM, rl);
            BuiltInRegistries.ITEM.get(key).ifPresent(set -> {
                for (Holder<Item> holder : set) {
                    items.add(holder.value());
                }
            });
        } else {
            BuiltInRegistries.ITEM.getOptional(rl).ifPresent(items::add);
        }
        return items;
    }

    private static Snapshot snapshot() {
        Snapshot s = snapshot;
        if (s == null) {
            s = build();
            snapshot = s;
        }
        return s;
    }

    private static Snapshot build() {
        List<? extends String> entries = ModConfigs.get(ModConfigs.SERVER.mycelialFuels);
        Map<Item, FuelDefinition> exact = new IdentityHashMap<>();
        List<Map.Entry<TagKey<Item>, FuelDefinition>> tags = new ArrayList<>();
        List<FuelDefinition> definitions = new ArrayList<>();
        for (String entry : entries) {
            FuelDefinition def;
            try {
                def = FuelEntryParser.parseOrThrow(entry);
            } catch (IllegalArgumentException e) {
                BarelyFunctionalContraptions.LOGGER.warn("Ignoring invalid mushroom fuel entry: {}", e.getMessage());
                continue;
            }
            Identifier rl = Identifier.tryParse(def.id());
            if (rl == null) {
                continue;
            }
            if (def.tag()) {
                tags.add(Map.entry(TagKey.create(Registries.ITEM, rl), def));
                definitions.add(def);
            } else {
                Optional<Item> item = BuiltInRegistries.ITEM.getOptional(rl);
                if (item.isEmpty() || item.get() == Items.AIR) {
                    BarelyFunctionalContraptions.LOGGER.warn("Ignoring mushroom fuel entry for unknown item '{}'", def.id());
                    continue;
                }
                if (exact.putIfAbsent(item.get(), def) != null) {
                    BarelyFunctionalContraptions.LOGGER.warn("Duplicate mushroom fuel entry for '{}'; the first entry is used", def.id());
                    continue;
                }
                definitions.add(def);
            }
        }
        // Data map fuels, after the config's: one definition per item, skipped where the config already has the item.
        Map<Item, FuelDefinition> dataMap = new IdentityHashMap<>();
        BuiltInRegistries.ITEM.getDataMap(MycelialFuelDataMap.TYPE).forEach((key, fuel) -> {
            Item item = BuiltInRegistries.ITEM.getValue(key);
            if (item == Items.AIR || exact.containsKey(item)) return;
            ItemStack stack = new ItemStack(item);
            for (Map.Entry<TagKey<Item>, FuelDefinition> tag : tags) {
                if (stack.is(tag.getKey())) return;
            }
            FuelDefinition def = fuel.toDefinition(key.identifier().toString());
            dataMap.put(item, def);
            definitions.add(def);
        });
        return new Snapshot(exact, Collections.unmodifiableList(tags), Collections.unmodifiableList(definitions), dataMap);
    }

    private record Snapshot(Map<Item, FuelDefinition> exact,
                            List<Map.Entry<TagKey<Item>, FuelDefinition>> tags,
                            List<FuelDefinition> definitions,
                            Map<Item, FuelDefinition> dataMap) {
    }
}
