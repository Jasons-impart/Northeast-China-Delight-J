package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.util.DdIds;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.joml.Matrix4f;

import java.util.List;

/**
 * 1.20.1 客户端：在地图画布上绘制东北小院专属小屋图标（{@code northeast_yard.png}），
 * 视觉表现与 1.21.1 的数据驱动地图装饰对齐。
 */
public final class YardMapIconRenderer
{
    private static final ResourceLocation YARD_ICON_TEXTURE =
            DdIds.of(NortheastChinaDelight.MODID, "textures/map/decorations/northeast_yard.png");
    private static final RenderType YARD_ICON_RENDER_TYPE = RenderType.text(YARD_ICON_TEXTURE);

    private YardMapIconRenderer()
    {
    }

}
