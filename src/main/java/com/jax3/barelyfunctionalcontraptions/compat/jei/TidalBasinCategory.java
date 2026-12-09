package com.jax3.barelyfunctionalcontraptions.compat.jei;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

/**
 * "Tidal Basin": Tide sheep into the basin; beside it the day's tide (high at noon and midnight), and lines on what
 * each sheep makes, how the moon changes the swing, and the pool it needs.
 */
public class TidalBasinCategory extends AbstractRecipeCategory<TidalBasinDisplay> {
    public static final IRecipeType<TidalBasinDisplay> TYPE = IRecipeType.create(BarelyFunctionalContraptions.id("tidal_basin"), TidalBasinDisplay.class);
    public static final int WIDTH = 176, HEIGHT = 82;
    private static final int TOP_Y = 10, CHART_X = 70, CHART_W = 98, CHART_H = 26;
    private static final int PANEL = 0xFF23303A, EDGE = 0xFF111A20, ARROW = 0xFF5FA8A0, SKY = 0xFF1B1E26, SEA = 0xFF3FA6E0, SEA_LIGHT = 0xFF8FD3FF;

    private final IDrawableStatic slot;
    private final IDrawableStatic bigSlot;

    public TidalBasinCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("block.barelyfunctionalcontraptions.tidal_basin"),
                gui.createDrawableItemLike(ModItems.TIDAL_BASIN.get()), WIDTH, HEIGHT);
        this.slot = JeiTextures.slot(gui);
        this.bigSlot = JeiTextures.bigSlot(gui);
    }

    @Override
    public void draw(TidalBasinDisplay recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     net.minecraft.client.gui.GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        graphics.fill(0, 0, WIDTH, HEIGHT, EDGE);
        graphics.fill(1, 1, WIDTH - 1, HEIGHT - 1, PANEL);
        graphics.fill(26, TOP_Y + 7, 34, TOP_Y + 9, ARROW);
        graphics.fill(32, TOP_Y + 5, 34, TOP_Y + 11, ARROW);
        int mid = TOP_Y + CHART_H / 2 - 4;
        graphics.fill(CHART_X - 1, TOP_Y - 5, CHART_X + CHART_W + 1, TOP_Y - 5 + CHART_H + 2, EDGE);
        graphics.fill(CHART_X, TOP_Y - 4, CHART_X + CHART_W, TOP_Y - 4 + CHART_H, SKY);
        for (int i = 0; i < CHART_W; i++) {
            float tide = TidalBasinBlockEntity.tide((long) i * TidalBasinBlockEntity.DAY / CHART_W);
            int top = Math.round(mid + 5 - 8 * tide);
            graphics.fill(CHART_X + i, top, CHART_X + i + 1, top + 1, SEA_LIGHT);
            graphics.fill(CHART_X + i, top + 1, CHART_X + i + 1, TOP_Y - 4 + CHART_H, SEA);
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, TidalBasinDisplay recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 6, TOP_Y)
                .setBackground(slot, -1, -1)
                .add(ResourceSheepSpawnEggItem.create(BarelyFunctionalContraptions.id("tide"), 1))
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.translatable("jei.barelyfunctionalcontraptions.tidal_basin.sheep",
                        Tuning.TIDAL_BASIN_MAX_SHEEP).withStyle(ChatFormatting.GRAY)));
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 44, TOP_Y)
                .setBackground(bigSlot, -5, -5)
                .add(ModItems.TIDAL_BASIN.get());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, TidalBasinDisplay recipe, IFocusGroup focuses) {
        int y = TOP_Y + 26;
        for (Component line : List.of(
                Component.translatable("jei.barelyfunctionalcontraptions.tidal_basin.power",
                        ModConfigs.getInt(ModConfigs.SERVER.tidalMeanPerSheep), ModConfigs.getInt(ModConfigs.SERVER.tidalSwingPerSheep)),
                Component.translatable("jei.barelyfunctionalcontraptions.tidal_basin.moon"),
                Component.translatable("jei.barelyfunctionalcontraptions.tidal_basin.pool"))) {
            builder.addText(List.<FormattedText>of(line), WIDTH - 8, 10).setPosition(4, y).setColor(JeiTextures.TEXT_DIM)
                    .setTextAlignment(HorizontalAlignment.CENTER);
            y += 12;
        }
    }
}
