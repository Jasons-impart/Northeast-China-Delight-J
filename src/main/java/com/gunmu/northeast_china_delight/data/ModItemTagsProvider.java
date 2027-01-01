package com.gunmu.northeast_china_delight.data;

import com.google.gson.JsonParser;
import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.concurrent.CompletableFuture;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class ModItemTagsProvider extends ItemTagsProvider {
    ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
            CompletableFuture<TagsProvider.TagLookup<Block>> blocks, ExistingFileHelper files) {
        super(output, lookup, blocks, MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(ItemTags.BEDS).add(ModBlocks.FLORAL_DOUBLE_BED.get().asItem());
        var source = ModDataGenerators.input("dishes.json");
        try (var reader = Files.newBufferedReader(source)) {
            var dishes = JsonParser.parseReader(reader).getAsJsonObject();
            dishes.entrySet().forEach(group -> {
                var items = tag(NcdTags.Items.dish(group.getKey()));
                for (var path : group.getValue().getAsJsonArray()) {
                    var id = new ResourceLocation(MODID, path.getAsString());
                    items.add(BuiltInRegistries.ITEM.getOptional(id)
                            .orElseThrow(() -> new IllegalArgumentException("Unknown dish " + id)));
                }
            });
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        tag(NcdTags.VAT_SEALS).addTag(ItemTags.WOOL_CARPETS)
                .addOptional(new ResourceLocation("farmersdelight", "canvas_rug"));
        tag(NcdTags.Items.DRY_SEASONINGS).add(ModItems.SALT.get(), Items.SUGAR, ModItems.CUMIN.get(),
                ModItems.CHILI_POWDER.get(), ModItems.PEPPER_POWDER.get(), ModItems.PEPPER_SALT.get());
        tag(NcdTags.Items.GRILL_SEASONINGS).addTag(NcdTags.Items.DRY_SEASONINGS)
                .addTag(NcdTags.FLUID_BOTTLES).addTag(NcdTags.FLUID_JARS)
                .addOptionalTag(new ResourceLocation(MODID, "grill_sauces"))
                .addOptionalTag(new ResourceLocation("forge", "eggs"));
        for (var family : FluidRegistryHelper.families()) {
            tag(NcdTags.FLUID_BOTTLES).add(family.bottle().get());
            tag(NcdTags.FLUID_JARS).add(family.jar().get());
        }
    }
}
