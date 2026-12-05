package com.jax3.barelyfunctionalcontraptions.mycelial.compat.jei;

import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelDefinition;
import com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry;
import com.jax3.barelyfunctionalcontraptions.mycelial.util.Matchers;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

/** Generates the JEI fuel recipes from the live config; nothing is hardcoded. */
public final class MycelialFuelRecipeFactory {
    private MycelialFuelRecipeFactory() {
    }

    public static List<MycelialFuelRecipe> create() {
        List<Fluid> fluids = acceptedFluids();
        double base = ModConfigs.get(ModConfigs.SERVER.mycelialBaseGeneration);
        int waterAmount = ModConfigs.get(ModConfigs.SERVER.mycelialWaterUse);
        int waterInterval = Tuning.MYCELIAL_CONSUMPTION_INTERVAL;

        List<MycelialFuelRecipe> recipes = new ArrayList<>();
        for (FuelDefinition definition : FuelRegistry.definitions()) {
            List<ItemStack> items = FuelRegistry.itemsFor(definition);
            if (items.isEmpty()) {
                continue;
            }
            double perTick = base * definition.energyMultiplier();
            double total = perTick * definition.burnTicks();
            double perInterval = waterAmount * definition.waterMultiplier();
            long waterPerItem = (long) Math.floor(perInterval * (definition.burnTicks() / (double) waterInterval));
            recipes.add(new MycelialFuelRecipe(definition, items, fluids, perTick, total,
                    (int) Math.min(Integer.MAX_VALUE, waterPerItem), perInterval, waterInterval));
        }
        // Resource wool that burns (Mushroom Wool), one page each.
        for (var entry : FuelRegistry.woolFuels(true)) {
            FuelDefinition definition = entry.getValue();
            double perTick = base * definition.energyMultiplier();
            double total = perTick * definition.burnTicks();
            double perInterval = waterAmount * definition.waterMultiplier();
            long waterPerItem = (long) Math.floor(perInterval * (definition.burnTicks() / (double) waterInterval));
            recipes.add(new MycelialFuelRecipe(definition, List.of(entry.getKey()), fluids, perTick, total,
                    (int) Math.min(Integer.MAX_VALUE, waterPerItem), perInterval, waterInterval));
        }
        return recipes;
    }

    /** Source fluids accepted by the generator tank. */
    public static List<Fluid> acceptedFluids() {
        return List.of(Fluids.WATER);
    }
}
