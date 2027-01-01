package com.gunmu.northeast_china_delight.integration.jade;

import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.api.mechanic.VatSealRegistry;
import com.gunmu.northeast_china_delight.common.blockentity.VatBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Locale;

public enum VatComponentProvider implements IBlockComponentProvider {
    INSTANCE;
    @Override
    public ResourceLocation getUid() {
        return NortheastJadePlugin.VAT_UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof VatBlockEntity station)) {
            return;
        }
        tooltip.add(Component.translatable("message.northeast_china_delight.vat." +
                station.getState().name().toLowerCase(Locale.ROOT)));
        var cover = accessor.getLevel().getBlockState(accessor.getPosition().above());
        boolean sealed = !cover.isAir() && (station.getState() == VatBlockEntity.State.FERMENTING
                || cover.is(NcdTags.Blocks.VAT_SEALS)
                || VatSealRegistry.isSeal(new ItemStack(cover.getBlock())));
        tooltip.add(Component.translatable("jade.northeast_china_delight.vat.cover",
                sealed ? cover.getBlock().getName()
                        : Component.translatable("message.northeast_china_delight.seal.none")));
        NortheastJadePlugin.appendBatchContents(tooltip, station, 4);
    }
}
