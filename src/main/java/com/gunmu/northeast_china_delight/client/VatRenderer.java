package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.common.blockentity.VatBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

final class VatRenderer extends StationRenderer<VatBlockEntity> {
    VatRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 4, 1.02F);
    }
}
