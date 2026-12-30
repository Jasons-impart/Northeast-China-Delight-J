package com.gunmu.northeast_china_delight.mixin;

import com.gunmu.northeast_china_delight.villager.YardMapIconMarker;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 1.20.1 地图数据钩子：
 * 1. 为东北小院地图的目标标记挂上内部识别组件，经原版地图同步包发往客户端；
 * 2. 自动升级旧存档中以 {@code "+"} 登记的已有小院地图；
 * 3. 在客户端原版地图图标绘制期间临时屏蔽该标记，交由 {@link MapRendererMixin} 绘制小屋图标。
 */
@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin
{
}
