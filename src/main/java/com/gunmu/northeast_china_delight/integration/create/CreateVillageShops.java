package com.gunmu.northeast_china_delight.integration.create;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import java.nio.file.Path;

/** 安装 Create 时用同路径结构替换副食店，无需改动村庄模板池。 */
public final class CreateVillageShops {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PATH = "resourcepacks/create_village_shops";

    private CreateVillageShops() {
    }

    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        Component title = Component.translatable("pack.northeast_china_delight.create_village_shops");
        Path path = ModList.get().getModFileById(NortheastChinaDelight.MODID).getFile().findResource(PATH);
        Pack pack = Pack.readMetaAndCreate("builtin/" + NortheastChinaDelight.MODID + "_create_village_shops",
                title, false,
                name -> new PathPackResources(name, path, true),
                PackType.SERVER_DATA, Pack.Position.BOTTOM, PackSource.BUILT_IN);
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        } else {
            LOGGER.warn("Failed to load built-in Create village shops pack at {}", path);
        }
    }
}
