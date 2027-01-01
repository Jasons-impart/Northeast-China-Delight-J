package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BatchStation;
import com.gunmu.northeast_china_delight.common.blockentity.base.AbstractStationBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

abstract class StationRenderer<T extends AbstractStationBlockEntity> implements BlockEntityRenderer<T> {
    private final ItemRenderer renderer;
    private final int slots;
    private final float height;

    StationRenderer(BlockEntityRendererProvider.Context context, int slots, float height) {
        renderer = context.getItemRenderer();
        this.slots = slots;
        this.height = height;
    }

    @Override
    public void render(T station, float partial, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (station.getLevel() == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, height, 0.5);
        if (slots == 6) {
            var offset =
                    AbstractQuadBlock.Part.SE.getOffset(station.getBlockState().getValue(AbstractQuadBlock.FACING));
            pose.translate(offset.getX() * 0.5, 0, offset.getZ() * 0.5);
        }
        ItemStack result = ItemStack.EMPTY;
        if (station instanceof BatchStation batch) {
            result = batch.getOutput();
            var fluid = batch.getFluid();
            if (!fluid.isEmpty()) {
                surface(fluid, pose.last(), buffer, light);
            }
        }
        if (!result.isEmpty()) {
            draw(station, result, pose, buffer, light, overlay, 0, 0, 0.45F);
        } else {
            int width = slots == 6 ? 3 : slots == 1 ? 1 : 2;
            for (int i = 0; i < slots; i++) {
                float x = (i % width - (width - 1) / 2F) * 0.5F;
                float z = slots == 1 ? 0 : (i / width - 0.5F) * 0.5F;
                draw(station, station.getDisplayItem(i), pose, buffer, light, overlay, x, z, 0.36F);
            }
        }
        pose.popPose();
    }

    private void surface(FluidStack fluid, PoseStack.Pose pose, MultiBufferSource buffers, int light) {
        var type = IClientFluidTypeExtensions.of(fluid.getFluid());
        var texture = type.getStillTexture(fluid);
        if (texture == null) {
            return;
        }
        var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        var sprite = atlas.apply(texture);
        int color = type.getTintColor(fluid);
        if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            sprite = atlas.apply(new ResourceLocation("minecraft", "block/water_still"));
            color = 0xFF86A4CD;
        }
        float half = slots == 6 ? 0.65F : slots == 4 ? 0.36F : 0.24F;
        var vertices = buffers.getBuffer(RenderType.translucent());
        corner(vertices, pose, -half, -half, sprite.getU0(), sprite.getV0(), light, color);
        corner(vertices, pose, -half, half, sprite.getU0(), sprite.getV1(), light, color);
        corner(vertices, pose, half, half, sprite.getU1(), sprite.getV1(), light, color);
        corner(vertices, pose, half, -half, sprite.getU1(), sprite.getV0(), light, color);
    }

    private static void corner(VertexConsumer vertices, PoseStack.Pose pose, float x, float z,
            float u, float v, int light, int tint) {
        vertices.vertex(pose.pose(), x, -0.015F, z).color(tint >> 16 & 255, tint >> 8 & 255, tint & 255, 210)
                .uv(u, v).uv2(light).normal(pose.normal(), 0, 1, 0).endVertex();
    }

    private void draw(T station, ItemStack stack, PoseStack pose, MultiBufferSource buffer,
            int light, int overlay, float x, float z, float scale) {
        if (stack.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(x, 0, z);
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.scale(scale, scale, scale);
        renderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffer, station.getLevel(), 0);
        pose.popPose();
    }
}
