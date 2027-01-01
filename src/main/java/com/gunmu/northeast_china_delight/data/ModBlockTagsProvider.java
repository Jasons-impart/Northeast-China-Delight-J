package com.gunmu.northeast_china_delight.data;

import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class ModBlockTagsProvider extends BlockTagsProvider {
    ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
            ExistingFileHelper files) {
        super(output, lookup, MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(NcdTags.Blocks.CLOTH_SEALS).addTag(BlockTags.WOOL_CARPETS)
                .addOptional(new ResourceLocation("farmersdelight", "canvas_rug"));
        tag(NcdTags.Blocks.VAT_SEALS).addTag(NcdTags.Blocks.CLOTH_SEALS)
                .addTag(NcdTags.Blocks.PRESS_STONES).add(Blocks.SNOW_BLOCK);
        tag(BlockTags.BEDS).add(ModBlocks.FLORAL_DOUBLE_BED.get());
        tag(NcdTags.HEAT_SOURCES).add(ModBlocks.BIG_STOVE.get());
    }
}
