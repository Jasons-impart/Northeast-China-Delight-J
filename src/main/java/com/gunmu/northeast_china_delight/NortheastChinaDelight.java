package com.gunmu.northeast_china_delight;

import com.gunmu.northeast_china_delight.common.config.NortheastChinaConfig;
import com.gunmu.northeast_china_delight.common.crafting.BuiltinFluidItemResolvers;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import com.gunmu.northeast_china_delight.common.crafting.ModDryingRecipes;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.effect.DishEffectEvents;
import com.gunmu.northeast_china_delight.common.event.ModGameplayEvents;
import com.gunmu.northeast_china_delight.common.item.BasinCauldronInteractions;
import com.gunmu.northeast_china_delight.common.item.NortheastOutfit;
import com.gunmu.northeast_china_delight.common.item.PotLidItem;
import com.gunmu.northeast_china_delight.common.network.ModNetwork;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModCreativeTabs;
import com.gunmu.northeast_china_delight.common.registry.ModEffects;
import com.gunmu.northeast_china_delight.common.registry.ModEntities;
import com.gunmu.northeast_china_delight.common.registry.ModFluids;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.registry.ModLootModifiers;
import com.gunmu.northeast_china_delight.common.registry.ModMenus;
import com.gunmu.northeast_china_delight.common.registry.ModParticles;
import com.gunmu.northeast_china_delight.common.registry.ModSounds;
import com.gunmu.northeast_china_delight.common.villager.ModVillagerProfessions;
import com.gunmu.northeast_china_delight.common.villager.ModVillagerTrades;
import com.gunmu.northeast_china_delight.common.worldgen.ModWorldGen;
import com.gunmu.northeast_china_delight.integration.OptionalMods;
import com.gunmu.northeast_china_delight.integration.create.CreateIntegration;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@Mod(NortheastChinaDelight.MODID)
public class NortheastChinaDelight {
    public static final String MODID = "northeast_china_delight";
    private static final Logger LOGGER = LogUtils.getLogger();

    public NortheastChinaDelight() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modEventBus);
        ModSounds.register(modEventBus);
        ModParticles.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModFluids.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModEntities.register(modEventBus);
        StationRecipes.register(modEventBus);
        ModDryingRecipes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModEffects.register(modEventBus);
        BuiltinFluidItemResolvers.register();
        // 仅在安装 Create 时加载直接引用其类型的兼容门面。
        if (OptionalMods.create()) {
            CreateIntegration.register(modEventBus);
        }
        ModVillagerProfessions.register(modEventBus);
        ModWorldGen.register(modEventBus);
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON, NortheastChinaConfig.SPEC);

        modEventBus.addListener(this::onCommonSetup);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(DishEffectEvents.class);
        MinecraftForge.EVENT_BUS.register(ModGameplayEvents.class);
        ModVillagerTrades.register(MinecraftForge.EVENT_BUS);
        MinecraftForge.EVENT_BUS.addListener(PotLidItem::onShieldBlock);
        MinecraftForge.EVENT_BUS.addListener(NortheastOutfit::equipmentChanged);
        MinecraftForge.EVENT_BUS.addListener(NortheastOutfit::onLivingDamage);
        MinecraftForge.EVENT_BUS.addListener(NortheastOutfit::onKnockBack);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("da dong bei shi wo di jia xiang ~");
    }

    @SubscribeEvent
    public void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(GrillSeasoningManager.INSTANCE);
    }

    @SubscribeEvent
    public void onDatapackSync(OnDatapackSyncEvent event) {
        ModNetwork.syncGrillSeasonings(event.getPlayer());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        NortheastOutfit.clearPending();
    }

    private void onCommonSetup(@NotNull FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetwork.register();
            var compostables = ComposterBlock.COMPOSTABLES;
            ModItems.COMPOSTABLE_SEEDS.forEach(item -> compostables.put(item.get(), 0.3F));
            ModItems.COMPOSTABLE_CROPS.forEach(item -> compostables.put(item.get(), 0.65F));
            BasinCauldronInteractions.register();
        });
    }
}
