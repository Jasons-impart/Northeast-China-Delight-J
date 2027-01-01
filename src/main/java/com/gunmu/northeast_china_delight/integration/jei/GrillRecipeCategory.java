package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class GrillRecipeCategory extends AbstractModRecipeCategory<IGrillRecipe> {
    GrillRecipeCategory(IGuiHelper gui) {
        super(gui, NortheastJeiPlugin.GRILL_TYPE, new ItemStack(ModItems.GRILL_STOVE.get()),
                ModItems.GRILL_STOVE.get().getDescription());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder layout, IGrillRecipe recipe, IFocusGroup focuses) {
        input(layout, 3, 3).addIngredients(recipe.getInput());
        var level = Minecraft.getInstance().level;
        if (level != null) {
            output(layout, 146, 3).addItemStack(recipe.getResultItem(level.registryAccess()));
        }
        for (int i = 0; i < recipe.getSteps().size(); i++) {
            int step = i + 1;
            var slot = layout.addInputSlot();
            slot.addIngredients(recipe.getSteps().get(i));
            if (recipe.isOrdered()) {
                slot.addRichTooltipCallback((view, tooltip) ->
                    tooltip.add(Component.translatable("jei.northeast_china_delight.grill.step", step)));
            }
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, IGrillRecipe recipe, IFocusGroup focuses) {
        extras.addAnimatedRecipeArrow(recipe.getCookingTicks()).setPosition(111, 3);
        label(extras, Component.literal(recipe.getCookingTicks() + " t"), 26, 7, 82, 11);
        String mode = recipe.getSteps().isEmpty() ? "none" : recipe.isOrdered() ? "ordered" : "unordered";
        label(extras, Component.translatable("message.northeast_china_delight.grill." + mode), 3, 26, 160, 12);
        if (!recipe.getSteps().isEmpty()) {
            // Only the seasoning inputs scroll. The base and product stay visible for all 64 steps.
            var inputs = extras.getRecipeSlots().getSlots(RecipeIngredientRole.INPUT);
            extras.addScrollGridWidget(inputs.subList(1, inputs.size()), 8, 2).setPosition(3, 41);
        }
    }
}
