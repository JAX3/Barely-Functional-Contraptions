package com.jax3.barelyfunctionalcontraptions.util;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.stream.Stream;

/** The items an ingredient accepts, for showing examples (Ingredient#items is deprecated in favour of slot displays). */
public final class IngredientItems {
    private IngredientItems() {
    }

    public static Stream<Holder<Item>> of(Ingredient ingredient) {
        return ingredient.isCustom() ? ingredient.getCustomIngredient().items() : ingredient.getValues().stream();
    }
}
