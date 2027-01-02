package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据驱动的烧烤自由调料定义（加载自 {@code data/<ns>/grill_seasonings/*.json}）。
 */
public record GrillSeasoning(
        ResourceLocation id,
        Ingredient ingredient,
        int color,
        int nutrition,
        float saturation,
        List<EffectEntry> effects,
        String translationKey
) {
    public record EffectEntry(ResourceLocation effectId, int duration, int amplifier, float chance) {
        @Nullable
        public MobEffectInstance createInstance() {
            MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(effectId);
            if (effect == null) {
                return null;
            }
            return new MobEffectInstance(effect, duration, amplifier);
        }

        public JsonObject toJson() {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", effectId.toString());
            obj.addProperty("duration", duration);
            if (amplifier != 0) {
                obj.addProperty("amplifier", amplifier);
            }
            if (chance < 1.0F) {
                obj.addProperty("chance", chance);
            }
            return obj;
        }

        public void toNetwork(FriendlyByteBuf buf) {
            buf.writeResourceLocation(effectId);
            buf.writeVarInt(duration);
            buf.writeVarInt(amplifier);
            buf.writeFloat(chance);
        }

        public static EffectEntry fromNetwork(FriendlyByteBuf buf) {
            return new EffectEntry(buf.readResourceLocation(), buf.readVarInt(), buf.readVarInt(), buf.readFloat());
        }

        public static EffectEntry fromJson(JsonObject obj) {
            ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(obj, "id"));
            int duration = Math.max(1, GsonHelper.getAsInt(obj, "duration", 100));
            int amplifier = Math.max(0, GsonHelper.getAsInt(obj, "amplifier", 0));
            float chance = Math.max(0.0F, Math.min(1.0F, GsonHelper.getAsFloat(obj, "chance", 1.0F)));
            return new EffectEntry(id, duration, amplifier, chance);
        }
    }

    public static GrillSeasoning fromJson(ResourceLocation id, JsonObject json) {
        if (!json.has("ingredient")) {
            throw new JsonSyntaxException("Missing ingredient in grill seasoning " + id);
        }
        Ingredient ingredient = Ingredient.fromJson(json.get("ingredient"), false);
        int color = parseColor(json, "color", 0xFFFFFF);
        int nutrition = Math.max(0, GsonHelper.getAsInt(json, "nutrition", 0));
        float saturation = Math.max(0.0F, GsonHelper.getAsFloat(json, "saturation", 0.0F));
        List<EffectEntry> effects = new ArrayList<>();
        if (json.has("effects")) {
            JsonArray arr = GsonHelper.getAsJsonArray(json, "effects");
            for (JsonElement element : arr) {
                effects.add(EffectEntry.fromJson(GsonHelper.convertToJsonObject(element, "effect")));
            }
        }
        String defaultKey = "seasoning." + id.getNamespace() + "." + id.getPath().replace('/', '.');
        String translationKey = GsonHelper.getAsString(json, "translation_key", defaultKey);
        return new GrillSeasoning(id, ingredient, color & 0xFFFFFF, nutrition, saturation,
                List.copyOf(effects), translationKey);
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.add("ingredient", ingredient.toJson());
        obj.addProperty("color", String.format("#%06X", color & 0xFFFFFF));
        obj.addProperty("nutrition", nutrition);
        obj.addProperty("saturation", saturation);
        if (!effects.isEmpty()) {
            JsonArray arr = new JsonArray();
            effects.forEach(e -> arr.add(e.toJson()));
            obj.add("effects", arr);
        }
        obj.addProperty("translation_key", translationKey);
        return obj;
    }

    public void toNetwork(FriendlyByteBuf buf) {
        buf.writeResourceLocation(id);
        ingredient.toNetwork(buf);
        buf.writeInt(color & 0xFFFFFF);
        buf.writeVarInt(nutrition);
        buf.writeFloat(saturation);
        buf.writeVarInt(effects.size());
        for (EffectEntry entry : effects) {
            entry.toNetwork(buf);
        }
        buf.writeUtf(translationKey);
    }

    public static GrillSeasoning fromNetwork(FriendlyByteBuf buf) {
        ResourceLocation id = buf.readResourceLocation();
        Ingredient ingredient = Ingredient.fromNetwork(buf);
        int color = buf.readInt() & 0xFFFFFF;
        int nutrition = buf.readVarInt();
        float saturation = buf.readFloat();
        int effectCount = buf.readVarInt();
        List<EffectEntry> effects = new ArrayList<>(effectCount);
        for (int i = 0; i < effectCount; i++) {
            effects.add(EffectEntry.fromNetwork(buf));
        }
        String translationKey = buf.readUtf();
        return new GrillSeasoning(id, ingredient, color, nutrition, saturation, List.copyOf(effects), translationKey);
    }

    private static int parseColor(JsonObject json, String key, int fallback) {
        if (!json.has(key)) {
            return fallback;
        }
        JsonElement el = json.get(key);
        if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()) {
            return el.getAsInt() & 0xFFFFFF;
        }
        String raw = GsonHelper.convertToString(el, key).trim();
        if (raw.startsWith("#")) {
            raw = raw.substring(1);
        } else if (raw.startsWith("0x") || raw.startsWith("0X")) {
            raw = raw.substring(2);
        }
        try {
            return Integer.parseInt(raw, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            throw new JsonSyntaxException("Invalid color '" + raw + "' for " + key, e);
        }
    }
}
