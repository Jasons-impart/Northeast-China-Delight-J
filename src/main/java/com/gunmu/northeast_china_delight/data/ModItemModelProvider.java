package com.gunmu.northeast_china_delight.data;

import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class ModItemModelProvider extends ItemModelProvider {
    ModItemModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, MODID, files);
    }

    @Override
    protected void registerModels() {
        getBuilder("floral_double_bed").parent(new ModelFile.UncheckedModelFile(modLoc("block/bed/red_head")));
        ModItems.ITEMS.getEntries().forEach(this::model);
        FluidRegistryHelper.ITEMS.getEntries().forEach(this::model);
    }

    private void model(RegistryObject<Item> item) {
        var id = item.getId();
        if (existingFileHelper.exists(id, PackType.CLIENT_RESOURCES, ".json", "models/item")) {
            return;
        }
        String name = id.getPath();
        if (existingFileHelper.exists(id, PackType.CLIENT_RESOURCES, ".png", "textures/item")) {
            singleTexture(name, mcLoc("item/generated"), "layer0", modLoc("item/" + name));
        } else if (item.get() instanceof BlockItem
                && existingFileHelper.exists(id, PackType.CLIENT_RESOURCES, ".json", "models/block")) {
            getBuilder(name).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + name)));
        }
    }
}
