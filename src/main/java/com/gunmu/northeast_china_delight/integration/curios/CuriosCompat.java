package com.gunmu.northeast_china_delight.integration.curios;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Curios 可选联动门面：仅在 {@code OptionalMods.curios()} 为 true 时由调用方引用，避免未安装 Curios 时加载 API 类。
 */
public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static boolean hasBandana(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findFirstCurio(ModItems.GRILL_MASTER_BANDANA.get()).isPresent())
                .orElse(false);
    }
}
