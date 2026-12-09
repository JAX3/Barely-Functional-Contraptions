package com.jax3.barelyfunctionalcontraptions.compat.jei;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Holds the JEI runtime ({@link #runtime}, also used by {@link JeiShortcuts}) and opens JEI pages for the dev screenshot
 * harness. Never class-loaded unless JEI is installed.
 */
public final class JeiDevHook {
    static @Nullable IJeiRuntime runtime;

    private JeiDevHook() {}

    /** Shows the recipes producing ({@code output = true}) or using {@code stack}. Returns false if JEI is not ready. */
    public static boolean show(ItemStack stack, boolean output) {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        var focus = rt.getJeiHelpers().getFocusFactory().createFocus(
                output ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, stack);
        rt.getRecipesGui().show(focus);
        return true;
    }

    /**
     * Diagnostic for the harness: how many resource wool variants JEI's ingredient list holds and how many
     * Mechanical Separation recipes it has, against the number of loaded wool types. Null if JEI is not ready.
     */
    public static @Nullable String separatorReport() {
        IJeiRuntime rt = runtime;
        if (rt == null) return null;
        var wool = com.jax3.barelyfunctionalcontraptions.registry.ModItems.RESOURCE_WOOL.get();
        long listed = rt.getIngredientManager().getAllItemStacks().stream().filter(s -> s.is(wool)).count();
        var recipes = rt.getRecipeManager().createRecipeLookup(SeparationCategory.TYPE).get().toList();
        long woolRecipes = recipes.stream().filter(d -> d.inputs().stream().anyMatch(s -> s.is(wool))).count();
        var missing = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.client().all().stream()
                .filter(r -> rt.getIngredientManager().getAllItemStacks().stream()
                        .noneMatch(s -> r.id().equals(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.getResourceId(s))))
                .map(r -> r.id().toString()).toList();
        return "wool types loaded=" + com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.client().size()
                + ", resource wool in JEI list=" + listed + ", separation recipes=" + recipes.size()
                + " (with resource wool input=" + woolRecipes + "), missing from JEI list=" + missing;
    }

    /**
     * Diagnostic for the harness: this mod's tag pages still visible in JEI (should be none), and the tag pages a
     * Mechanical Separator still appears on. Null if JEI is not ready.
     */
    public static @Nullable String tagReport() {
        IJeiRuntime rt = runtime;
        if (rt == null) return null;
        var recipes = rt.getRecipeManager();
        var focus = rt.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK,
                new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MECHANICAL_SEPARATOR.get()));
        java.util.List<String> ownVisible = new java.util.ArrayList<>(), separatorTags = new java.util.ArrayList<>();
        recipes.createRecipeCategoryLookup().get()
                .filter(c -> c.getRecipeType().getUid().getPath().startsWith("tag_recipes/"))
                .forEach(c -> collect(recipes, c, focus, ownVisible, separatorTags));
        return "own tag pages visible=" + ownVisible + ", tag pages for the separator=" + separatorTags;
    }

    private static <T> void collect(mezz.jei.api.recipe.IRecipeManager recipes, mezz.jei.api.recipe.category.IRecipeCategory<T> category,
                                    mezz.jei.api.recipe.IFocus<?> focus, java.util.List<String> own, java.util.List<String> forSeparator) {
        recipes.createRecipeLookup(category.getRecipeType()).get().forEach(r -> {
            var id = category.getIdentifier(r);
            if (id != null && BarelyFunctionalContraptions.MOD_ID.equals(id.getNamespace())) own.add(id.toString());
        });
        recipes.createRecipeLookup(category.getRecipeType()).limitFocus(java.util.List.of(focus)).get()
                .forEach(r -> forSeparator.add(String.valueOf(category.getIdentifier(r))));
    }

    /** Opens the Infusion Altar category, and reports how many recipes it and Resource Infusion have. */
    public static @Nullable String showAltar() {
        IJeiRuntime rt = runtime;
        if (rt == null) return null;
        rt.getRecipesGui().showTypes(java.util.List.of(AltarCategory.TYPE));
        var altar = rt.getRecipeManager().createRecipeLookup(AltarCategory.TYPE).get().map(d -> d.resource().id().getPath()).toList();
        var byHand = rt.getRecipeManager().createRecipeLookup(InfusionCategory.TYPE).get().map(d -> d.resource().id().getPath()).toList();
        return "altar recipes=" + altar + ", by hand=" + byHand.size() + " (wither by hand: " + byHand.contains("wither") + ")";
    }

    /** Opens the Resource Infusion ({@code infusion = true}) or Mechanical Separation category. */
    public static boolean showCategory(boolean infusion) {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(infusion ? InfusionCategory.TYPE : SeparationCategory.TYPE));
        return true;
    }

    /** Opens the Thermal Reaction page. */
    public static boolean showThermal() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(ThermalCategory.TYPE));
        return true;
    }

    /** Opens the Static Generator page. */
    public static boolean showStatic() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(StaticCategory.TYPE));
        return true;
    }

    /** Opens the Machine Status Panel page. */
    public static boolean showStatusPanel() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(StatusPanelCategory.TYPE));
        return true;
    }

    /** Opens the Wool-Lined Crate page. */
    public static boolean showCrate() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(CrateCategory.TYPE));
        return true;
    }

    /** Opens the Crate Controller page. */
    public static boolean showCrateController() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(CrateControllerCategory.TYPE));
        return true;
    }

    /** Opens the Fleece Trawler pages. */
    public static boolean showFleeceTrawler() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(FleeceTrawlerCategory.TYPE));
        return true;
    }

    /** Opens the Tidal Basin page. */
    public static boolean showTidalBasin() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(TidalBasinCategory.TYPE));
        return true;
    }

    /** Opens the Herd Counter page. */
    public static boolean showHerdCounter() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(HerdCounterCategory.TYPE));
        return true;
    }

    /** Opens the Grass Seeder page. */
    public static boolean showGrassSeeder() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(GrassSeederCategory.TYPE));
        return true;
    }

    /** Opens the Echo Chamber page. */
    public static boolean showEcho() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(EchoCategory.TYPE));
        return true;
    }

    /** Opens the Hume Field Generator page. */
    public static boolean showHumeField() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(HumeFieldCategory.TYPE));
        return true;
    }

    /** Opens the Implosion Chamber's pages. */
    public static boolean showImplosion() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        rt.getRecipesGui().showTypes(java.util.List.of(ImplosionCategory.TYPE));
        return true;
    }

    /** Opens the Implosion Chamber's crafting recipe. */
    public static boolean showImplosionCrafting() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        var focus = rt.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK,
                new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.IMPLOSION_CHAMBER.get()));
        var type = mezz.jei.api.constants.RecipeTypes.CRAFTING;
        var pages = rt.getRecipeManager().createRecipeLookup(type).limitFocus(java.util.List.of(focus)).get().toList();
        rt.getRecipesGui().showRecipes(rt.getRecipeManager().getRecipeCategory(type), pages, java.util.List.of(focus));
        return true;
    }

    /** Opens the Hume Field Generator's crafting recipe. */
    public static boolean showHumeFieldCrafting() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        var focus = rt.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK,
                new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.HUME_FIELD_GENERATOR.get()));
        var type = mezz.jei.api.constants.RecipeTypes.CRAFTING;
        var pages = rt.getRecipeManager().createRecipeLookup(type).limitFocus(java.util.List.of(focus)).get().toList();
        rt.getRecipesGui().showRecipes(rt.getRecipeManager().getRecipeCategory(type), pages, java.util.List.of(focus));
        return true;
    }

    /** Opens the Thermal Reaction Chamber's information page. */
    public static boolean showThermalInfo() {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;
        var focus = rt.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK,
                new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.THERMAL_REACTION_CHAMBER.get()));
        var type = mezz.jei.api.constants.RecipeTypes.INFORMATION;
        var pages = rt.getRecipeManager().createRecipeLookup(type).limitFocus(java.util.List.of(focus)).get().toList();
        rt.getRecipesGui().showRecipes(rt.getRecipeManager().getRecipeCategory(type), pages, java.util.List.of(focus));
        return true;
    }
}
