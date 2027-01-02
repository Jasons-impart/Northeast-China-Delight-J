package com.gunmu.northeast_china_delight.common.crafting;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 烧烤自由调料 NBT 读写工具与零 GC 的 {@link FoodProperties} 合并缓存。
 */
public final class GrillSeasoningNbt {
    public static final String TAG_KEY = "ncd_seasonings";
    public static final int MAX_SEASONINGS = 3;

    private static final Map<FoodProperties, Map<String, FoodProperties>> MERGE_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private GrillSeasoningNbt() {
    }

    public static void clearCache() {
        synchronized (MERGE_CACHE) {
            MERGE_CACHE.clear();
        }
    }

    public static boolean hasSeasonings(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_KEY, Tag.TAG_LIST)
                && !tag.getList(TAG_KEY, Tag.TAG_STRING).isEmpty();
    }

    public static List<ResourceLocation> read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_KEY, Tag.TAG_LIST)) {
            return List.of();
        }
        ListTag list = tag.getList(TAG_KEY, Tag.TAG_STRING);
        if (list.isEmpty()) {
            return List.of();
        }
        List<ResourceLocation> result = new ArrayList<>(Math.min(MAX_SEASONINGS, list.size()));
        for (int i = 0; i < list.size() && result.size() < MAX_SEASONINGS; i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null && !result.contains(id)) {
                result.add(id);
            }
        }
        result.sort(Comparator.naturalOrder());
        return result;
    }

    public static void apply(ItemStack stack, List<ResourceLocation> ids) {
        if (stack.isEmpty() || ids.isEmpty()) {
            return;
        }
        List<ResourceLocation> normalized = normalize(ids);
        if (normalized.isEmpty()) {
            return;
        }
        ListTag list = new ListTag();
        for (ResourceLocation id : normalized) {
            list.add(StringTag.valueOf(id.toString()));
        }
        stack.getOrCreateTag().put(TAG_KEY, list);
    }

    public static List<ResourceLocation> normalize(List<ResourceLocation> ids) {
        List<ResourceLocation> result = new ArrayList<>(Math.min(MAX_SEASONINGS, ids.size()));
        for (ResourceLocation id : ids) {
            if (id != null && !result.contains(id) && result.size() < MAX_SEASONINGS) {
                result.add(id);
            }
        }
        result.sort(Comparator.naturalOrder());
        return result;
    }

    @Nullable
    public static FoodProperties mergeFoodProperties(ItemStack stack, @Nullable FoodProperties base) {
        if (base == null) {
            return null;
        }
        CompoundTag tag = stack.getTag();
        // 快路径：绝大多数未调味食物直接返回，零对象分配。
        if (tag == null || !tag.contains(TAG_KEY, Tag.TAG_LIST)) {
            return base;
        }
        ListTag list = tag.getList(TAG_KEY, Tag.TAG_STRING);
        if (list.isEmpty()) {
            return base;
        }
        List<ResourceLocation> ids = read(stack);
        if (ids.isEmpty()) {
            return base;
        }
        String key = buildCacheKey(ids);
        synchronized (MERGE_CACHE) {
            Map<String, FoodProperties> byKey = MERGE_CACHE.computeIfAbsent(base, k -> new HashMap<>());
            FoodProperties cached = byKey.get(key);
            if (cached != null) {
                return cached;
            }
            FoodProperties merged = computeMerged(base, ids);
            byKey.put(key, merged);
            return merged;
        }
    }

    private static String buildCacheKey(List<ResourceLocation> ids) {
        if (ids.size() == 1) {
            return ids.get(0).toString();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(ids.get(i));
        }
        return sb.toString();
    }

    private static FoodProperties computeMerged(FoodProperties base, List<ResourceLocation> ids) {
        int bonusNutrition = 0;
        float bonusSaturation = 0.0F;
        List<GrillSeasoning.EffectEntry> bonusEffects = new ArrayList<>();
        boolean anyResolved = false;

        for (ResourceLocation id : ids) {
            GrillSeasoning seasoning = GrillSeasoningManager.get(id);
            if (seasoning == null) {
                continue;
            }
            anyResolved = true;
            bonusNutrition += seasoning.nutrition();
            bonusSaturation += seasoning.saturation();
            bonusEffects.addAll(seasoning.effects());
        }
        if (!anyResolved) {
            return base;
        }

        int newNutrition = Math.max(0, base.getNutrition() + bonusNutrition);
        float baseSat = base.getNutrition() * base.getSaturationModifier() * 2.0F;
        float newSatMod = newNutrition <= 0 ? 0.0F : (baseSat + bonusSaturation) / (newNutrition * 2.0F);

        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(newNutrition)
                .saturationMod(newSatMod);
        if (base.isMeat()) {
            builder.meat();
        }
        if (base.canAlwaysEat()) {
            builder.alwaysEat();
        }
        if (base.isFastFood()) {
            builder.fast();
        }
        for (var pair : base.getEffects()) {
            MobEffectInstance existing = pair.getFirst();
            float probability = pair.getSecond();
            if (existing != null) {
                builder.effect(() -> new MobEffectInstance(existing), probability);
            }
        }
        for (GrillSeasoning.EffectEntry entry : bonusEffects) {
            builder.effect(entry::createInstance, entry.chance());
        }
        return builder.build();
    }
}
