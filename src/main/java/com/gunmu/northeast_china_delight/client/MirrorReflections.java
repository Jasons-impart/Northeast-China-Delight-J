package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.decor.FacingDecorBlock;
import com.gunmu.northeast_china_delight.common.block.station.BasinStandBlock;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** 在半透明方块之后绘制活物倒影，避免水盆遮掉镜面。 */
public final class MirrorReflections {
    private static final int MAX_MIRRORS = 2;
    private static final int MAX_ENTITIES = 12;
    private static final double CLEAR_DISTANCE = 3.0;
    private static final double FADE_DISTANCE = 8.0;
    private static final double CAMERA_CLEAR_DISTANCE = 9.0;
    private static final double MAX_DISTANCE = 12.0;

    /** 镜面坐标以朝北的 basin_stand 模型为准。 */
    private static final double HALF_WIDTH = (13.0 - 3.0) / 2.0 / 16.0;
    private static final double Y0 = 22.5 / 16.0;
    private static final double Y1 = 26.5 / 16.0;
    private static final double BACK = 13.9375 / 16.0 - 0.5;
    private static final float TEX_U0 = 3.0F / 16.0F;
    private static final float TEX_U1 = 13.0F / 16.0F;
    private static final float TEX_V1 = 4.0F / 16.0F;
    private static final float GLOSS = 0.35F;
    private static final ResourceLocation MIRROR_TEXTURE = DdIds.of(NortheastChinaDelight.MODID, "block/mirror");

    private static final Set<BlockPos> STANDS = new LinkedHashSet<>();

    private static MirrorBufferSource mirrorBuffers;

    /** 光影模组接管帧缓冲时，连模板缓冲的初始化也要跳过。 */
    private static final boolean ENABLED = Boolean.getBoolean("ncd.mirrors")
            && !ModList.get().isLoaded("oculus")
            && !ModList.get().isLoaded("iris")
            && MirrorReflections.class.getResource("/net/optifine/Config.class") == null;

    private MirrorReflections() {
    }

    public static void clearCache() {
        STANDS.clear();
        mirrorBuffers = null;
    }

    public static void visible(BlockPos pos) {
        if (ENABLED) {
            STANDS.add(pos);
        }
    }

    public static void enableStencil() {
        if (!ENABLED) {
            return;
        }
        RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
        if (!target.isStencilEnabled()) {
            target.enableStencil();
        }
    }

