package com.gunmu.northeast_china_delight.integration.jade;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.crop.WoodEarCropBlock;
import com.gunmu.northeast_china_delight.common.block.station.VatBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BatchStation;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class NortheastJadePlugin implements IWailaPlugin {
    public static final ResourceLocation VAT_UID =
            DdIds.of(NortheastChinaDelight.MODID, "vat");
    public static final ResourceLocation WOOD_EAR_UID =
            DdIds.of(NortheastChinaDelight.MODID, "wood_ear");

    static void appendBatchContents(ITooltip tooltip, BatchStation station, int lastSlotInclusive) {
        var fluid = station.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(fluid.getDisplayName().copy().append(" " + fluid.getAmount() + " mB"));
        }
        for (int i = 0; i <= lastSlotInclusive; i++) {
            var stack = station.getDisplayItem(i);
            if (!stack.isEmpty()) {
                tooltip.add(stack.getHoverName().copy().append(" × " + stack.getCount()));
            }
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(VatComponentProvider.INSTANCE, VatBlock.class);
        registration.registerBlockComponent(WoodEarComponentProvider.INSTANCE, WoodEarCropBlock.class);
    }
}
