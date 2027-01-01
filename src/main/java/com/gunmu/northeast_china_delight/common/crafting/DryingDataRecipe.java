package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class DryingDataRecipe implements Recipe<
        Container
        > {
    @Nullable
    private final ResourceLocation id;
    @Nullable
    private final DryingRecipes.Recipe rule;
    @Nullable
    private DryingRecipes.Recipe boundRule;

    private DryingDataRecipe(ResourceLocation id, @Nullable DryingRecipes.Recipe rule) {
        this.id = id;
        this.rule = rule;
    }

    @Nullable
    public DryingRecipes.Recipe rule(ResourceLocation id) {
        if (this.rule == null) {
            return null;
        }
        if (this.boundRule == null || !this.boundRule.id().equals(id)) {
            this.boundRule = this.rule.withId(id);
        }
        return this.boundRule;
    }

    @Override
    public boolean matches(
            Container input,
            Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(
            Container input, RegistryAccess registries
            ) {
        return getResultItem(registries);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(
            RegistryAccess registries
            ) {
        return this.rule == null ? ItemStack.EMPTY : this.rule.results().get(0).copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        if (this.rule != null) {
            ingredients.add(this.rule.input());
        }
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModDryingRecipes.SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModDryingRecipes.TYPE.get();
    }

    @Nullable
    private static DryingRecipes.Recipe decode(JsonObject config, @Nullable ResourceLocation id) {
        if (GsonHelper.getAsBoolean(config, "disabled", false)) {
            return null;
        }
        JsonElement inputJson = config.get("input");
        if (inputJson == null) {
            throw new JsonParseException("风干配方缺少 input");
        }
        Ingredient input = Ingredient.fromJson(inputJson);
        if (input.isEmpty()) {
            throw new JsonParseException("风干配方的食材不能为空");
        }
        JsonArray resultJson = GsonHelper.getAsJsonArray(config, "results");
        if (resultJson.isEmpty() || resultJson.size() > DryingRecipes.MAX_RESULTS) {
            throw new JsonParseException("风干配方必须有 1 到 2 个产物");
        }
        List<ItemStack> results = new ArrayList<>();
        for (JsonElement entry : resultJson) {
            if (!entry.isJsonObject()) {
                throw new JsonParseException("风干配方产物必须是对象");
            }
            JsonObject output = entry.getAsJsonObject();
            ResourceLocation outputId = ResourceLocation.tryParse(GsonHelper.getAsString(output, "item"));
            if (outputId == null || !BuiltInRegistries.ITEM.containsKey(outputId)) {
                throw new JsonParseException("风干配方产物不存在：" + outputId);
            }
            int count = integer(output, "count", 1);
            ItemStack result = new ItemStack(BuiltInRegistries.ITEM.get(outputId), count);
            if (result.isEmpty() || count <= 0 || count > result.getMaxStackSize()) {
                throw new JsonParseException("风干配方产物数量必须为 1 到该物品堆叠上限");
            }
            results.add(result);
        }
        return new DryingRecipes.Recipe(id == null ? DdIds.of(NortheastChinaDelight.MODID, "drying/unbound") : id,
                integer(config, "priority", 0), input, results);
    }

    private static int integer(JsonObject config, String field, int fallback) {
        if (!config.has(field)) {
            return fallback;
        }
        JsonElement value = config.get(field);
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new JsonParseException(field + " 必须是整数");
        }
        try {
            return value.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException exception) {
            throw new JsonParseException(field + " 必须是有效的 32 位整数", exception);
        }
    }

    public static final class Serializer implements RecipeSerializer<DryingDataRecipe> {
        @Override
        public DryingDataRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new DryingDataRecipe(id, decode(GsonHelper.getAsJsonObject(json, "config"), id));
        }

        @Override
        public DryingDataRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            if (!buffer.readBoolean()) {
                return new DryingDataRecipe(id, null);
            }
            int priority = buffer.readVarInt();
            Ingredient input = Ingredient.fromNetwork(buffer);
            int count = buffer.readVarInt();
            if (count < 1 || count > DryingRecipes.MAX_RESULTS) {
                throw new IllegalArgumentException("Invalid drying yield");
            }
            List<ItemStack> results = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                results.add(buffer.readItem());
            }
            return new DryingDataRecipe(id, new DryingRecipes.Recipe(id, priority, input, results));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, DryingDataRecipe recipe) {
            buffer.writeBoolean(recipe.rule != null);
            if (recipe.rule == null) {
                return;
            }
            buffer.writeVarInt(recipe.rule.priority());
            recipe.rule.input().toNetwork(buffer);
            buffer.writeVarInt(recipe.rule.results().size());
            recipe.rule.results().forEach(buffer::writeItem);
        }
    }
}
