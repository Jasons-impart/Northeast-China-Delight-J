package com.gunmu.northeast_china_delight.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 微移布边的一个顶点，让平面光照采样桌布所在格，避免不透光的邻块使布边发黑。 */
public class TableclothSkirtModel extends BakedModelWrapper<BakedModel> {
    private static final float NUDGE = 1.0E-4F;
    private static final float BELOW = -1.0E-4F;

    private final Map<BakedQuad, BakedQuad> nudged = new ConcurrentHashMap<>();

    public TableclothSkirtModel(BakedModel original) {
        super(original);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return nudge(super.getQuads(state, side, rand));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
            ModelData extraData, @Nullable RenderType renderType) {
        return nudge(super.getQuads(state, side, rand, extraData, renderType));
    }

    private List<BakedQuad> nudge(List<BakedQuad> quads) {
        List<BakedQuad> out = null;
        for (int i = 0; i < quads.size(); i++) {
            BakedQuad quad = quads.get(i);
            BakedQuad moved = nudged.computeIfAbsent(quad, TableclothSkirtModel::nudgeQuad);
            if (moved != quad) {
                if (out == null) {
                    out = new ArrayList<>(quads);
                }
                out.set(i, moved);
            }
        }
        return out == null ? quads : out;
    }

    private static BakedQuad nudgeQuad(BakedQuad quad) {
        int[] vertices = quad.getVertices();
        int stride = vertices.length / 4;
        boolean below = false;
        for (int i = 0; i < 4; i++) {
            if (Float.intBitsToFloat(vertices[i * stride + 1]) < BELOW) {
                below = true;
                break;
            }
        }
        if (!below) {
            return quad;
        }
        int[] copy = vertices.clone();
        // 顶点前三个分量按 XYZ 排列，正好对应轴的序号。
        int axis = quad.getDirection().getAxis().ordinal();
        copy[axis] = Float.floatToRawIntBits(Float.intBitsToFloat(copy[axis]) + NUDGE);
        return new BakedQuad(copy, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
    }
}
