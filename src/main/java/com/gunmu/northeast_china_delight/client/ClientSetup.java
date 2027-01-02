package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.api.client.hud.StationHudRegistry;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.item.BottleColors;
import com.gunmu.northeast_china_delight.common.item.WoodenMalletItem;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModEntities;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.registry.ModMenus;
import com.gunmu.northeast_china_delight.common.registry.ModParticles;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import vectorwing.farmersdelight.client.recipebook.RecipeCategories;

import java.util.List;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

public final class ClientSetup {
    private ClientSetup() {
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        static {
            // 在物品首次查询渲染扩展之前注册，避免 common 反向依赖 client。
            WoodenMalletItem.registerClientExtensions(() -> new IClientItemExtensions() {
                @Override
                public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    return WoodenMalletItemRenderer.get();
                }
            });
        }

        @SubscribeEvent
        public static void onLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                PlayerRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    QuiltSleepLayer.install(renderer);
                }
            }
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ItemProperties.register(
                    ModItems.BIG_POT_LID.get(), DdIds.of("minecraft", "blocking"),
                    (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F));
            event.enqueueWork(MirrorReflections::enableStencil);
            event.enqueueWork(() -> MenuScreens.register(ModMenus.BIG_POT.get(), BigPotScreen::new));
        }

        @SubscribeEvent
        public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.POT_BUBBLE.get(),
                    PotBubbleParticle.Provider::new);
        }

        @SubscribeEvent
        public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
            event.register(
                    (state, level, pos, tintIndex) -> level != null && pos != null
                            ? BiomeColors.getAverageWaterColor(level, pos)
                            : 0x3F76E4,
                    ModBlocks.WATER_BASIN.get(), ModBlocks.BASIN_STAND.get());
        }

        @SubscribeEvent
        public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
            // 生成的 GUI 图标占用 0，只有三维水面使用 1。
            event.register((stack, index) -> index == 1 ? 0x3F76E4 : -1, ModItems.WATER_BASIN.get());
            event.register(
                    (stack, tintIndex) -> tintIndex == 0
                            ? BottleColors.of(stack.getItem())
                            : -1,
                    BottleColors.tintedBottles());
        }

        @SubscribeEvent
        public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
            StationHudRegistry.register(GrillHudProvider.INSTANCE);
            event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "station_hud", StationHudOverlay.INSTANCE);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.BASIN_STAND.get(), context ->
                    (stand, partialTick, pose, buffers, light, overlay) -> MirrorReflections.visible(
                            stand.getBlockPos()));
            event.registerBlockEntityRenderer(ModBlockEntities.VAT.get(), VatRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.GRILL_STOVE.get(), GrillStoveRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.WOODEN_MORTAR.get(), WoodenMortarRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.BIG_POT.get(), BigPotRenderer::new);
            event.registerEntityRenderer(ModEntities.SEAT.get(), NoopRenderer::new);
        }

        @SubscribeEvent(priority = EventPriority.LOW)
        public static void onRegisterRecipeBookCategories(RegisterRecipeBookCategoriesEvent event) {
            RecipeBookCategories search = RecipeBookCategories.create(
                    "NORTHEAST_CHINA_DELIGHT_BIG_POT_SEARCH", new ItemStack(Items.COMPASS));
            RecipeBookCategories feasts = RecipeBookCategories.create(
                    "NORTHEAST_CHINA_DELIGHT_BIG_POT_FEASTS", new ItemStack(ModItems.DA_FENG_SHOU.get()));
            RecipeBookCategories fdMeals = RecipeCategories.COOKING_MEALS.get();
            RecipeBookCategories fdDrinks = RecipeCategories.COOKING_DRINKS.get();
            RecipeBookCategories fdMisc = RecipeCategories.COOKING_MISC.get();
            event.registerBookCategories(ModMenus.BIG_POT_RECIPE_BOOK,
                    List.of(search, feasts, fdMeals, fdDrinks, fdMisc));
            event.registerAggregateCategory(search, List.of(feasts, fdMeals, fdDrinks, fdMisc));
            event.registerRecipeCategoryFinder(StationRecipes.BIG_POT.get(), recipe -> feasts);
        }

        @SubscribeEvent
        public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
            event.register("quad_split", QuadSplitGeometryLoader.INSTANCE);
        }

        @SubscribeEvent
        public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
            registerItemIcon(event, "wooden_mallet_icon");
            registerItemIcon(event, "wooden_mallet_model");
            for (ResourceLocation modelId : BigPotRenderer.feastModels()) {
                event.register(modelId);
            }
            event.register(GrillStoveRenderer.CLAMP_BASE_MODEL);
            event.register(GrillStoveRenderer.CLAMP_LID_MODEL);
        }

        @SubscribeEvent
        public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
            for (var block : ModBlocks.GINGHAM_TABLECLOTHS.values()) {
                for (var state : block.get().getStateDefinition().getPossibleStates()) {
                    event.getModels().computeIfPresent(
                            BlockModelShaper.stateToModelLocation(state),
                            (id, model) -> new TableclothSkirtModel(model));
                }
            }
        }

        private static void registerItemIcon(ModelEvent.RegisterAdditional event, String iconPath) {
            event.register(DdIds.of(MODID, "item/" + iconPath));
        }

    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onRecipesUpdated(RecipesUpdatedEvent event) {
            GrillStoveBlockEntity.invalidateClientRecipeCache();
        }

        @SubscribeEvent
        public static void onRenderLevelStage(RenderLevelStageEvent event) {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                MirrorReflections.render(event.getPoseStack(), event.getCamera(),
                        event.getFrustum(), event.getPartialTick());
            }
        }

        @SubscribeEvent
        public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            MirrorReflections.clearCache();
            QuiltSleepLayer.clear();
        }

        @SubscribeEvent
        public static void onLevelUnload(LevelEvent.Unload event) {
            if (event.getLevel().isClientSide()) {
                MirrorReflections.clearCache();
                QuiltSleepLayer.clear();
            }
        }
    }
}
