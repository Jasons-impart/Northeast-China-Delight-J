package com.gunmu.northeast_china_delight.data;

import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Path;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

/** Only the generated resource root is writable by these providers. */
@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModDataGenerators {
    private ModDataGenerators() {
    }

    static Path input(String relative) {
        return Path.of(System.getProperty("ncd.datagenDir")).resolve(relative);
    }

    @SubscribeEvent
    public static void gather(GatherDataEvent event) {
        var gen = event.getGenerator();
        var out = gen.getPackOutput();
        var files = event.getExistingFileHelper();
        var lookup = event.getLookupProvider();
        gen.addProvider(event.includeClient(), new BeddingModelProvider(out, files));
        gen.addProvider(event.includeClient(), new ModBlockStateProvider(out, files));
        gen.addProvider(event.includeClient(), new ModItemModelProvider(out, files));
        gen.addProvider(event.includeClient(), new ModLanguageProvider(out, "zh_cn"));
        gen.addProvider(event.includeClient(), new ModLanguageProvider(out, "en_us"));
        gen.addProvider(event.includeServer(), new ModRecipeProvider(out));
        gen.addProvider(event.includeServer(), new GrillSeasoningsProvider(out));
        gen.addProvider(event.includeServer(), new ModLootTableProvider(out));
        var blocks = gen.addProvider(event.includeServer(), new ModBlockTagsProvider(out, lookup, files));
        gen.addProvider(event.includeServer(), new ModItemTagsProvider(out, lookup, blocks.contentsGetter(), files));
        gen.addProvider(event.includeServer(), new ModFluidTagsProvider(out, lookup, files));
    }
}
