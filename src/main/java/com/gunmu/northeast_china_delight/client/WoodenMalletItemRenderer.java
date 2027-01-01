package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 图标和立体模型都不在默认加载路径上，须额外注册。 */
public class WoodenMalletItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation ICON_MODEL = DdIds.of(NortheastChinaDelight.MODID, "item/wooden_mallet_icon");
    private static final ResourceLocation HAND_MODEL =
            DdIds.of(NortheastChinaDelight.MODID, "item/wooden_mallet_model");

    private static WoodenMalletItemRenderer instance;

    private WoodenMalletItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    /** 等客户端初始化后再创建渲染器。 */
    public static WoodenMalletItemRenderer get() {
        if (instance == null) {
            instance = new WoodenMalletItemRenderer(
                    Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                    Minecraft.getInstance().getEntityModels());
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
            PoseStack poseStack, MultiBufferSource buffer,
            int packedLight, int packedOverlay) {
        boolean gui = displayContext == ItemDisplayContext.GUI;
        // 自定义渲染器需同时写入模型层和附魔光效层。
        // 极佳模式下 translucentItemSheet 会写入掉落物缓冲，导致物品栏图标不可见。
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
                buffer, gui
                        ? Sheets.translucentCullBlockSheet() : Sheets.translucentItemSheet(), true, stack.hasFoil());
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(),
                consumer,
                null,
                Minecraft.getInstance().getModelManager().getModel(gui ? ICON_MODEL : HAND_MODEL),
                1.0F, 1.0F, 1.0F,
                gui ? 15728880 : packedLight,
                packedOverlay);
    }
}
