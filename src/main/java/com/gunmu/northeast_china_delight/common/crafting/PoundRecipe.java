package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.JsonObject;
import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.api.recipe.IPoundRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.ingredient;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.input;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.item;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.output;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.positive;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.readStack;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeInput;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeStack;

public final class PoundRecipe extends StationRecipe implements IPoundRecipe {
    private PoundRecipe(ResourceLocation id, Ingredient ingredient, FluidInput fluid,
            int duration, ItemStack result, FluidStack output) {
        super(id, List.of(ingredient), fluid, duration, result, output);
    }

    @Override
    public int getStrikes() {
        return duration;
    }

    @Override
    public RecipeType<?> getType() {
        return StationRecipes.POUND.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return StationRecipes.POUND_SERIALIZER.get();
    }

    static final class Serializer implements RecipeSerializer<PoundRecipe> {
        @Override
        public PoundRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new PoundRecipe(id, ingredient(json, "ingredient"), input(json),
                    positive(json, "hits"), item(json, "result_item"), output(json));
        }

        @Override
        public PoundRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new PoundRecipe(id, Ingredient.fromNetwork(buf), input(buf),
                    buf.readVarInt(), readStack(buf), buf.readFluidStack());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, PoundRecipe recipe) {
            recipe.getIngredients().get(0).toNetwork(buf);
            writeInput(buf, recipe.fluid);
            buf.writeVarInt(recipe.duration);
            writeStack(buf, recipe.result);
            buf.writeFluidStack(recipe.liquid);
        }
    }
}
