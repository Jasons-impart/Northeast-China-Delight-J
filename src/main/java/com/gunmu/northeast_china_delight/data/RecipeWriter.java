package com.gunmu.northeast_china_delight.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

/** Preserve the existing recipe IDs, explicit counts and recipe book fields without adding unlock advancements. */
abstract class RecipeWriter {
    private final Consumer<FinishedRecipe> output;

    RecipeWriter(Consumer<FinishedRecipe> output) {
        this.output = output;
    }

    protected static JsonArray ingredients(Ingredient... inputs) {
        var array = new JsonArray();
        for (var input : inputs) {
            array.add(input.toJson());
        }
        return array;
    }

    protected static JsonObject stack(String name, int count) {
        var stack = single(name);
        stack.addProperty("count", count);
        return stack;
    }

    protected static JsonObject single(String name) {
        var result = new JsonObject();
        result.addProperty("item", itemId(name).toString());
        return result;
    }

    protected static ResourceLocation itemId(String name) {
        var id = name.contains(":") ? new ResourceLocation(name) : new ResourceLocation(MODID, name);
        if (!ForgeRegistries.ITEMS.containsKey(id)) {
            throw new IllegalArgumentException("Unknown recipe item " + id);
        }
        return id;
    }

    protected static Ingredient item(String name) {
        Item value = ForgeRegistries.ITEMS.getValue(itemId(name));
        return Ingredient.of(Objects.requireNonNull(value));
    }

    protected static Ingredient tag(String id) {
        return Ingredient.of(ItemTags.create(new ResourceLocation(id)));
    }

    protected void save(String id, String type, JsonObject data) {
        var serializer = ForgeRegistries.RECIPE_SERIALIZERS.getValue(new ResourceLocation(type));
        output.accept(new Recipe(new ResourceLocation(MODID, id), Objects.requireNonNull(serializer, type), data));
    }

    private record Recipe(ResourceLocation id, RecipeSerializer<?> serializer, JsonObject data)
            implements FinishedRecipe {
        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return serializer;
        }

        @Override
        public void serializeRecipeData(JsonObject json) {
            data.entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
        }

        @Override
        @Nullable
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        @Nullable
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
