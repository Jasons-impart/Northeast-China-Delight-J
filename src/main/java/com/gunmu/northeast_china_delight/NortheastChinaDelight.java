package com.gunmu.northeast_china_delight;

import com.gunmu.northeast_china_delight.block.GrillCampfireBlock;
import com.gunmu.northeast_china_delight.block.ModBlockEntities;
import com.gunmu.northeast_china_delight.block.ModBlocks;
import com.gunmu.northeast_china_delight.block.Vat;
import com.gunmu.northeast_china_delight.block.VatBlockEntity;
import com.gunmu.northeast_china_delight.client.GrillCampfireRenderer;
import com.gunmu.northeast_china_delight.client.VatRenderer;
import com.gunmu.northeast_china_delight.client.WoodenMortarRenderer;
import com.gunmu.northeast_china_delight.client.BigPotRenderer;
import com.gunmu.northeast_china_delight.client.QuiltSleepLayer;
import com.gunmu.northeast_china_delight.compat.CreateVillageShops;
import com.gunmu.northeast_china_delight.compat.OptionalMods;
import com.gunmu.northeast_china_delight.compat.create.CreateArmCompat;
import com.gunmu.northeast_china_delight.compat.create.ModFanProcessingTypes;
import com.gunmu.northeast_china_delight.compat.jei.VatJeiSync;
import com.gunmu.northeast_china_delight.crafting.ModVatRecipes;
import com.gunmu.northeast_china_delight.crafting.ModGrillRecipes;
import com.gunmu.northeast_china_delight.crafting.ModDryingRecipes;
import com.gunmu.northeast_china_delight.crafting.ModCraftingRecipes;
import com.gunmu.northeast_china_delight.crafting.ModPoundRecipes;
import com.gunmu.northeast_china_delight.crafting.ModBigPotRecipes;
import com.gunmu.northeast_china_delight.effect.DishEffectEvents;
import com.gunmu.northeast_china_delight.effect.ModEffects;
import com.gunmu.northeast_china_delight.entity.ModEntities;
import com.gunmu.northeast_china_delight.event.ModGameplayEvents;
import com.gunmu.northeast_china_delight.item.LegacySeaWater;
import com.gunmu.northeast_china_delight.fluid.ModFluids;
import com.gunmu.northeast_china_delight.item.ModItems;
import com.gunmu.northeast_china_delight.item.ModSounds;
import com.gunmu.northeast_china_delight.item.PotLidItem;
import com.gunmu.northeast_china_delight.loot.ModLootModifiers;
import com.gunmu.northeast_china_delight.util.DdIds;
import com.gunmu.northeast_china_delight.villager.ModButcherTrades;
import com.gunmu.northeast_china_delight.villager.ModCartographerTrades;
import com.gunmu.northeast_china_delight.villager.ModFarmerTrades;
import com.gunmu.northeast_china_delight.villager.ModFishermanTrades;
import com.gunmu.northeast_china_delight.villager.ModToolsmithTrades;
import com.gunmu.northeast_china_delight.villager.ModVillagerProfessions;
import com.gunmu.northeast_china_delight.villager.ModWandererTrades;
import com.gunmu.northeast_china_delight.villager.SideDishMerchantTrades;
import com.gunmu.northeast_china_delight.worldgen.ModWorldGen;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

// modid 必须与 neoforge.mods.toml 中的条目保持一致
@Mod(NortheastChinaDelight.MODID)
public class NortheastChinaDelight
{
    public static final String MODID = "northeast_china_delight";
    private static final Logger LOGGER = LogUtils.getLogger();

