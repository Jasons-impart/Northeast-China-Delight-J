package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.JsonObject;
import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.api.recipe.IBigPotRecipe;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.input;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.item;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.list;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.nonNegativeFloat;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.positive;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.readStack;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeInput;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeList;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeStack;

public final class BigPotRecipe extends StationRecipe implements IBigPotRecipe {
    private final ItemStack container;
    private final float experience;

    private BigPotRecipe(ResourceLocation id, List<Ingredient> ingredients, FluidInput fluid, ItemStack container,
            int duration, float experience, ItemStack result) {
        super(id, ingredients, fluid, duration, result, FluidStack.EMPTY);
        this.container = container;
        this.experience = experience;
    }

    @Override
    public int getCookingTicks() {
        return duration;
    }

    @Override
    public ItemStack getServingContainer() {
        return container.copy();
    }

    @Override
    public float getExperience() {
        return experience;
    }

    @Override
    public RecipeType<?> getType() {
        return StationRecipes.BIG_POT.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return StationRecipes.BIG_POT_SERIALIZER.get();
    }

    @Override
    public boolean isSpecial() {
        return false;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= getIngredients().size();
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.BIG_IRON_POT.get());
    }

    static final class Serializer implements RecipeSerializer<BigPotRecipe> {
        @Override
        public BigPotRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new BigPotRecipe(id, list(json, "ingredients", 1, 6), input(json), item(json, "container"),
                    positive(json, "cook_time"), nonNegativeFloat(json, "experience", 0.0F), item(json, "result"));
        }

        @Override
        public BigPotRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new BigPotRecipe(id, list(buf, 1, 6), input(buf), readStack(buf),
                    buf.readVarInt(), buf.readFloat(), readStack(buf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, BigPotRecipe recipe) {
            writeList(buf, recipe.getIngredients());
            writeInput(buf, recipe.fluid);
            writeStack(buf, recipe.container);
            buf.writeVarInt(recipe.duration);
            buf.writeFloat(recipe.experience);
            writeStack(buf, recipe.result);
        }
    }
}
