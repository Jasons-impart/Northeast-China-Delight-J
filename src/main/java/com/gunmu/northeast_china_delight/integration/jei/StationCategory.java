package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.api.recipe.IPoundRecipe;
import com.gunmu.northeast_china_delight.api.recipe.IVatRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/** The vat, pot and mortar share a batch of ingredients and an optional fluid input. */
final class StationCategory<T extends Recipe<?>> extends AbstractModRecipeCategory<T> {
    StationCategory(IGuiHelper gui, RecipeType<T> type, Item item) {
        super(gui, type, new ItemStack(item), item.getDescription());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, T recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(114, 16);
        Component hint;
        if (recipe instanceof IVatRecipe vat) {
            String key = "message.northeast_china_delight.seal." + vat.getSeal().name().toLowerCase(Locale.ROOT);
            hint = (vat.getSealTag() == null
                    ? Component.translatable(key) : Component.literal("#" + vat.getSealTag().location()))
                    .append(" · " + vat.getFermentationTicks() + " t");
        } else if (recipe instanceof IPoundRecipe pound) {
            hint = Component.translatable("message.northeast_china_delight.mortar.hits", pound.getStrikes());
        } else {
            return;
        }
        label(extras, hint, 2, 52, 162, 26);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder layout, T recipe, IFocusGroup focuses) {
        int x = 2;
        for (var ingredient : recipe.getIngredients()) {
            input(layout, x, 3).addIngredients(ingredient);
            x += 18;
        }
        var level = Minecraft.getInstance().level;
        if (level != null) {
            var result = recipe.getResultItem(level.registryAccess());
            if (!result.isEmpty()) {
                output(layout, 146, 3).addItemStack(result);
            }
        }
        if (recipe instanceof IVatRecipe vat) {
            fluids(layout, vat.getInputFluid(), vat.getFluidOutput());
        }
        if (recipe instanceof IPoundRecipe pound) {
            fluids(layout, pound.getInputFluid(), pound.getFluidOutput());
        }
    }

    private void fluids(IRecipeLayoutBuilder layout, FluidInput fluid, FluidStack result) {
        if (fluid != null) {
            var slot = input(layout, 2, 26);
            if (fluid.fluid() != null) {
                slot.addFluidStack(fluid.fluid(), fluid.amount());
            } else {
                ForgeRegistries.FLUIDS.tags().getTag(fluid.tag()).forEach(f -> slot.addFluidStack(f, fluid.amount()));
            }
        }
        if (!result.isEmpty()) {
            output(layout, 146, 26).addFluidStack(result.getFluid(), result.getAmount());
        }
    }
}
