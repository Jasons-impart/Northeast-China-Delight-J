package com.gunmu.northeast_china_delight.common.item;

import com.google.common.base.Suppliers;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class BottleColors {
    // 等首次实际查询时再解析已经注册的物品。
    private static final Supplier<Map<Item, Integer>> COLORS = Suppliers.memoize(() -> {
        Map<Item, Integer> colors = new IdentityHashMap<>();
        colors.put(ModItems.SOY_SAUCE.get(), 0x3E2410);
        colors.put(ModItems.VINEGAR.get(), 0x6B3A16);
        colors.put(ModItems.SOUR_WATER.get(), 0xC9C09A);
        colors.put(ModItems.WHITE_VINEGAR.get(), 0xE4DCC2);
        colors.put(ModItems.FISH_SAUCE.get(), 0x6B4416);
        colors.put(ModItems.SHRIMP_PASTE.get(), 0x8A4A34);
        colors.put(ModItems.CHILI_OIL.get(), 0xF26B0F);
        colors.put(ModItems.PEANUT_BUTTER.get(), 0xC9A05A);
        colors.put(ModItems.COOKING_OIL.get(), 0xAA7E10);
        colors.put(ModItems.ANIMAL_OIL.get(), 0xEBD98F);
        colors.put(ModItems.KVASS.get(), 0xA05A1E);
        return colors;
    });

    private BottleColors() {
    }

    public static ItemLike[] bottles() {
        return COLORS.get().keySet().toArray(ItemLike[]::new);
    }

    /** 只有双层模型需要为液面层单独染色。 */
    public static ItemLike[] tintedBottles() {
        return new ItemLike[]{ ModItems.KVASS.get() };
    }

    /** 显式补全不透明的 alpha 通道，避免液面变透明。 */
    public static int of(Item item) {
        return 0xFF000000 | COLORS.get().getOrDefault(item, 0xFFFFFF);
    }
}
