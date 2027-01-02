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
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.nonNegativeFloat;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.positive;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.readStack;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeList;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeStack;

public final class GrillRecipe extends StationRecipe implements IGrillRecipe {
    private final boolean ordered;
    private final List<Ingredient> steps;
    private final float experience;
    private final MountType mount;
    private final boolean allowSeasoning;
    private final CookVisual cookVisual;

    private GrillRecipe(ResourceLocation id, Ingredient base, List<Ingredient> steps, boolean ordered,
            int duration, float experience, ItemStack result, MountType mount, boolean allowSeasoning,
            CookVisual cookVisual) {
        super(id, List.of(base), null, duration, result, FluidStack.EMPTY);
        this.ordered = ordered;
        this.steps = List.copyOf(steps);
        this.experience = experience;
        this.mount = mount;
        this.allowSeasoning = allowSeasoning;
        this.cookVisual = cookVisual;
        getIngredients().addAll(steps);
    }

    @Override
    public int getCookingTicks() {
        return duration;
    }

    @Override
    public float getExperience() {
        return experience;
    }

    @Override
    public boolean isOrdered() {
        return ordered;
    }

    @Override
    public MountType getMount() {
        return mount;
    }

    @Override
    public boolean allowsSeasoning() {
        return allowSeasoning;
    }

    @Override
    public CookVisual getCookVisual() {
        return cookVisual;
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
            MountType mount = json.has("mount")
                    ? MountType.byName(GsonHelper.getAsString(json, "mount"))
                    : MountType.CLAMP;
            boolean allowSeasoning = GsonHelper.getAsBoolean(json, "allow_seasoning", true);
            CookVisual defaultVisual = mount == MountType.SKEWER ? CookVisual.CROSSFADE : CookVisual.TINT;
            CookVisual cookVisual = json.has("cook_visual")
                    ? CookVisual.byName(GsonHelper.getAsString(json, "cook_visual"), defaultVisual)
                    : defaultVisual;
            return new GrillRecipe(id, ingredient(json, "base"), list(json, "seasonings", 0, 64),
                    GsonHelper.getAsBoolean(json, "ordered", false),
                    positive(json, "cook_time"), nonNegativeFloat(json, "experience", 0.0F),
                    item(json, "result"), mount, allowSeasoning, cookVisual);
        }

        @Override
        public GrillRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient base = Ingredient.fromNetwork(buf);
            var steps = list(buf, 0, 64);
            boolean ordered = buf.readBoolean();
            int duration = buf.readVarInt();
            float experience = buf.readFloat();
            ItemStack result = readStack(buf);
            MountType mount = buf.readEnum(MountType.class);
            boolean allowSeasoning = buf.readBoolean();
            CookVisual cookVisual = buf.readEnum(CookVisual.class);
            return new GrillRecipe(id, base, steps, ordered, duration, experience, result, mount,
                    allowSeasoning, cookVisual);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, GrillRecipe recipe) {
            recipe.getInput().toNetwork(buf);
            writeList(buf, recipe.steps);
            buf.writeBoolean(recipe.ordered);
            buf.writeVarInt(recipe.duration);
            buf.writeFloat(recipe.experience);
            writeStack(buf, recipe.result);
            buf.writeEnum(recipe.mount);
            buf.writeBoolean(recipe.allowSeasoning);
            buf.writeEnum(recipe.cookVisual);
        }
    }
}
