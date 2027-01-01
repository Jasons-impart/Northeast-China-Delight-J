package com.gunmu.northeast_china_delight.common.worldgen;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** 在服务端注册表就绪后合并数据包，沿用农夫乐事的村庄扩展方式。 */
@Mod.EventBusSubscriber(modid = NortheastChinaDelight.MODID)
public final class VillageIntegration {
    private static final ResourceLocation SMALL_FARM =
            DdIds.of("minecraft", "village/taiga/houses/taiga_small_farm_1");

    private VillageIntegration() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        var access = event.getServer().registryAccess();
        var pools = access.registryOrThrow(Registries.TEMPLATE_POOL);
        var processors = access.registryOrThrow(Registries.PROCESSOR_LIST);
        for (String climate : List.of("plains", "desert", "savanna", "snowy", "taiga")) {
            String path = "village/" + climate + "/";
            addShops(pools, path + "houses");
            addShops(pools, path + "zombie/houses");
            String farm = "farm_" + climate;
            var target = processors.get(DdIds.of("minecraft", farm));
            var extra = processors.get(DdIds.of(NortheastChinaDelight.MODID, farm));
            if (target != null && extra != null) {
                target.list = combine(extra, target);
            }
        }
        var taiga = pools.get(DdIds.of("minecraft", "village/taiga/houses"));
        var extra = processors.get(DdIds.of(NortheastChinaDelight.MODID, "farm_taiga_small"));
        if (taiga != null && extra != null) {
            addSmallFarmCrops(taiga, extra);
        }
    }

    private static List<StructureProcessor> combine(StructureProcessorList extra, StructureProcessorList existing) {
        var result = new ArrayList<>(extra.list());
        result.addAll(existing.list());
        return result;
    }

    private static void addShops(Registry<StructureTemplatePool> pools, String path) {
        var target = pools.get(DdIds.of("minecraft", path));
        var extra = pools.get(DdIds.of(NortheastChinaDelight.MODID, path));
        if (target == null || extra == null) {
            return;
        }
        // 原始带权列表用于序列化，展开的列表用于抽取，保留其他模组已写入的条目。
        target.rawTemplates = new ArrayList<>(target.rawTemplates);
        target.rawTemplates.addAll(extra.rawTemplates);
        target.templates.addAll(extra.templates);
    }

    // 小农田与民房共用苔石处理器，只扩展该模板，不能全局改动 mossify_10_percent。
    private static void addSmallFarmCrops(StructureTemplatePool pool, StructureProcessorList extra) {
        var entries = new ArrayList<>(pool.rawTemplates);
        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            if (!(entry.getFirst() instanceof LegacySinglePoolElement farm)
                    || farm.getClass() != LegacySinglePoolElement.class
                    || !farm.template.left().filter(SMALL_FARM::equals).isPresent()) {
                continue;
            }
            var combined = new StructureProcessorList(combine(extra, farm.processors.value()));
            var replacement = StructurePoolElement.legacy(SMALL_FARM.toString(), Holder.direct(combined))
                    .apply(farm.getProjection());
            entries.set(i, Pair.of(replacement, entry.getSecond()));
            pool.templates.replaceAll(element -> element == farm ? replacement : element);
        }
        pool.rawTemplates = entries;
    }
}
