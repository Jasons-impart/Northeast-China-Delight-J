package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe.CookVisual;
import com.gunmu.northeast_china_delight.common.block.station.GrillStoveBlock;
import com.gunmu.northeast_china_delight.common.blockentity.GrillSlot.SlotRole;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoning;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class GrillStoveRenderer implements BlockEntityRenderer<GrillStoveBlockEntity> {
    private static final float[] SLOT_U = {-0.375F, -0.125F, 0.125F, 0.375F};
    public static final float RIM_Y = 0.89F;
    public static final float CLAMP_CENTER_Y = 14.625F / 16.0F;
    public static final float SKEWER_SCALE = 0.62F;
    public static final float CLAMP_FOOD_SCALE = 0.45F;
    private static final double LOD_DIST_SQ = 16.0 * 16.0;
    private static final float CLAMP_HINGE_Y = 0.0F;
    private static final float CLAMP_HINGE_Z = 4.0F / 16.0F;

    private static final RenderType OPAQUE_CUTOUT =
            RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);
    private static final RenderType OVERLAY_TRANSLUCENT = CrossfadeRenderType.INSTANCE;

    private static final ResourceLocation SEASONING_OVERLAY =
            new ResourceLocation(NortheastChinaDelight.MODID, "textures/block/grill_seasoning_overlay.png");
    public static final ResourceLocation CLAMP_BASE_MODEL =
            new ResourceLocation(NortheastChinaDelight.MODID, "block/grill_clamp_base");
    public static final ResourceLocation CLAMP_LID_MODEL =
            new ResourceLocation(NortheastChinaDelight.MODID, "block/grill_clamp_lid");

    private final ItemRenderer itemRenderer;
    // 可复用的零 GC 缓冲包装器
    private final ReusableBufferSource tintedBuffers = new ReusableBufferSource();

    GrillStoveRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public int getViewDistance() {
        return 48;
    }

    @Override
    public void render(GrillStoveBlockEntity station, float partial, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        // 性能优化 1：空炉子零开销快路径
        if (!station.hasAnyVisual() || station.getLevel() == null) {
            return;
        }
        // 性能优化 2：16 格 LOD 降级（超过 16 格跳过 crossfade 叠画与撒料颗粒层）
        Vec3 camPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = station.getBlockPos().getX() + 0.5 - camPos.x;
        double dy = station.getBlockPos().getY() + 0.9 - camPos.y;
        double dz = station.getBlockPos().getZ() + 0.5 - camPos.z;
        boolean detailed = (dx * dx + dy * dy + dz * dz) <= LOD_DIST_SQ;

        long gameTime = station.getLevel().getGameTime();
        Direction facing = station.getBlockState().hasProperty(GrillStoveBlock.FACING)
                ? station.getBlockState().getValue(GrillStoveBlock.FACING) : Direction.NORTH;
        float yRot = switch (facing) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };

        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yRot));

        for (int i = 0; i < GrillStoveBlockEntity.SLOT_COUNT; i++) {
            SlotRole role = station.getSlotRole(i);
            if (role == SlotRole.EMPTY || role == SlotRole.CLAMP_SECONDARY) {
                continue;
            }
            ItemStack stack = station.getDisplayItem(i);
            float flipDeg = station.getFlipRotationDegrees(i, gameTime, partial);
            float liftY = station.getFlipHeightOffset(i, gameTime, partial);
            float visualCook = station.isFinished(i) ? 1.0F : station.getVisualCookProgress(i, gameTime, partial);
            boolean finished = station.isFinished(i);
            ItemStack preview = finished ? ItemStack.EMPTY : station.getPreviewOutput(i);
            CookVisual visualMode = station.getCookVisual(i);
            List<ResourceLocation> bonus = detailed ? station.getBonusSeasonings(i) : List.of();

            if (role == SlotRole.CLAMP_PRIMARY) {
                float centerU = (SLOT_U[i] + SLOT_U[Math.min(3, i + 1)]) * 0.5F;
                float openAngle = station.getClampOpenAngle(i, gameTime, partial);
                renderClamp(station, centerU, stack, preview, finished, visualMode, visualCook,
                        flipDeg, liftY, openAngle, detailed, bonus, pose, buffers, light, overlay);
            } else if (!stack.isEmpty()) {
                renderSkewer(station, SLOT_U[i], stack, preview, finished, visualMode, visualCook,
                        flipDeg, liftY, detailed, bonus, pose, buffers, light, overlay);
            }
        }
        pose.popPose();
    }

    private void renderSkewer(GrillStoveBlockEntity station, float u, ItemStack stack, ItemStack preview,
            boolean finished, CookVisual visualMode, float visualCook, float flipDeg, float liftY,
            boolean detailed, List<ResourceLocation> bonus, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        pose.pushPose();
        pose.translate(u, RIM_Y + liftY, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(flipDeg));
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(-45.0F));
        pose.scale(SKEWER_SCALE, SKEWER_SCALE, SKEWER_SCALE);
        drawFoodWithVisual(station, stack, preview, finished, visualMode, visualCook, detailed,
                pose, buffers, light, overlay);
        pose.popPose();

        if (detailed && !bonus.isEmpty() && liftY == 0.0F) {
            renderSeasoningOverlays(u, RIM_Y, 0.10F, 0.28F, bonus, pose, buffers, light);
        }
    }

    private void renderClamp(GrillStoveBlockEntity station, float centerU, ItemStack stack, ItemStack preview,
            boolean finished, CookVisual visualMode, float visualCook, float flipDeg, float liftY,
            float openAngle, boolean detailed, List<ResourceLocation> bonus, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(centerU, CLAMP_CENTER_Y + liftY, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(flipDeg));

        Minecraft mc = Minecraft.getInstance();
        var modelManager = mc.getModelManager();
        var missing = modelManager.getMissingModel();
        var cutout = buffers.getBuffer(RenderType.cutout());

        BakedModel baseModel = modelManager.getModel(CLAMP_BASE_MODEL);
        if (baseModel != missing) {
            pose.pushPose();
            pose.translate(-0.5F, -CLAMP_CENTER_Y, -0.5F);
            mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), cutout, null, baseModel,
                    1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        BakedModel lidModel = modelManager.getModel(CLAMP_LID_MODEL);
        if (lidModel != missing) {
            pose.pushPose();
            pose.translate(0.0F, CLAMP_HINGE_Y, CLAMP_HINGE_Z);
            // 正角度绕 X 轴向背面斜上方抬起打开，避免向下插进炉内炭火。
            pose.mulPose(Axis.XP.rotationDegrees(openAngle));
            pose.translate(0.0F, -CLAMP_HINGE_Y, -CLAMP_HINGE_Z);
            pose.translate(-0.5F, -CLAMP_CENTER_Y, -0.5F);
            mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), cutout, null, lidModel,
                    1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        if (!stack.isEmpty()) {
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            pose.scale(CLAMP_FOOD_SCALE, CLAMP_FOOD_SCALE, CLAMP_FOOD_SCALE);
            drawFoodWithVisual(station, stack, preview, finished, visualMode, visualCook, detailed,
                    pose, buffers, light, overlay);
            pose.popPose();
        }
        pose.popPose();

        if (detailed && !stack.isEmpty() && !bonus.isEmpty() && liftY == 0.0F) {
            renderSeasoningOverlays(centerU, CLAMP_CENTER_Y, 0.20F, 0.20F, bonus, pose, buffers, light);
        }
    }

    private void drawFoodWithVisual(GrillStoveBlockEntity station, ItemStack stack, ItemStack preview,
            boolean finished, CookVisual visualMode, float visualCook, boolean detailed,
            PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (finished || visualCook <= 0.01F) {
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers,
                    station.getLevel(), 0);
            return;
        }
        if (visualMode == CookVisual.TINT) {
            float r;
            float g;
            float b;
            if (visualCook <= 0.55F) {
                float t = visualCook / 0.55F;
                r = Mth.lerp(t, 1.00F, 0.95F);
                g = Mth.lerp(t, 1.00F, 0.80F);
                b = Mth.lerp(t, 1.00F, 0.62F);
            } else {
                float t = Mth.clamp((visualCook - 0.55F) / 0.40F, 0.0F, 1.0F);
                r = Mth.lerp(t, 0.95F, 0.86F);
                g = Mth.lerp(t, 0.80F, 0.68F);
                b = Mth.lerp(t, 0.62F, 0.48F);
            }
            tintedBuffers.setup(buffers, r, g, b, 1.0F, OPAQUE_CUTOUT);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, tintedBuffers,
                    station.getLevel(), 0);
            return;
        }
        // CROSSFADE：生食材强制走不透明 cutout 先画并写入深度；
        // 熟食走不写深度的 translucent，并在厚度轴微扩 1.04F 让正反两面同时平滑浮现熟态。
        tintedBuffers.setup(buffers, 1.0F, 1.0F, 1.0F, 1.0F, OPAQUE_CUTOUT);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, tintedBuffers,
                station.getLevel(), 0);
        if (detailed && visualCook > 0.15F && !preview.isEmpty()) {
            float alpha = smoothstep((visualCook - 0.15F) / 0.80F);
            if (alpha > 0.02F) {
                pose.pushPose();
                pose.scale(1.002F, 1.002F, 1.04F);
                tintedBuffers.setup(buffers, 1.0F, 1.0F, 1.0F, alpha, OVERLAY_TRANSLUCENT);
                itemRenderer.renderStatic(preview, ItemDisplayContext.FIXED, light, overlay, pose, tintedBuffers,
                        station.getLevel(), 0);
                pose.popPose();
            }
        }
    }

    private void renderSeasoningOverlays(float centerU, float baseY, float halfW, float halfL,
            List<ResourceLocation> bonus, PoseStack pose, MultiBufferSource buffers, int light) {
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityTranslucent(SEASONING_OVERLAY));
        PoseStack.Pose entry = pose.last();
        for (int idx = 0; idx < bonus.size(); idx++) {
            GrillSeasoning seasoning = GrillSeasoningManager.get(bonus.get(idx));
            if (seasoning == null) {
                continue;
            }
            int rgb = seasoning.color();
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            float y = baseY + 0.025F + idx * 0.005F;
            overlayVertex(vertices, entry, centerU - halfW, y, -halfL, 0.0F, 0.0F, r, g, b, light);
            overlayVertex(vertices, entry, centerU - halfW, y, halfL, 0.0F, 1.0F, r, g, b, light);
            overlayVertex(vertices, entry, centerU + halfW, y, halfL, 1.0F, 1.0F, r, g, b, light);
            overlayVertex(vertices, entry, centerU + halfW, y, -halfL, 1.0F, 0.0F, r, g, b, light);
        }
    }

    private static void overlayVertex(VertexConsumer v, PoseStack.Pose entry, float x, float y, float z,
            float u, float t, int r, int g, int b, int light) {
        v.vertex(entry.pose(), x, y, z)
                .color(r, g, b, 220)
                .uv(u, t)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(entry.normal(), 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    private static float smoothstep(float t) {
        float c = Mth.clamp(t, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    /** 继承 RenderType 以访问受保护的 create 与 RenderStateShard 常量，定义不写深度的半透明熟度叠加层。 */
    private abstract static class CrossfadeRenderType extends RenderType {
        static final RenderType INSTANCE = create(
                "ncd_grill_crossfade",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                true,
                true,
                CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(
                                TextureAtlas.LOCATION_BLOCKS, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .createCompositeState(false));

        private CrossfadeRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
        }
    }

    /** 零 GC 可复用 BufferSource，支持强制批次（cutout / 不写深度 translucent）与颜色/透明度缩放。 */
    private static final class ReusableBufferSource implements MultiBufferSource {
        private MultiBufferSource delegate;
        private float rMul = 1.0F;
        private float gMul = 1.0F;
        private float bMul = 1.0F;
        private float aMul = 1.0F;
        private RenderType forcedType;
        private final ReusableVertexConsumer consumer = new ReusableVertexConsumer();

        void setup(MultiBufferSource delegate, float r, float g, float b, float a, RenderType forcedType) {
            this.delegate = delegate;
            this.rMul = r;
            this.gMul = g;
            this.bMul = b;
            this.aMul = a;
            this.forcedType = forcedType;
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            RenderType target = forcedType != null ? forcedType : type;
            consumer.reset(delegate.getBuffer(target), rMul, gMul, bMul, aMul);
            return consumer;
        }
    }

    private static final class ReusableVertexConsumer implements VertexConsumer {
        private static final float[] UNIT_BRIGHTNESS = {1.0F, 1.0F, 1.0F, 1.0F};
        private final int[] lightBuf = new int[4];
        private VertexConsumer delegate;
        private float rMul = 1.0F;
        private float gMul = 1.0F;
        private float bMul = 1.0F;
        private float aMul = 1.0F;

        void reset(VertexConsumer parent, float r, float g, float b, float a) {
            this.delegate = parent;
            this.rMul = r;
            this.gMul = g;
            this.bMul = b;
            this.aMul = a;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            delegate.color(
                    Mth.clamp((int) (red * rMul), 0, 255),
                    Mth.clamp((int) (green * gMul), 0, 255),
                    Mth.clamp((int) (blue * bMul), 0, 255),
                    Mth.clamp((int) (alpha * aMul), 0, 255));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            delegate.defaultColor(red, green, blue, alpha);
        }

        @Override
        public void unsetDefaultColor() {
            delegate.unsetDefaultColor();
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float r, float g, float b,
                int light, int overlay) {
            lightBuf[0] = light;
            lightBuf[1] = light;
            lightBuf[2] = light;
            lightBuf[3] = light;
            delegate.putBulkData(pose, quad, UNIT_BRIGHTNESS,
                    r * rMul, g * gMul, b * bMul, aMul,
                    lightBuf, overlay, true);
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness,
                float r, float g, float b, int[] lights, int overlay, boolean readExistingColor) {
            delegate.putBulkData(pose, quad, brightness,
                    r * rMul, g * gMul, b * bMul, aMul,
                    lights, overlay, readExistingColor);
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness,
                float r, float g, float b, float a, int[] lights, int overlay, boolean readExistingColor) {
            delegate.putBulkData(pose, quad, brightness,
                    r * rMul, g * gMul, b * bMul, a * aMul,
                    lights, overlay, readExistingColor);
        }
    }
}
