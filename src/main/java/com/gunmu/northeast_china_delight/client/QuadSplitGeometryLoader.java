package com.gunmu.northeast_china_delight.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.ElementsModel;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 运行时 2×2 模型切分加载器（{@code northeast_china_delight:quad_split}）。
 * 资源包内只需维护 1 份完整 {@code [0, 32]} 方块模型，烘焙期按 {@link AbstractQuadBlock.Part}
 * 切分为 4 份标准 {@code [0, 16]} 静态 {@link BakedModel}，保留原版独立光照/AO 与零跨区块裁剪特性。
 */
public final class QuadSplitGeometryLoader implements IGeometryLoader<QuadSplitGeometryLoader.Geometry> {
    public static final QuadSplitGeometryLoader INSTANCE = new QuadSplitGeometryLoader();

    private static final float SPLIT = 16.0F;
    private static final float EPS = 1.0E-5F;

    private static final float[] OFFSET_X = {0.0F, 16.0F, 0.0F, 16.0F};
    private static final float[] OFFSET_Z = {0.0F, 0.0F, 16.0F, 16.0F};

    private QuadSplitGeometryLoader() {
    }

    @Override
    public Geometry read(JsonObject jsonObject, JsonDeserializationContext context) throws JsonParseException {
        if (!jsonObject.has("elements") || !jsonObject.get("elements").isJsonArray()) {
            throw new JsonParseException("quad_split model requires an 'elements' array");
        }
        JsonArray array = GsonHelper.getAsJsonArray(jsonObject, "elements");
        List<BlockElement> elements = new ArrayList<>(array.size());
        for (JsonElement element : array) {
            elements.add(context.deserialize(element, BlockElement.class));
        }
        return new Geometry(elements);
    }

    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        private final List<BlockElement> elements;

