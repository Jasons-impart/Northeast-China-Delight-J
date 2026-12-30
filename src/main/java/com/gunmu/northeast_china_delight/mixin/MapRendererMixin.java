package com.gunmu.northeast_china_delight.mixin;

import net.minecraft.client.gui.MapRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 1.20.1 客户端地图渲染钩子：
 * 拦截顶层 {@link MapRenderer#render}，在原版绘制期间隐藏东北小院的红叉占位标记，
 * 随后改画 {@code textures/map/decorations/northeast_yard.png} 专属小屋图标。
 */
@Mixin(MapRenderer.class)
public abstract class MapRendererMixin
{
}
