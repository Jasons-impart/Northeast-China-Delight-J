package com.gunmu.northeast_china_delight.item;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * 旧存档兼容：3.2.2 起制盐改用水盆，海水桶只作为过渡物品留着（{@link ModItems#SEA_WATER_BUCKET}，没有获取方式）。
 *
 * <p>以前的「海水标记」水桶：1.21.1 身上带 {@code northeast_china_delight:sea_water} 数据组件，组件类型不注册的话
 * 整组物品读档失败、直接消失，所以类型照旧注册（已经没有任何作用，就是一只普通水桶）。
 * 1.20.1 的标记是普通 NBT 标签，读档不受影响，这里什么也不用做。</p>
 */
public final class LegacySeaWater {


    private LegacySeaWater() {
    }

    public static void register(IEventBus modEventBus) {
    }
}
