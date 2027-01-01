package com.gunmu.northeast_china_delight.data;

import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class ModFluidTagsProvider extends FluidTagsProvider {
    ModFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
            ExistingFileHelper files) {
        super(output, lookup, MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        for (var family : FluidRegistryHelper.families()) {
            tag(NcdTags.SEASONING_FLUIDS).add(family.source().get(), family.flowing().get());
        }
    }
}
