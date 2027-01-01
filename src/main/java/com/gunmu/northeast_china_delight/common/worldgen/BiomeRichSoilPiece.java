package com.gunmu.northeast_china_delight.common.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;

public final class BiomeRichSoilPiece extends YardSoilPiece {
    private static final double NOISE_CELL = 12.0;

    public BiomeRichSoilPiece(BlockPos center, int radius, float density, int[] excludedBoxes) {
        super(ModWorldGen.BIOME_RICH_SOIL_PIECE.get(), center, radius, density, excludedBoxes);
    }

    public BiomeRichSoilPiece(BlockPos center, int radius, float density) {
        this(center, radius, density, new int[0]);
    }

    public BiomeRichSoilPiece(CompoundTag tag) {
        super(ModWorldGen.BIOME_RICH_SOIL_PIECE.get(), tag);
    }

    @Override
    protected boolean select(int x, int z, long seed, RandomSource random) {
        return valueNoise(x, z, seed) >= 1.0 - density;
    }

    private static double valueNoise(int x, int z, long seed) {
        double fx = x / NOISE_CELL;
        double fz = z / NOISE_CELL;
        int x0 = (int) Math.floor(fx);
        int z0 = (int) Math.floor(fz);
        double tx = smoothstep(fx - x0);
        double tz = smoothstep(fz - z0);
        double v00 = hash(x0, z0, seed);
        double v10 = hash(x0 + 1, z0, seed);
        double v01 = hash(x0, z0 + 1, seed);
        double v11 = hash(x0 + 1, z0 + 1, seed);
        return lerp(lerp(v00, v10, tx), lerp(v01, v11, tx), tz);
    }

    private static double hash(int x, int z, long seed) {
        int seedMix = (int) (seed ^ (seed >>> 32));
        int h = x * 0x27d4eb2d ^ z * 0x165667b1 ^ seedMix * 0x9e3779b9;
        h = (h ^ (h >>> 15)) * 0x85ebca6b;
        h ^= h >>> 13;
        h *= 0xc2b2ae35;
        h ^= h >>> 16;
        return (h & 0x7FFFFFFF) / (double) 0x7FFFFFFF;
    }

    private static double smoothstep(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

}