    /** 传入的 PoseStack 以相机为原点。 */
    public static void render(PoseStack poseStack, Camera camera, Frustum frustum, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (!ENABLED || level == null || mc.options.graphicsMode().get() == GraphicsStatus.FAST
                || !mc.getMainRenderTarget().isStencilEnabled()) {
            STANDS.clear();
            return;
        }

        if (STANDS.isEmpty()) {
            return;
        }
        Vec3 cam = camera.getPosition();
        List<Mirror> mirrors = new ArrayList<>();
        for (BlockPos pos : STANDS) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(ModBlocks.BASIN_STAND.get())) {
                continue;
            }
            Mirror mirror = Mirror.of(pos, state.getValue(FacingDecorBlock.FACING),
                    state.getValue(BasinStandBlock.BASIN) == BasinStandBlock.Basin.WATER);
            if (mirror.side(cam) > 0.02 && mirror.center.distanceTo(cam) <= MAX_DISTANCE
                    && frustum.isVisible(mirror.box())) {
                mirrors.add(mirror);
            }
        }
        STANDS.clear();
        mirrors.sort(Comparator.comparingDouble(m -> m.center.distanceToSqr(cam)));
        for (int i = 0; i < Math.min(MAX_MIRRORS, mirrors.size()); i++) {
            Mirror mirror = mirrors.get(i);
            float cameraFade = fade(mirror.center.distanceTo(cam), CAMERA_CLEAR_DISTANCE, MAX_DISTANCE);
            List<Seen> seen = mirror.entities(level, cameraFade);
            if (!seen.isEmpty()) {
                draw(mirror, seen, poseStack, cam, level, partialTick);
            }
        }
    }

    private static float fade(double distance, double near, double far) {
        double t = Mth.clamp((distance - near) / (far - near), 0.0, 1.0);
        return (float) (1.0 - t * t * (3.0 - 2.0 * t));
    }

    /** 模板最低位标记镜面，其余位区分实体。 */
    private static int stencilRef(int i) {
        return 1 | ((i + 1) << 1);
    }

    private static void draw(Mirror mirror, List<Seen> seen, PoseStack poseStack, Vec3 cam,
            ClientLevel level, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        mc.getMainRenderTarget().bindWrite(false);
        Matrix4f pose = poseStack.last().pose();
        // 镜面略向前移，避免与模型发生深度冲突。
        Vec3 shift = mirror.normal.scale(0.003).subtract(cam);
        Vec3[] corners = {mirror.corner(1, 1).add(shift), mirror.corner(-1, 1).add(shift),
                mirror.corner(-1, -1).add(shift), mirror.corner(1, -1).add(shift)};
        Vec3 back = mirror.normal.scale(-0.01).subtract(cam);
        Vec3[] behind = {mirror.corner(1, 1).add(back), mirror.corner(-1, 1).add(back),
                mirror.corner(-1, -1).add(back), mirror.corner(1, -1).add(back)};

        try {
            RenderSystem.stencilMask(0xFF);
            RenderSystem.clearStencil(0);
            RenderSystem.clear(GL11.GL_STENCIL_BUFFER_BIT, Minecraft.ON_OSX);
            GL11.glEnable(GL11.GL_STENCIL_TEST);
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();

            // 只标记通过深度测试的镜面，保留前景遮挡。
            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.depthMask(false);
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.stencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
            RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);
            quad(pose, corners);

            // 清除镜内深度，让倒影只与其他倒影比较深度。
            RenderSystem.stencilFunc(GL11.GL_EQUAL, 1, 0xFF);
            RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(GL11.GL_ALWAYS);
            GL11.glDepthRange(1.0, 1.0);
            quad(pose, corners);
            GL11.glDepthRange(0.0, 1.0);
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.colorMask(true, true, true, true);

            // 镜像变换会反转三角形绕序。
            RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);
            RenderSystem.enableCull();
            GL11.glFrontFace(GL11.GL_CW);
            drawEntities(mirror, seen, poseStack, cam, partialTick);
            GL11.glFrontFace(GL11.GL_CCW);
            RenderSystem.disableCull();
            // 实体渲染会关闭深度测试，须恢复以免粒子穿透镜面。
            RenderSystem.enableDepthTest();

            RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
            RenderSystem.depthMask(false);
            RenderSystem.depthFunc(GL11.GL_ALWAYS);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            int light = LevelRenderer.getLightColor(level, mirror.pos.above());
            float shade = level.getShade(mirror.facing, true);
            for (int i = 0; i < seen.size(); i++) {
                RenderSystem.stencilFunc(GL11.GL_EQUAL, stencilRef(i), 0xFF);
                glossQuad(pose, corners, light, shade, GLOSS + (1.0F - GLOSS) * (1.0F - seen.get(i).fade()));
            }
            RenderSystem.disableBlend();

            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.depthMask(true);
            RenderSystem.stencilFunc(GL11.GL_EQUAL, 1, 0x01);
            quad(pose, corners);
            if (mirror.translucent && Minecraft.useShaderTransparency()) {
                // 极佳模式下将无倒影处的深度后移，给半透明层的镜面留出合成空间。
                RenderSystem.stencilFunc(GL11.GL_EQUAL, 1, 0xFF);
                quad(pose, behind);
            }
        } finally {
            GL11.glDepthRange(0.0, 1.0);
            GL11.glFrontFace(GL11.GL_CCW);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.stencilMask(0xFF);
            RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(true);
            RenderSystem.stencilFunc(GL11.GL_ALWAYS, 0, 0xFF);
            RenderSystem.clear(GL11.GL_STENCIL_BUFFER_BIT, Minecraft.ON_OSX);
            GL11.glDisable(GL11.GL_STENCIL_TEST);
            RenderSystem.enableCull();
        }
    }

    private static void drawEntities(Mirror mirror, List<Seen> seen, PoseStack poseStack, Vec3 cam,
            float partialTick) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        MirrorBufferSource buffers = bufferSource();
        Vec3 c = mirror.center.subtract(cam);
        poseStack.pushPose();
        poseStack.translate(c.x, c.y, c.z);
        poseStack.scale(mirror.normal.x != 0 ? -1.0F : 1.0F, 1.0F, mirror.normal.z != 0 ? -1.0F : 1.0F);
        poseStack.translate(-c.x, -c.y, -c.z);
        dispatcher.setRenderShadow(false);
        try {
            for (int i = 0; i < seen.size(); i++) {
                LivingEntity entity = seen.get(i).entity();
                double x = Mth.lerp(partialTick, entity.xOld, entity.getX()) - cam.x;
                double y = Mth.lerp(partialTick, entity.yOld, entity.getY()) - cam.y;
                double z = Mth.lerp(partialTick, entity.zOld, entity.getZ()) - cam.z;
                float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
                // 模板状态在提交时生效，切换实体编号前必须提交当前批次。
                RenderSystem.stencilFunc(GL11.GL_EQUAL, stencilRef(i), 0x01);
                dispatcher.render(entity, x, y, z, yaw, partialTick, poseStack, buffers,
                        dispatcher.getPackedLightCoords(entity, partialTick));
                buffers.endBatch();
            }
        } finally {
            buffers.discardPending();
            dispatcher.setRenderShadow(true);
            poseStack.popPose();
        }
    }

    private static MirrorBufferSource bufferSource() {
        if (mirrorBuffers == null) {
            mirrorBuffers = new MirrorBufferSource();
        }
        return mirrorBuffers;
    }

    private static void quad(Matrix4f pose, Vec3[] corners) {
        RenderSystem.setShader(GameRenderer::getPositionShader);
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        for (Vec3 v : corners) {
            builder.vertex(pose, (float) v.x, (float) v.y, (float) v.z).endVertex();
        }
        BufferUploader.drawWithShader(builder.end());
    }

    /** 沿用模型的 UV、光照和朝向亮度，使倒影淡出后与原镜面一致。 */
    private static void glossQuad(Matrix4f pose, Vec3[] corners, int light, float shade, float alpha) {
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(MIRROR_TEXTURE);
        float u0 = Mth.lerp(TEX_U0, sprite.getU0(), sprite.getU1());
        float u1 = Mth.lerp(TEX_U1, sprite.getU0(), sprite.getU1());
        float v0 = sprite.getV0();
        float v1 = Mth.lerp(TEX_V1, sprite.getV0(), sprite.getV1());
        float[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
        RenderSystem.setShader(GameRenderer::getPositionColorTexLightmapShader);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
        for (int i = 0; i < 4; i++) {
            builder.vertex(pose, (float) corners[i].x, (float) corners[i].y, (float) corners[i].z)
                    .color(shade, shade, shade, alpha).uv(uv[i][0], uv[i][1]).uv2(light).endVertex();
        }
        BufferUploader.drawWithShader(builder.end());
        Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
    }

    /** 各渲染层独立缓冲以支持同时写入，附魔光效须等本体写入深度后再提交。 */
    private static final class MirrorBufferSource extends MultiBufferSource.BufferSource {
        private static final int INITIAL_CAPACITY = 1536;
        private static final int MAX_CACHED_BUFFERS = 64;
        private static final int PASS_NORMAL = 0;
        private static final int PASS_TRANSLUCENT = 1;
        private static final int PASS_GLINT = 2;

        private final Set<RenderType> activeTypes = new LinkedHashSet<>();
        private final Map<RenderType, Integer> passCache = new HashMap<>();

        MirrorBufferSource() {
            super(new BufferBuilder(INITIAL_CAPACITY), new LinkedHashMap<>());
        }

        /** 丢弃异常中断的批次，避免残留顶点进入下一帧。 */
        void discardPending() {
            if (this.startedBuffers.isEmpty() && this.activeTypes.isEmpty()) {
                return;
            }
            for (BufferBuilder dirty : this.startedBuffers) {
                if (dirty.building()) {
                    dirty.discard();
                }
            }
            this.startedBuffers.clear();
            this.activeTypes.clear();
            this.lastState = Optional.empty();
            trimCache();
        }

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            this.fixedBuffers.computeIfAbsent(renderType, t -> new BufferBuilder(INITIAL_CAPACITY));
            this.passCache.computeIfAbsent(renderType, MirrorBufferSource::classifyPass);
            VertexConsumer consumer = super.getBuffer(renderType);
            this.activeTypes.add(renderType);
            return consumer;
        }

        @Override
        public void endBatch(RenderType renderType) {
            this.activeTypes.remove(renderType);
            super.endBatch(renderType);
        }

        @Override
        public void endBatch() {
            if (!this.activeTypes.isEmpty()) {
                List<RenderType> pending = new ArrayList<>(this.activeTypes);
                List<RenderType> translucent = null;
                List<RenderType> glints = null;
                for (RenderType type : pending) {
                    int pass = this.passCache.getOrDefault(type, PASS_NORMAL);
                    if (pass == PASS_GLINT) {
                        if (glints == null) {
                            glints = new ArrayList<>();
                        }
                        glints.add(type);
                    } else if (pass == PASS_TRANSLUCENT) {
                        if (translucent == null) {
                            translucent = new ArrayList<>();
                        }
                        translucent.add(type);
                    } else {
                        this.endBatch(type);
                    }
                }
                if (translucent != null) {
                    for (RenderType type : translucent) {
                        this.endBatch(type);
                    }
                }
                if (glints != null) {
                    for (RenderType type : glints) {
                        this.endBatch(type);
                    }
                }
            }
            super.endLastBatch();
            trimCache();
        }

        private void trimCache() {
            if (this.startedBuffers.isEmpty() && this.fixedBuffers.size() > MAX_CACHED_BUFFERS) {
                this.fixedBuffers.clear();
                this.passCache.clear();
            }
        }

        private static int classifyPass(RenderType type) {
            if (isGlintType(type)) {
                return PASS_GLINT;
            }
            if (type.toString().toLowerCase(Locale.ROOT).contains("translucent")) {
                return PASS_TRANSLUCENT;
            }
            return PASS_NORMAL;
        }

        private static boolean isGlintType(RenderType type) {
            if (type == RenderType.armorEntityGlint()
                    || type == RenderType.glint()
                    || type == RenderType.glintTranslucent()
                    || type == RenderType.entityGlint()
                    || type == RenderType.entityGlintDirect()
                    || type == RenderType.armorGlint()
                    || type == RenderType.glintDirect()
            ) {
                return true;
            }
            return type.toString().toLowerCase(Locale.ROOT).contains("glint");
        }
    }

    private record Mirror(BlockPos pos, Direction facing, Vec3 center, Vec3 normal, Vec3 right, boolean translucent) {
        /** 放有水盆时，整个脸盆架都在半透明层绘制。 */
        static Mirror of(BlockPos pos, Direction facing, boolean translucent) {
            Vec3 normal = Vec3.atLowerCornerOf(facing.getNormal());
            Vec3 right = Vec3.atLowerCornerOf(facing.getClockWise().getNormal());
            Vec3 center = new Vec3(pos.getX() + 0.5, pos.getY() + (Y0 + Y1) / 2.0, pos.getZ() + 0.5)
                    .subtract(normal.scale(BACK));
            return new Mirror(pos, facing, center, normal, right, translucent);
        }

        /** 正值表示位于镜面前方。 */
        double side(Vec3 point) {
            return point.subtract(center).dot(normal);
        }

        Vec3 corner(double r, double u) {
            return center.add(right.scale(r * HALF_WIDTH)).add(0.0, u * (Y1 - Y0) / 2.0, 0.0);
        }

        AABB box() {
            return new AABB(corner(-1, -1), corner(1, 1)).inflate(0.05);
        }

        List<Seen> entities(ClientLevel level, float cameraFade) {
            AABB area = new AABB(center, center).inflate(FADE_DISTANCE, 4.0, FADE_DISTANCE);
            List<Seen> found = new ArrayList<>();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area,
                    x -> x.isAlive() && side(x.getBoundingBox().getCenter()) > 0.05)) {
                float f = fade(e.getBoundingBox().getCenter().distanceTo(center),
                        CLEAR_DISTANCE, FADE_DISTANCE) * cameraFade;
                if (f > 0.004F) {
                    found.add(new Seen(e, f));
                }
            }
            found.sort(Comparator.comparingDouble(s -> s.entity().distanceToSqr(center)));
            return found.size() > MAX_ENTITIES ? new ArrayList<>(found.subList(0, MAX_ENTITIES)) : found;
        }
    }

    private record Seen(LivingEntity entity, float fade) {
    }
}
