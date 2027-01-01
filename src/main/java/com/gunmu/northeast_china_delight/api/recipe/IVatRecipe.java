package com.gunmu.northeast_china_delight.api.recipe;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import javax.annotation.Nullable;

public interface IVatRecipe extends Recipe<RecipeWrapper> {
    Seal getSeal();

    @Nullable TagKey<Block> getSealTag();

    @Nullable FluidInput getInputFluid();

    FluidStack getFluidOutput();

    int getFermentationTicks();

    enum Seal { NONE, STONE, CLOTH, ANY }
}
