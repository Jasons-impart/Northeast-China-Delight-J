package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.common.crafting.DryingRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.Arrays;
import java.util.List;

public final class DryingJeiRecipes {
    private DryingJeiRecipes() {
    }

    public static List<DryingJeiRecipe> all(RecipeManager manager) {
        if (manager == null) {
            return List.of();
        }
        return DryingRecipes.all(manager).stream()
                .map(recipe -> new DryingJeiRecipe(recipe.id(),
                        Arrays.stream(recipe.input().getItems()).map(ItemStack::copy).toList(),
                        recipe.results().stream().map(ItemStack::copy).toList()))
                .filter(recipe -> !recipe.ingredient().isEmpty())
                .toList();
    }
}
