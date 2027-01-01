package com.gunmu.northeast_china_delight.api.recipe;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import javax.annotation.Nullable;

public interface IPoundRecipe extends Recipe<RecipeWrapper> {
    @Nullable FluidInput getInputFluid();

    FluidStack getFluidOutput();

    int getStrikes();
}
