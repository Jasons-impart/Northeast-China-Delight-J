package com.gunmu.northeast_china_delight.common.crafting;

import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.api.recipe.StationInput;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

abstract class StationRecipe implements Recipe<RecipeWrapper> {
    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients;
    final FluidInput fluid;
    final ItemStack result;
    final FluidStack liquid;
    final int duration;

    StationRecipe(ResourceLocation id, List<Ingredient> ingredients, FluidInput fluid, int duration,
                  ItemStack result, FluidStack liquid) {
        if (duration <= 0 || result.isEmpty() && liquid.isEmpty()) {
            throw new IllegalArgumentException("Invalid recipe " + id);
        }
        this.id = id;
        this.ingredients = NonNullList.create();
        this.ingredients.addAll(ingredients);
        this.fluid = fluid;
        this.duration = duration;
        this.result = result.copy();
        this.liquid = liquid.copy();
    }

    public FluidInput getInputFluid() {
        return fluid;
    }

    public FluidStack getFluidOutput() {
        return liquid.copy();
    }

    // Augmenting paths allow an earlier tag match to move when a later step needs that exact item.
    static boolean subset(List<ItemStack> items, List<Ingredient> choices) {
        if (items.size() > choices.size()) {
            return false;
        }
        int[] owners = new int[choices.size()];
        Arrays.fill(owners, -1);
        for (int i = 0; i < items.size(); i++) {
            if (!assign(i, items, choices, owners, new boolean[choices.size()])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return false;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return result.copy();
    }

    @Override
    public ItemStack assemble(RecipeWrapper input, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public boolean matches(RecipeWrapper input, Level level) {
        FluidStack contents = input instanceof StationInput view ? view.getFluid() : FluidStack.EMPTY;
        if (fluid == null ? !contents.isEmpty() : !fluid.test(contents)) {
            return false;
        }
        // A single tank cannot replace leftover input with a different fluid.
        if (!liquid.isEmpty() && fluid != null && contents.getAmount() != fluid.amount()) {
            return false;
        }
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < input.getContainerSize(); i++) {
            if (!input.getItem(i).isEmpty()) {
                items.add(input.getItem(i));
            }
        }
        return items.size() == ingredients.size() && subset(items, ingredients);
    }

    private static boolean assign(int index,
            List<ItemStack> items, List<Ingredient> choices, int[] owners, boolean[] seen) {
        for (int i = 0; i < choices.size(); i++) {
            if (seen[i] || !choices.get(i).test(items.get(index))) {
                continue;
            }
            seen[i] = true;
            if (owners[i] < 0 || assign(owners[i], items, choices, owners, seen)) {
                owners[i] = index;
                return true;
            }
        }
        return false;
    }
}
