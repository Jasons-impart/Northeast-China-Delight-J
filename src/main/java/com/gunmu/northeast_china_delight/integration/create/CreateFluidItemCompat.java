package com.gunmu.northeast_china_delight.integration.create;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry.ContainedFluid;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry.FillResult;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.List;
import java.util.Optional;

/** 通过 Create 倾倒（Emptying）与注液（Filling）配方扩展含流体物品解析能力。 */
final class CreateFluidItemCompat {
    private CreateFluidItemCompat() {
    }

    static void register() {
        FluidItemResolverRegistry.register(
                DdIds.of(NortheastChinaDelight.MODID, "create_fluid_recipes"),
                300,
                new CreateRecipeResolver());
    }

    private static RecipeWrapper singleWrapper(ItemStack stack) {
        ItemStackHandler handler = new ItemStackHandler(1);
        handler.setStackInSlot(0, stack.copyWithCount(1));
        return new RecipeWrapper(handler);
    }

    private static final class CreateRecipeResolver implements FluidItemResolverRegistry.Resolver {
        @Override
        public Optional<ContainedFluid> resolveContained(Level level, ItemStack stack) {
            RecipeWrapper wrapper = singleWrapper(stack);
            List<EmptyingRecipe> emptying = level.getRecipeManager()
                    .getAllRecipesFor(AllRecipeTypes.EMPTYING.getType());
            for (EmptyingRecipe recipe : emptying) {
                if (recipe.matches(wrapper, level)) {
                    FluidStack fluid = recipe.getResultingFluid();
                    if (!fluid.isEmpty()) {
                        return Optional.of(new ContainedFluid(
                                fluid.copy(), recipe.getResultItem(level.registryAccess()).copy()));
                    }
                }
            }
            List<FillingRecipe> filling = level.getRecipeManager()
                    .getAllRecipesFor(AllRecipeTypes.FILLING.getType());
            for (FillingRecipe recipe : filling) {
                ItemStack result = recipe.getResultItem(level.registryAccess());
                if (result.isEmpty() || !ItemStack.isSameItemSameTags(result, stack)) {
                    continue;
                }
                List<FluidStack> fluids = recipe.getRequiredFluid().getMatchingFluidStacks();
                if (fluids.isEmpty() || recipe.getIngredients().isEmpty()) {
                    continue;
                }
                ItemStack[] empties = recipe.getIngredients().get(0).getItems();
                ItemStack empty = empties.length > 0 ? empties[0].copy() : ItemStack.EMPTY;
                FluidStack sample = fluids.get(0).copy();
                sample.setAmount(recipe.getRequiredFluid().getRequiredAmount());
                if (!sample.isEmpty()) {
                    return Optional.of(new ContainedFluid(sample, empty));
                }
            }
            return Optional.empty();
        }

        @Override
        public Optional<FillResult> resolveFill(Level level, ItemStack emptyStack, FluidStack availableFluid) {
            RecipeWrapper wrapper = singleWrapper(emptyStack);
            List<FillingRecipe> filling = level.getRecipeManager()
                    .getAllRecipesFor(AllRecipeTypes.FILLING.getType());
            for (FillingRecipe recipe : filling) {
                if (!recipe.matches(wrapper, level)) {
                    continue;
                }
                int required = recipe.getRequiredFluid().getRequiredAmount();
                if (required > 0 && availableFluid.getAmount() >= required
                        && recipe.getRequiredFluid().test(availableFluid)) {
                    ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                    if (!result.isEmpty()) {
                        return Optional.of(new FillResult(required, result));
                    }
                }
            }
            return Optional.empty();
        }
    }
}
