package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat.RecipeAnalysis;
import com.gunmu.northeast_china_delight.common.crafting.BigPotRecipe;
import com.gunmu.northeast_china_delight.common.menu.BigPotMenu;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.gunmu.northeast_china_delight.mixin.client.RecipeCollectionAccessor;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** 大铁锅配方书组件：支持流体槽+背包流体容器精确过滤、仅在 3×2 槽渲染固体原料幽灵预览，并向界面暴露流体幽灵预览。 */
public final class BigPotRecipeBookComponent extends RecipeBookComponent {
    private static final ResourceLocation RECIPE_BOOK_BUTTONS =
            DdIds.of(NortheastChinaDelight.MODID, "textures/gui/big_pot_recipe_book_buttons.png");

    private FluidStack ghostFluid = FluidStack.EMPTY;

    @Override
    protected void initFilterButtonTextures() {
        this.filterButton.initTextureValues(0, 0, 28, 18, RECIPE_BOOK_BUTTONS);
    }

    public void hide() {
        this.ghostFluid = FluidStack.EMPTY;
        this.setVisible(false);
    }

    /** 返回当前幽灵配方的流体需求；若无幽灵配方或无需基底流体则返回空。 */
    public FluidStack getGhostFluid() {
        if (this.ghostRecipe.getRecipe() == null || this.ghostFluid.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return this.ghostFluid.copy();
    }

    /** 返回当前左侧流体槽是否尚未满足幽灵配方所需的基底流体。 */
    public boolean isGhostFluidMissing() {
        FluidStack needed = getGhostFluid();
        if (needed.isEmpty() || !(this.menu instanceof BigPotMenu bigPotMenu)) {
            return false;
        }
        FluidStack tankFluid = bigPotMenu.getBlockEntity().getFluid();
        return tankFluid.isEmpty()
                || !tankFluid.getFluid().isSame(needed.getFluid())
                || tankFluid.getAmount() < needed.getAmount();
    }

    /** 由客户端 Mixin 在 RecipeBookComponent.updateCollections 中回调，精确修正每个配方集合的可炖煮状态。 */
    public void filterFluidCraftable(List<RecipeCollection> collections) {
        if (this.minecraft == null || this.minecraft.player == null
                || !(this.menu instanceof BigPotMenu bigPotMenu)) {
            return;
        }
        for (RecipeCollection collection : collections) {
            Set<Recipe<?>> craftable = ((RecipeCollectionAccessor) collection).ncd$getCraftable();
            craftable.removeIf(recipe -> !bigPotMenu.canSatisfyFluidForRecipe(this.minecraft.player, recipe));
        }
    }

    @Override
    protected @NotNull Component getRecipeFilterName() {
        return Component.translatable("gui.northeast_china_delight.big_pot.recipe_book.filter");
    }

    @Override
    public void setupGhostRecipe(@NotNull Recipe<?> recipe, @NotNull List<Slot> slots) {
        this.ghostRecipe.setRecipe(recipe);
        this.ghostFluid = FluidStack.EMPTY;
        if (this.minecraft != null && this.minecraft.level != null) {
            ItemStack result = recipe.getResultItem(this.minecraft.level.registryAccess());
            Slot mealSlot = slots.get(BigPotBlockEntity.MEAL_DISPLAY_SLOT);
            if (mealSlot.getItem().isEmpty() && !result.isEmpty()) {
                this.ghostRecipe.addIngredient(Ingredient.of(result), mealSlot.x, mealSlot.y);
            }
        }
        ItemStack container = ItemStack.EMPTY;
        if (recipe instanceof BigPotRecipe bigPot) {
            container = bigPot.getServingContainer();
        } else if (recipe instanceof CookingPotRecipe cookingPot) {
            container = cookingPot.getOutputContainer();
        }
        Slot containerSlot = slots.get(BigPotBlockEntity.CONTAINER_SLOT);
        if (!container.isEmpty() && containerSlot.getItem().isEmpty()) {
            this.ghostRecipe.addIngredient(Ingredient.of(container), containerSlot.x, containerSlot.y);
        }
        List<Ingredient> solids = recipe.getIngredients();
        if (this.minecraft != null && this.minecraft.level != null && this.menu instanceof BigPotMenu bigPotMenu) {
            FluidStack tankFluid = bigPotMenu.getBlockEntity().getFluid();
            RecipeAnalysis analysis = BigPotCookingCompat.analyzeRecipe(
                    this.minecraft.level, recipe, tankFluid);
            solids = analysis.solidIngredients();
            this.ghostFluid = resolveGhostFluid(analysis, tankFluid);
        }
        this.placeRecipe(
                this.menu.getGridWidth(),
                this.menu.getGridHeight(),
                this.menu.getResultSlotIndex(),
                recipe,
                solids.iterator(),
                0);
    }

    private static FluidStack resolveGhostFluid(RecipeAnalysis analysis, FluidStack tankFluid) {
        if (!analysis.hasBaseFluid()) {
            return FluidStack.EMPTY;
        }
        FluidInput explicit = analysis.explicitFluid();
        if (explicit != null) {
            if (explicit.fluid() != null) {
                return new FluidStack(explicit.fluid(), explicit.amount());
            }
            if (explicit.tag() != null) {
                if (!tankFluid.isEmpty() && tankFluid.getFluid().is(explicit.tag())) {
                    return new FluidStack(tankFluid.getFluid(), explicit.amount());
                }
                for (Fluid fluid : ForgeRegistries.FLUIDS.tags().getTag(explicit.tag())) {
                    return new FluidStack(fluid, explicit.amount());
                }
            }
            return FluidStack.EMPTY;
        }
        if (!tankFluid.isEmpty()) {
            int match = analysis.requiredAmountFor(tankFluid);
            if (match > 0) {
                return new FluidStack(tankFluid.getFluid(), match);
            }
        }
        for (Map.Entry<Fluid, Integer> entry : analysis.baseFluidCandidates().entrySet()) {
            return new FluidStack(entry.getKey(), entry.getValue());
        }
        return FluidStack.EMPTY;
    }
}
