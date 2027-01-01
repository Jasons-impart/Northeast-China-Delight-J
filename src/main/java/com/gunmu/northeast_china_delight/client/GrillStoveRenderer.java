package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

final class GrillStoveRenderer extends StationRenderer<GrillStoveBlockEntity> {
    GrillStoveRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 4, 1.03F);
    }
}
