package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat.RecipeAnalysis;
import com.gunmu.northeast_china_delight.common.crafting.BigPotRecipe;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 统一承载本模组大铁锅配方与 FD 继承厨锅配方的 JEI 展示视图。 */
record BigPotJeiRecipe(
        ResourceLocation id,
        Recipe<?> rawRecipe,
        List<Ingredient> solidIngredients,
        List<FluidStack> inputFluids,
        ItemStack container,
        ItemStack result,
        int cookTicks,
        float experience
) {
    static List<BigPotJeiRecipe> all(RecipeManager manager, @Nullable Level level) {
        if (level == null) {
            return List.of();
        }
        List<BigPotJeiRecipe> list = new ArrayList<>();
        for (BigPotRecipe recipe : manager.getAllRecipesFor(StationRecipes.BIG_POT.get())) {
            list.add(fromBigPot(recipe, level));
        }
        for (CookingPotRecipe cooking : manager.getAllRecipesFor(ModRecipeTypes.COOKING.get())) {
            list.add(fromCookingPot(cooking, level));
        }
        return list;
    }

    private static BigPotJeiRecipe fromBigPot(BigPotRecipe recipe, Level level) {
        List<FluidStack> fluids = new ArrayList<>();
        FluidInput inputFluid = recipe.getInputFluid();
        if (inputFluid != null) {
            if (inputFluid.fluid() != null) {
                fluids.add(new FluidStack(inputFluid.fluid(), inputFluid.amount()));
            } else if (inputFluid.tag() != null) {
                for (Fluid fluid : ForgeRegistries.FLUIDS.tags().getTag(inputFluid.tag())) {
                    fluids.add(new FluidStack(fluid, inputFluid.amount()));
                }
            }
        }
        return new BigPotJeiRecipe(
                recipe.getId(),
                recipe,
                List.copyOf(recipe.getIngredients()),
                List.copyOf(fluids),
                recipe.getServingContainer(),
                recipe.getResultItem(level.registryAccess()),
                recipe.getCookingTicks(),
                recipe.getExperience()
        );
    }

    private static BigPotJeiRecipe fromCookingPot(CookingPotRecipe recipe, Level level) {
        RecipeAnalysis analysis = BigPotCookingCompat.analyzeRecipe(level, recipe, FluidStack.EMPTY);
        List<FluidStack> fluids = new ArrayList<>(analysis.baseFluidCandidates().size());
        for (Map.Entry<Fluid, Integer> entry : analysis.baseFluidCandidates().entrySet()) {
            fluids.add(new FluidStack(entry.getKey(), entry.getValue()));
        }
        return new BigPotJeiRecipe(
                recipe.getId(),
                recipe,
                analysis.solidIngredients(),
                List.copyOf(fluids),
                recipe.getOutputContainer(),
                recipe.getResultItem(level.registryAccess()),
                BigPotCookingCompat.scaleCookingPotTime(recipe.getCookTime()),
                recipe.getExperience()
        );
    }
}
