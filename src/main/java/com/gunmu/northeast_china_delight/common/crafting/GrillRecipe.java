package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.JsonObject;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.ArrayList;
import java.util.List;

import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.ingredient;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.item;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.list;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.positive;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.readStack;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeList;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeStack;

public final class GrillRecipe extends StationRecipe implements IGrillRecipe {
    private final boolean ordered;
    private final List<Ingredient> steps;

    private GrillRecipe(ResourceLocation id, Ingredient base, List<Ingredient> steps, boolean ordered,
            int duration, ItemStack result) {
        super(id, List.of(base), null, duration, result, FluidStack.EMPTY);
        this.ordered = ordered;
        this.steps = List.copyOf(steps);
        getIngredients().addAll(steps);
    }

    @Override
    public int getCookingTicks() {
        return duration;
    }

    @Override
    public boolean isOrdered() {
        return ordered;
    }

    @Override
    public Ingredient getInput() {
        return getIngredients().get(0);
    }

    @Override
    public List<Ingredient> getSteps() {
        return steps;
    }

    @Override
    public boolean acceptsPrefix(ItemStack base, List<ItemStack> applied) {
        if (!getInput().test(base) || applied.size() > steps.size()) {
            return false;
        }
        if (!ordered) {
            return subset(applied, steps);
        }
        for (int i = 0; i < applied.size(); i++) {
            if (!steps.get(i).test(applied.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean matches(RecipeWrapper input, Level level) {
        if (input.getContainerSize() != steps.size() + 1) {
            return false;
        }
        List<ItemStack> applied = new ArrayList<>();
        for (int i = 1; i < input.getContainerSize(); i++) {
            applied.add(input.getItem(i));
        }
        return acceptsPrefix(input.getItem(0), applied);
    }

    @Override
    public RecipeType<?> getType() {
        return StationRecipes.GRILL.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return StationRecipes.GRILL_SERIALIZER.get();
    }

    static final class Serializer implements RecipeSerializer<GrillRecipe> {
        @Override
        public GrillRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new GrillRecipe(id, ingredient(json, "base"), list(json, "seasonings", 0, 64),
                    GsonHelper.getAsBoolean(json, "ordered", false),
                    positive(json, "cook_time"), item(json, "result"));
        }

        @Override
        public GrillRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new GrillRecipe(id, Ingredient.fromNetwork(buf), list(buf, 0, 64), buf.readBoolean(),
                    buf.readVarInt(), readStack(buf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, GrillRecipe recipe) {
            recipe.getInput().toNetwork(buf);
            writeList(buf, recipe.steps);
            buf.writeBoolean(recipe.ordered);
            buf.writeVarInt(recipe.duration);
            writeStack(buf, recipe.result);
        }
    }
}
