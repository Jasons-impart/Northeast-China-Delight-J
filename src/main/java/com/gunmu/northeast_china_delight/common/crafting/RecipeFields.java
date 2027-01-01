package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

final class RecipeFields {
    private RecipeFields() {
    }

    static int positive(JsonObject json, String key) {
        if (!GsonHelper.isNumberValue(json, key)) {
            throw new JsonSyntaxException("Expected integer " + key);
        }
        int value;
        try {
            value = json.get(key).getAsBigDecimal().intValueExact();
        } catch (ArithmeticException e) {
            throw new JsonSyntaxException("Expected integer " + key, e);
        }
        if (value < 1) {
            throw new JsonSyntaxException(key + " must be positive");
        }
        return value;
    }

    static float nonNegativeFloat(JsonObject json, String key, float defaultValue) {
        if (!json.has(key)) {
            return defaultValue;
        }
        if (!GsonHelper.isNumberValue(json, key)) {
            throw new JsonSyntaxException("Expected number " + key);
        }
        float value = json.get(key).getAsFloat();
        if (Float.isNaN(value) || Float.isInfinite(value) || value < 0.0F) {
            throw new JsonSyntaxException(key + " must be a non-negative finite number");
        }
        return value;
    }

    // Recipe products can carry NBT even for items that omit it from the normal inventory share tag.
    static void writeStack(FriendlyByteBuf buf, ItemStack stack) {
        buf.writeNbt(stack.isEmpty() ? null : stack.save(new CompoundTag()));
    }

    static ItemStack readStack(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return tag == null ? ItemStack.EMPTY : ItemStack.of(tag);
    }

    static ItemStack item(JsonObject json, String key) {
        if (!json.has(key)) {
            return ItemStack.EMPTY;
        }
        var object = GsonHelper.getAsJsonObject(json, key);
        if (object.has("count")) {
            positive(object, "count");
        }
        var stack = ShapedRecipe.itemStackFromJson(object);
        if (stack.isEmpty() || stack.getCount() > 64) {
            throw new JsonSyntaxException("Invalid " + key);
        }
        return stack;
    }

    static Ingredient ingredient(JsonObject json, String key) {
        if (!json.has(key)) {
            throw new JsonSyntaxException("Missing " + key);
        }
        return Ingredient.fromJson(json.get(key), false);
    }

    static NonNullList<Ingredient> list(JsonObject json, String key, int min, int max) {
        var list = NonNullList.<Ingredient>create();
        if (json.has(key)) {
            for (var element : GsonHelper.getAsJsonArray(json, key)) {
                list.add(Ingredient.fromJson(element, false));
            }
        }
        checkSize(list.size(), min, max);
        return list;
    }

    static NonNullList<Ingredient> list(FriendlyByteBuf buf, int min, int max) {
        int size = buf.readVarInt();
        checkSize(size, min, max);
        var list = NonNullList.<Ingredient>create();
        for (int i = 0; i < size; i++) {
            list.add(Ingredient.fromNetwork(buf));
        }
        return list;
    }

    static void writeList(FriendlyByteBuf buf, List<Ingredient> list) {
        buf.writeVarInt(list.size());
        list.forEach(step -> step.toNetwork(buf));
    }

    static FluidInput input(JsonObject json) {
        if (!json.has("input_fluid")) {
            return null;
        }
        var obj = GsonHelper.getAsJsonObject(json, "input_fluid");
        if (obj.has("tag") == obj.has("fluid")) {
            throw new JsonSyntaxException("Expected fluid or tag");
        }
        int amount = positive(obj, "amount");
        return obj.has("tag")
                ? new FluidInput(null, TagKey.create(Registries.FLUID,
                        new ResourceLocation(GsonHelper.getAsString(obj, "tag"))), amount)
                : new FluidInput(resolve(new ResourceLocation(GsonHelper.getAsString(obj, "fluid"))), null, amount);
    }

    static FluidStack output(JsonObject json) {
        if (!json.has("result_fluid")) {
            return FluidStack.EMPTY;
        }
        var obj = GsonHelper.getAsJsonObject(json, "result_fluid");
        return new FluidStack(resolve(new ResourceLocation(GsonHelper.getAsString(obj, "fluid"))),
                positive(obj, "amount"));
    }

    static void writeInput(FriendlyByteBuf buf, FluidInput input) {
        buf.writeBoolean(input != null);
        if (input == null) {
            return;
        }
        buf.writeBoolean(input.tag() != null);
        buf.writeResourceLocation(input.tag() != null
                ? input.tag().location() : ForgeRegistries.FLUIDS.getKey(input.fluid()));
        buf.writeVarInt(input.amount());
    }

    static FluidInput input(FriendlyByteBuf buf) {
        if (!buf.readBoolean()) {
            return null;
        }
        boolean tag = buf.readBoolean();
        var id = buf.readResourceLocation();
        int amount = buf.readVarInt();
        return tag ? new FluidInput(null, TagKey.create(Registries.FLUID, id), amount)
                : new FluidInput(resolve(id), null, amount);
    }

    private static void checkSize(int size, int min, int max) {
        if (size < min || size > max) {
            throw new JsonSyntaxException("Expected " + min + ".." + max + " ingredients");
        }
    }

    private static Fluid resolve(ResourceLocation id) {
        Fluid fluid = ForgeRegistries.FLUIDS.getValue(id);
        if (fluid == null || fluid == Fluids.EMPTY) {
            throw new JsonSyntaxException("Unknown fluid " + id);
        }
        return fluid;
    }
}