        public Geometry(List<BlockElement> elements) {
            this.elements = elements;
        }

        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
                Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState,
                ItemOverrides overrides, ResourceLocation modelLocation) {
            AbstractQuadBlock.Part[] values = AbstractQuadBlock.Part.values();
            BakedModel[] bakedParts = new BakedModel[values.length];
            for (AbstractQuadBlock.Part part : values) {
                int idx = part.ordinal();
                float ox = OFFSET_X[idx];
                float oz = OFFSET_Z[idx];
                List<BlockElement> partElements = new ArrayList<>();
                for (BlockElement el : elements) {
                    BlockElement piece = splitElement(el, ox, oz);
                    if (piece != null) {
                        partElements.add(piece);
                    }
                }
                bakedParts[idx] = new ElementsModel(partElements)
                        .bake(context, baker, spriteGetter, modelState, overrides, modelLocation);
            }
            return new QuadSplitBakedModel(bakedParts);
        }
    }

    @Nullable
    private static BlockElement splitElement(BlockElement el, float ox, float oz) {
        float fx = el.from.x();
        float fy = el.from.y();
        float fz = el.from.z();
        float tx = el.to.x();
        float ty = el.to.y();
        float tz = el.to.z();

        float minX = Math.min(fx, tx);
        float minY = Math.min(fy, ty);
        float minZ = Math.min(fz, tz);
        float maxX = Math.max(fx, tx);
        float maxY = Math.max(fy, ty);
        float maxZ = Math.max(fz, tz);

        BlockElementRotation rotation = el.rotation;
        if (rotation != null && Math.abs(rotation.angle()) > EPS) {
            float cx = 0.5F * (minX + maxX);
            float cz = 0.5F * (minZ + maxZ);
            boolean east = cx >= SPLIT - EPS;
            boolean south = cz >= SPLIT - EPS;
            if ((ox > 0.0F) != east || (oz > 0.0F) != south) {
                return null;
            }
            Vector3f localFrom = new Vector3f(fx - ox, fy, fz - oz);
            Vector3f localTo = new Vector3f(tx - ox, ty, tz - oz);
            // 原版 BlockElementRotation.origin() 在反序列化时已除以 16（方块单位）。
            Vector3f origOrigin = rotation.origin();
            BlockElementRotation localRot = new BlockElementRotation(
                    new Vector3f(origOrigin.x() - ox / 16.0F, origOrigin.y(), origOrigin.z() - oz / 16.0F),
                    rotation.axis(),
                    rotation.angle(),
                    rotation.rescale());
            Map<Direction, BlockElementFace> copiedFaces = new EnumMap<>(Direction.class);
            for (Map.Entry<Direction, BlockElementFace> entry : el.faces.entrySet()) {
                BlockElementFace face = entry.getValue();
                BlockFaceUV uv = face.uv == null ? null
                        : new BlockFaceUV(face.uv.uvs == null ? null : face.uv.uvs.clone(), face.uv.rotation);
                copiedFaces.put(entry.getKey(), new BlockElementFace(
                        face.cullForDirection, face.tintIndex, face.texture, uv, face.getFaceData()));
            }
            return new BlockElement(localFrom, localTo, copiedFaces, localRot, el.shade, el.getFaceData());
        }

        float subMinX = Math.max(minX, ox);
        float subMaxX = Math.min(maxX, ox + SPLIT);
        float subMinZ = Math.max(minZ, oz);
        float subMaxZ = Math.min(maxZ, oz + SPLIT);

        float dx = maxX - minX;
        float dz = maxZ - minZ;

        if (subMaxX < subMinX - EPS || subMaxZ < subMinZ - EPS) {
            return null;
        }
        if (dx > EPS && subMaxX - subMinX <= EPS) {
            return null;
        }
        if (dz > EPS && subMaxZ - subMinZ <= EPS) {
            return null;
        }
        // 贴在接缝平面上的零厚度面片归属西/北侧，避免重复。
        if (dx <= EPS && Math.abs(minX - SPLIT) <= EPS && ox > 0.0F) {
            return null;
        }
        if (dz <= EPS && Math.abs(minZ - SPLIT) <= EPS && oz > 0.0F) {
            return null;
        }

        boolean cutX = minX < SPLIT - EPS && maxX > SPLIT + EPS;
        boolean cutZ = minZ < SPLIT - EPS && maxZ > SPLIT + EPS;
        Direction dropX = cutX ? (ox == 0.0F ? Direction.EAST : Direction.WEST) : null;
        Direction dropZ = cutZ ? (oz == 0.0F ? Direction.SOUTH : Direction.NORTH) : null;

        float[] origLo = {minX, minY, minZ};
        float[] origHi = {maxX, maxY, maxZ};
        float[] subLo = {subMinX, minY, subMinZ};
        float[] subHi = {subMaxX, maxY, subMaxZ};
        float[] localLo = {subMinX - ox, minY, subMinZ - oz};
        float[] localHi = {subMaxX - ox, maxY, subMaxZ - oz};

        Map<Direction, BlockElementFace> newFaces = new EnumMap<>(Direction.class);
        for (Map.Entry<Direction, BlockElementFace> entry : el.faces.entrySet()) {
            Direction dir = entry.getKey();
            if (dir == dropX || dir == dropZ) {
                continue;
            }
            BlockElementFace face = entry.getValue();
            BlockFaceUV newUv = clipFaceUv(dir, face.uv, origLo, origHi, subLo, subHi);
            Direction cull = face.cullForDirection;
            if (cull != null && !isOnBoundary(cull, localLo, localHi)) {
                cull = null;
            }
            newFaces.put(dir, new BlockElementFace(cull, face.tintIndex, face.texture, newUv, face.getFaceData()));
        }

        if (newFaces.isEmpty()) {
            return null;
        }
        return new BlockElement(
                new Vector3f(localLo[0], localLo[1], localLo[2]),
                new Vector3f(localHi[0], localHi[1], localHi[2]),
                newFaces,
                null,
                el.shade,
                el.getFaceData());
    }

    @Nullable
    private static BlockFaceUV clipFaceUv(Direction face, @Nullable BlockFaceUV uv,
            float[] origLo, float[] origHi, float[] subLo, float[] subHi) {
        if (uv == null) {
            return null;
        }
        if (uv.uvs == null) {
            return new BlockFaceUV(null, uv.rotation);
        }
        float[] sRange;
        float[] tRange;
        switch (face) {
            case UP -> {
                sRange = fraction(origLo[0], origHi[0], subLo[0], subHi[0], true);
                tRange = fraction(origLo[2], origHi[2], subLo[2], subHi[2], true);
            }
            case DOWN -> {
                sRange = fraction(origLo[0], origHi[0], subLo[0], subHi[0], true);
                tRange = fraction(origLo[2], origHi[2], subLo[2], subHi[2], false);
            }
            case NORTH -> {
                sRange = fraction(origLo[0], origHi[0], subLo[0], subHi[0], false);
                tRange = fraction(origLo[1], origHi[1], subLo[1], subHi[1], false);
            }
            case SOUTH -> {
                sRange = fraction(origLo[0], origHi[0], subLo[0], subHi[0], true);
                tRange = fraction(origLo[1], origHi[1], subLo[1], subHi[1], false);
            }
            case WEST -> {
                sRange = fraction(origLo[2], origHi[2], subLo[2], subHi[2], true);
                tRange = fraction(origLo[1], origHi[1], subLo[1], subHi[1], false);
            }
            case EAST -> {
                sRange = fraction(origLo[2], origHi[2], subLo[2], subHi[2], false);
                tRange = fraction(origLo[1], origHi[1], subLo[1], subHi[1], false);
            }
            default -> throw new IllegalArgumentException("Unexpected direction: " + face);
        }

        float s0 = sRange[0];
        float s1 = sRange[1];
        float t0 = tRange[0];
        float t1 = tRange[1];

        int rot = ((uv.rotation % 360) + 360) % 360;
        float fu0;
        float fv0;
        float fu1;
        float fv1;
        switch (rot) {
            case 0 -> {
                fu0 = s0;
                fv0 = t0;
                fu1 = s1;
                fv1 = t1;
            }
            case 90 -> {
                fu0 = t0;
                fv0 = 1.0F - s1;
                fu1 = t1;
                fv1 = 1.0F - s0;
            }
            case 180 -> {
                fu0 = 1.0F - s1;
                fv0 = 1.0F - t1;
                fu1 = 1.0F - s0;
                fv1 = 1.0F - t0;
            }
            case 270 -> {
                fu0 = 1.0F - t1;
                fv0 = s0;
                fu1 = 1.0F - t0;
                fv1 = s1;
            }
            default -> {
                fu0 = s0;
                fv0 = t0;
                fu1 = s1;
                fv1 = t1;
            }
        }

        float u1 = uv.uvs[0];
        float v1 = uv.uvs[1];
        float u2 = uv.uvs[2];
        float v2 = uv.uvs[3];
        return new BlockFaceUV(new float[]{
                lerp(u1, u2, fu0),
                lerp(v1, v2, fv0),
                lerp(u1, u2, fu1),
                lerp(v1, v2, fv1)
        }, uv.rotation);
    }

    private static float[] fraction(float origLo, float origHi, float subLo, float subHi, boolean positive) {
        float span = origHi - origLo;
        if (Math.abs(span) <= EPS) {
            return new float[]{0.0F, 1.0F};
        }
        if (positive) {
            return new float[]{(subLo - origLo) / span, (subHi - origLo) / span};
        }
        return new float[]{(origHi - subHi) / span, (origHi - subLo) / span};
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static boolean isOnBoundary(Direction dir, float[] localLo, float[] localHi) {
        return switch (dir) {
            case WEST -> Math.abs(localLo[0]) <= EPS;
            case EAST -> Math.abs(localHi[0] - SPLIT) <= EPS;
            case DOWN -> Math.abs(localLo[1]) <= EPS;
            case UP -> Math.abs(localHi[1] - SPLIT) <= EPS;
            case NORTH -> Math.abs(localLo[2]) <= EPS;
            case SOUTH -> Math.abs(localHi[2] - SPLIT) <= EPS;
        };
    }

    private static final class QuadSplitBakedModel extends BakedModelWrapper<BakedModel> {
        private final BakedModel[] parts;

        QuadSplitBakedModel(BakedModel[] parts) {
            super(parts[AbstractQuadBlock.Part.NW.ordinal()]);
            this.parts = parts;
        }

        private BakedModel forState(@Nullable BlockState state) {
            if (state != null && state.hasProperty(AbstractQuadBlock.PART)) {
                return parts[state.getValue(AbstractQuadBlock.PART).ordinal()];
            }
            return originalModel;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return forState(state).getQuads(state, side, rand);
        }

        @Override
        public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                @NotNull RandomSource rand, @NotNull ModelData extraData, @Nullable RenderType renderType) {
            return forState(state).getQuads(state, side, rand, extraData, renderType);
        }

        @Override
        public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state,
                @NotNull RandomSource rand, @NotNull ModelData data) {
            return forState(state).getRenderTypes(state, rand, data);
        }

        @Override
        public boolean useAmbientOcclusion(BlockState state) {
            return forState(state).useAmbientOcclusion(state);
        }

        @Override
        public boolean useAmbientOcclusion(BlockState state, RenderType renderType) {
            return forState(state).useAmbientOcclusion(state, renderType);
        }
    }
}