    public NortheastChinaDelight()
    {
        IEventBus modEventBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modEventBus);
        ModSounds.register(modEventBus);
        com.gunmu.northeast_china_delight.particle.ModParticles.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModFluids.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModVatRecipes.register(modEventBus);
        ModGrillRecipes.register(modEventBus);
        ModDryingRecipes.register(modEventBus);
        ModPoundRecipes.register(modEventBus);
        ModBigPotRecipes.register(modEventBus);
        ModCraftingRecipes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModEffects.register(modEventBus);
        // 鼓风机批量风干：机械动力是可选前置，没装就不注册（ModFanProcessingTypes 里全是 Create 的类）
        if (OptionalMods.create()) {
            ModFanProcessingTypes.register(modEventBus);
            CreateArmCompat.register(modEventBus);
            // 村庄副食店换成带机械动力方块的那一套（模组自带的数据包，见 CreateVillageShops）
            modEventBus.addListener(CreateVillageShops::onAddPackFinders);
        }
        ModVillagerProfessions.register(modEventBus);
        ModMapDecorations.register(modEventBus);
        ModWorldGen.register(modEventBus);
        // 老存档兼容：1.21.1 带海水标记的水桶要能读出来
        LegacySeaWater.register(modEventBus);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
                && net.minecraftforge.fml.ModList.get().isLoaded("jei")) {
            VatJeiSync.register();
        }
        // 模组配置（菜肴方块形态的总开关）
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(
                net.minecraftforge.fml.config.ModConfig.Type.COMMON, NortheastChinaConfig.SPEC);

        modEventBus.addListener(this::addItemsToCreativeTab);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::onCommonSetup);

        // 注册服务器及其他游戏事件
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(DishEffectEvents.class);
        // 木耳（给原木去皮）与人参（空手刨土）的钩子
        MinecraftForge.EVENT_BUS.register(ModGameplayEvents.class);
        // 副食商的交易表（每次数据包重载时重新填一遍）
        MinecraftForge.EVENT_BUS.addListener(SideDishMerchantTrades::addTrades);
        // 原版各职业的交易表：农民 / 屠夫 / 渔夫 / 工具匠 / 制图师 / 流浪商人
        MinecraftForge.EVENT_BUS.addListener(ModFarmerTrades::addTrades);
        MinecraftForge.EVENT_BUS.addListener(ModButcherTrades::addTrades);
        MinecraftForge.EVENT_BUS.addListener(ModFishermanTrades::addTrades);
        MinecraftForge.EVENT_BUS.addListener(ModToolsmithTrades::addTrades);
        MinecraftForge.EVENT_BUS.addListener(ModCartographerTrades::addTrades);
        MinecraftForge.EVENT_BUS.addListener(ModWandererTrades::addTrades);
        // 木锅盖当盾牌：挡三成伤害，穿齐四件套全挡
        MinecraftForge.EVENT_BUS.addListener(PotLidItem::onShieldBlock);
        // 「东北行头」四件套：木槌一棒子敲懵（缓慢 + 多击退）
        MinecraftForge.EVENT_BUS.addListener(com.gunmu.northeast_china_delight.item.NortheastOutfit::onLivingDamage);
        MinecraftForge.EVENT_BUS.addListener(com.gunmu.northeast_china_delight.item.NortheastOutfit::onKnockBack);
    }

    private void onCommonSetup(@NotNull FMLCommonSetupEvent event)
    {
        event.enqueueWork(() -> {
            var compostables = net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES;
            ModItems.COMPOSTABLE_SEEDS.forEach(item -> compostables.put(item.get(), 0.3F));
            ModItems.COMPOSTABLE_CROPS.forEach(item -> compostables.put(item.get(), 0.65F));
            // 水盆倒进炼药锅、空盆从满水的炼药锅里舀水
            com.gunmu.northeast_china_delight.item.BasinCauldronInteractions.register();
        });
    }

    private void addItemsToCreativeTab(@NotNull BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey().equals(ModCreativeTabs.INGREDIENTS_TAB_KEY))
        {
            ModItems.INGREDIENT_TAB_ITEMS.forEach(item -> event.accept(item.get()));
        }
        else if (event.getTabKey().equals(ModCreativeTabs.DISHES_TAB_KEY))
        {
            ModItems.DISH_TAB_ITEMS.forEach(item -> event.accept(item.get()));
        }
        else if (event.getTabKey().equals(ModCreativeTabs.BLOCKS_TAB_KEY))
        {
            ModItems.BLOCK_TAB_ITEMS.forEach(item -> event.accept(item.get()));
        }
    }

    private void registerCapabilities(@NotNull RegisterCapabilitiesEvent event)
    {
        // 1.20.1（Forge）的流体与物品能力在 VatBlockEntity#getCapability 里暴露，这里不用注册
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        LOGGER.info("da dong bei shi wo di jia xiang ~");
    }

    @SubscribeEvent
    public void onRightClickCampfire(PlayerInteractEvent.RightClickBlock event)
    {
        if (event.getHand() != InteractionHand.MAIN_HAND || event.isCanceled()
                || !event.getItemStack().is(ModItems.GRILL_RACK.get()))
        {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE))
                || !(level.getBlockEntity(pos) instanceof CampfireBlockEntity fire))
        {
            return;
        }
        // 客户端先拦下来，避免本地预测跑一遍原版营火的交互
        event.setCanceled(true);
        // 必须给一个「已消费」的结果：默认的 PASS 会让客户端接着去处理副手，
        // 副手那次「空手右键」打在刚装好的烤架营火上，会把烤架又撸下来
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level.isClientSide)
        {
            return;
        }
        GrillCampfireBlock.install(level, pos, state, fire);
        if (!event.getEntity().getAbilities().instabuild)
        {
            event.getItemStack().shrink(1);
        }
        level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            LOGGER.info("da dong bei shi wo di jia xiang ~");
            // 木锅盖举起来挡的时候换一个手里的模型（同原版盾牌的 blocking 属性，见 models/item/big_pot_lid.json 的 overrides）
            event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(
                    ModItems.BIG_POT_LID.get(), DdIds.of("minecraft", "blocking"),
                    (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F));
            // 脸盆架镜子照活物要用模板缓冲，主画面默认不带（client/MirrorReflections）
            event.enqueueWork(com.gunmu.northeast_china_delight.client.MirrorReflections::enableStencil);
        }

        /** 本模组的粒子长什么样（particle/ModParticles）：大铁锅汤面上的泡用原版气泡的贴图 */
        @SubscribeEvent
        public static void onRegisterParticles(RegisterParticleProvidersEvent event)
        {
            event.registerSpriteSet(com.gunmu.northeast_china_delight.particle.ModParticles.POT_BUBBLE.get(),
                    com.gunmu.northeast_china_delight.client.PotBubbleParticle.Provider::new);
        }

        @SubscribeEvent
        public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event)
        {
            // 水盆的水面（tintindex 0）跟着群系水色走，和旁边的水一个颜色；脸盆架上放着的水盆也一样
            event.register(
                    (state, level, pos, tintIndex) -> level != null && pos != null
                            ? BiomeColors.getAverageWaterColor(level, pos)
                            : 0x3F76E4,
                    ModBlocks.WATER_BASIN.get(), ModBlocks.BASIN_STAND.get());
            event.register(
                    (state, level, pos, tintIndex) -> {
                        if (level != null && pos != null
                                && level.getBlockEntity(pos) instanceof VatBlockEntity vat
                                && vat.sourWaterMb() > 0) {
                            return 0xD9D2AE;
                        }
                        int color = level != null && pos != null
                                ? BiomeColors.getAverageWaterColor(level, pos)
                                : 0x3F76E4;
                        if (state.getValue(Vat.SALTED)) {
                            int r = (color >> 16) & 0xFF;
                            int g = (color >> 8) & 0xFF;
                            int b = color & 0xFF;
                            r += (int) ((255 - r) * 0.45F);
                            g += (int) ((255 - g) * 0.45F);
                            b += (int) ((255 - b) * 0.45F);
                            color = (r << 16) | (g << 8) | b;
                        }
                        if (level != null && pos != null
                                && level.getBlockEntity(pos) instanceof VatBlockEntity vat) {
                            float weight = 1.0F;
                            for (ItemStack content : vat.contents()) {
                                int tint = com.gunmu.northeast_china_delight.client.VatItemShapes.liquidTint(content);
                                if (tint == 0xFFFFFF) {
                                    continue;
                                }
                                float strength = com.gunmu.northeast_china_delight.client.VatItemShapes
                                        .liquidStrength(content) * weight;
                                color = blend(color, tint, strength);
                                weight *= 0.55F;
                            }
                        }
                        return color;
                    },
                    ModBlocks.VAT.get(), ModBlocks.CREATIVE_VAT.get());
        }

        private static int blend(int base, int tint, float amount)
        {
            float a = Math.max(0.0F, Math.min(1.0F, amount));
            int br = (base >> 16) & 0xFF;
            int bg = (base >> 8) & 0xFF;
            int bb = base & 0xFF;
            int tr = (tint >> 16) & 0xFF;
            int tg = (tint >> 8) & 0xFF;
            int tb = tint & 0xFF;
            int r = (int) (br + (tr - br) * a);
            int g = (int) (bg + (tg - bg) * a);
            int b = (int) (bb + (tb - bb) * a);
            return (r << 16) | (g << 8) | b;
        }

        @SubscribeEvent
        public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event)
        {
            event.register(
                    (stack, tintIndex) -> tintIndex == 0
                            ? com.gunmu.northeast_china_delight.item.BottleColors.of(stack.getItem())
                            : -1,
                    com.gunmu.northeast_china_delight.item.BottleColors.bottles());
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event)
        {
            event.registerBlockEntityRenderer(ModBlockEntities.VAT.get(), VatRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.GRILL_CAMPFIRE.get(), GrillCampfireRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.WOODEN_MORTAR.get(), WoodenMortarRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.BIG_POT.get(), BigPotRenderer::new);
            // 小板凳的座位实体看不见
            event.registerEntityRenderer(ModEntities.SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        }

        @SubscribeEvent
        public static void onAddLayers(EntityRenderersEvent.AddLayers event)
        {
            for (var skin : event.getSkins())
            {
                if (event.getSkin(skin) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer)
                {
                    renderer.addLayer(new QuiltSleepLayer(renderer));
                }
            }
        }

        /**
         * 大脸盆、水盆与 8 道大盆菜的物品栏图标是单独一份 2D 模型（models/item/*_icon.json）。
         * 它们不挂在任何方块/物品的默认模型路径上，得先在这里登记才会被烘焙，
         * 渲染时再由 LargeBasinItemRenderer / DdFeastItemRenderer 从 ModelManager 取回。
         */
        @SubscribeEvent
        public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event)
        {
            registerItemIcon(event, "large_basin_icon");
            registerItemIcon(event, "water_basin_icon");
            registerItemIcon(event, "wooden_mallet_icon");
            registerItemIcon(event, "wooden_mallet_model");
            registerItemIcon(event, "sauerkraut_bone_stew_icon");
            registerItemIcon(event, "ground_pot_chicken_icon");
            registerItemIcon(event, "ground_pot_ribs_icon");
            registerItemIcon(event, "slaughter_feast_icon");
            registerItemIcon(event, "pork_vermicelli_stew_icon");
            registerItemIcon(event, "harvest_stew_icon");
            registerItemIcon(event, "sauerkraut_seafood_stew_icon");
            registerItemIcon(event, "chicken_mushroom_stew_icon");
            registerItemIcon(event, "demoli_fish_stew_icon");
            registerItemIcon(event, "steamed_rice_icon");
            registerItemIcon(event, "mystery_stew_icon");
            registerAllBlockModels(event);
        }

        /**
         * 舂捣的 {@code stage_models} 可以引用任意数据包方块模型，这些模型不一定出现在任何
         * blockstate 里。这里把资源包内所有 {@code models/block/*.json} 登记为可单独烘焙的模型，
         * 之后 BER 和 JEI 才能按 id 取到它们。
         */
        private static void registerAllBlockModels(ModelEvent.RegisterAdditional event)
        {
            var resources = Minecraft.getInstance().getResourceManager()
                    .listResources("models/block", path -> path.getPath().endsWith(".json"));
            for (ResourceLocation location : resources.keySet())
            {
                String path = location.getPath();
                String modelPath = path.substring("models/".length(), path.length() - ".json".length());
                ResourceLocation modelId = DdIds.of(location.getNamespace(), modelPath);
                event.register(modelId);
            }
        }

        private static void registerItemIcon(ModelEvent.RegisterAdditional event, String iconPath)
        {
            event.register(DdIds.of(MODID, "item/" + iconPath));
        }

        /**
         * 格子桌布的方块模型包一层（client/TableclothSkirtModel）：原版平面光照会让垂下的布边取到相邻格，
         * 旁边是不透光方块时整条边发黑；包一层后布边使用桌布所在格的光。
         */
        @SubscribeEvent
        public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event)
        {
            for (var block : ModBlocks.GINGHAM_TABLECLOTHS.values())
            {
                for (var state : block.get().getStateDefinition().getPossibleStates())
                {
                    event.getModels().computeIfPresent(
                            net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state),
                            (id, model) -> new com.gunmu.northeast_china_delight.client.TableclothSkirtModel(model));
                }
            }
        }

        /**
         * 酱油、大酱在流体储罐 / 管道里的贴图。
         * 没有这一段的话，机械动力的储罐会显示成紫黑格。
         *
         * <p>1.20.1 没有这个事件 —— 那边的贴图挂在 {@code FluidType#initializeClient} 上，
         * 见 {@code ModFluids.DdFluidType}。</p>
         */
    }

    /**
     * NeoForge 客户端游戏总线事件（唱片歌词 HUD 与脸盆架镜面渲染）。
     * 单独声明 Bus.GAME，避免早期 NeoForge 21.1.x 在 Bus.MOD 类中注册游戏总线事件时崩溃。
     */

    /**
     * 1.20.1（Forge）的客户端游戏总线事件（唱片歌词 HUD 与脸盆架镜面渲染）。
     * Forge 的 @Mod.EventBusSubscriber 需要通过 Bus.FORGE 订阅主事件总线。
     */
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientForgeEvents
    {
        @SubscribeEvent
        public static void onRenderGui(net.minecraftforge.client.event.RenderGuiEvent.Post event)
        {
            com.gunmu.northeast_china_delight.client.LyricsHudOverlay.render(event.getGuiGraphics(),
                    event.getGuiGraphics().guiWidth(),
                    event.getGuiGraphics().guiHeight());
        }

        @SubscribeEvent
        public static void onRenderLevelStage(net.minecraftforge.client.event.RenderLevelStageEvent event)
        {
            if (event.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                com.gunmu.northeast_china_delight.client.MirrorReflections.render(event.getPoseStack(), event.getCamera(),
                        event.getFrustum(), event.getPartialTick());
            }
        }
    }
}
