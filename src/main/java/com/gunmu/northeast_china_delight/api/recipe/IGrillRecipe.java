package com.gunmu.northeast_china_delight.api.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.List;

public interface IGrillRecipe extends Recipe<RecipeWrapper> {
    Ingredient getInput();

    List<Ingredient> getSteps();

    boolean isOrdered();

    boolean acceptsPrefix(ItemStack base, List<ItemStack> applied);

    int getCookingTicks();
}
