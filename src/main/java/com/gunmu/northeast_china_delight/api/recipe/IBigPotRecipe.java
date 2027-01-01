package com.gunmu.northeast_china_delight.api.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import javax.annotation.Nullable;

public interface IBigPotRecipe extends Recipe<RecipeWrapper> {
    @Nullable FluidInput getInputFluid();

    int getCookingTicks();

    ItemStack getServingContainer();

    default float getExperience() {
        return 0.0F;
    }
}
