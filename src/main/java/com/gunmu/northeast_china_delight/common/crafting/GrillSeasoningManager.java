package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 烧烤自由调料数据驱动管理器，加载 {@code data/<ns>/grill_seasonings/*.json}。
 */
public final class GrillSeasoningManager extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = "grill_seasonings";
    private static final Gson GSON = new GsonBuilder().create();
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final GrillSeasoningManager INSTANCE = new GrillSeasoningManager();

    private static volatile Map<ResourceLocation, GrillSeasoning> active = Map.of();
    private static final Map<ResourceLocation, List<ItemStack>> DISPLAY_CACHE = new ConcurrentHashMap<>();

    private GrillSeasoningManager() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, GrillSeasoning> loaded = new LinkedHashMap<>();
        for (var entry : objects.entrySet()) {
            ResourceLocation id = entry.getKey();
            try {
                GrillSeasoning seasoning = GrillSeasoning.fromJson(id, entry.getValue().getAsJsonObject());
                loaded.put(id, seasoning);
            } catch (Exception e) {
                LOGGER.error("Failed to parse grill seasoning {}", id, e);
            }
        }
        setSeasonings(loaded);
        LOGGER.info("Loaded {} grill seasonings", loaded.size());
    }

    public static void setSeasonings(Map<ResourceLocation, GrillSeasoning> map) {
        active = Collections.unmodifiableMap(new LinkedHashMap<>(map));
        DISPLAY_CACHE.clear();
        GrillSeasoningNbt.clearCache();
    }

    public static void setFromList(List<GrillSeasoning> list) {
        Map<ResourceLocation, GrillSeasoning> map = new LinkedHashMap<>();
        for (GrillSeasoning seasoning : list) {
            map.put(seasoning.id(), seasoning);
        }
        setSeasonings(map);
    }

    public static Collection<GrillSeasoning> all() {
        return active.values();
    }

    public static Map<ResourceLocation, GrillSeasoning> asMap() {
        return active;
    }

    @Nullable
    public static GrillSeasoning get(ResourceLocation id) {
        return active.get(id);
    }

    /** 惰性缓存调料代表物品列表，避免 HUD 渲染热路径每帧调用 {@code Ingredient#getItems()}。 */
    public static List<ItemStack> getDisplayItems(ResourceLocation id) {
        if (id == null) {
            return List.of();
        }
        return DISPLAY_CACHE.computeIfAbsent(id, key -> {
            GrillSeasoning seasoning = active.get(key);
            if (seasoning == null) {
                return List.of();
            }
            ItemStack[] raw = seasoning.ingredient().getItems();
            if (raw.length == 0) {
                return List.of();
            }
            ItemStack[] copies = new ItemStack[raw.length];
            for (int i = 0; i < raw.length; i++) {
                copies[i] = raw[i].copyWithCount(1);
            }
            return List.of(copies);
        });
    }

    @Nullable
    public static GrillSeasoning findMatching(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (GrillSeasoning seasoning : active.values()) {
            if (seasoning.ingredient().test(stack)) {
                return seasoning;
            }
        }
        return null;
    }

    public static void clear() {
        active = Map.of();
        DISPLAY_CACHE.clear();
        GrillSeasoningNbt.clearCache();
    }
}
