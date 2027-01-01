package com.gunmu.northeast_china_delight.common.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;

public final class BlackSoilPiece extends YardSoilPiece {
    public BlackSoilPiece(BlockPos center, int radius, float density, int[] excludedBoxes) {
        super(ModWorldGen.BLACK_SOIL_PIECE.get(), center, radius, density, excludedBoxes);
    }

    public BlackSoilPiece(BlockPos center, int radius, float density) {
        this(center, radius, density, new int[0]);
    }

    public BlackSoilPiece(CompoundTag tag) {
        super(ModWorldGen.BLACK_SOIL_PIECE.get(), tag);
    }

    @Override
    protected boolean select(int x, int z, long seed, RandomSource random) {
        return random.nextFloat() < density;
    }
}
