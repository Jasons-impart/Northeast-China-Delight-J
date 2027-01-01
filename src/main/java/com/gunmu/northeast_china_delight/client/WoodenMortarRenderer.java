package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.common.blockentity.WoodenMortarBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

final class WoodenMortarRenderer extends StationRenderer<WoodenMortarBlockEntity> {
    WoodenMortarRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 1, 0.62F);
    }
}
