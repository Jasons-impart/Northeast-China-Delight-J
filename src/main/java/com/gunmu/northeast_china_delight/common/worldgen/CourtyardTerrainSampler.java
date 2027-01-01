package com.gunmu.northeast_china_delight.common.worldgen;

import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.TerrainProbe;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** 按区块复用 NoiseChunk 取样，避免逐列重建同一片地形。 */
final class CourtyardTerrainSampler {
    private final GenerationContext context;
    private final NoiseBasedChunkGenerator noiseGenerator;
    private final NoiseGeneratorSettings generatorSettings;
    private final NoiseSettings noiseSettings;
    private final Aquifer.FluidPicker fluidPicker;
    private final Map<Long, TerrainProbe[]> chunks = new HashMap<>();
    private final int minY;
    private final int maxY;

    CourtyardTerrainSampler(GenerationContext context) {
        this.context = context;
        this.noiseGenerator = context.chunkGenerator() instanceof NoiseBasedChunkGenerator noise
                ? noise : null;
        this.generatorSettings = this.noiseGenerator == null ? null
                : this.noiseGenerator.generatorSettings().value();
        this.noiseSettings = this.generatorSettings == null ? null
                : this.generatorSettings.noiseSettings().clampToHeightAccessor(context.heightAccessor());
        this.fluidPicker = this.generatorSettings == null ? null : createFluidPicker(this.generatorSettings);
        this.minY = context.heightAccessor().getMinBuildHeight();
        this.maxY = context.heightAccessor().getMaxBuildHeight() - 1;
    }

    Optional<TerrainProbe> probe(int x, int z) {
        if (this.noiseGenerator == null) {
            BlockColumn column = this.context.chunkGenerator().getBaseColumn(x, z,
                    this.context.heightAccessor(), this.context.randomState());
            if (column == null) {
                return Optional.empty();
            }
            return inspectTerrainColumn(column, this.minY, this.maxY);
        }
        TerrainProbe[] chunk = this.chunks.computeIfAbsent(
                ChunkPos.asLong(x >> 4, z >> 4),
                key -> this.sampleChunk(x >> 4, z >> 4));
        return Optional.ofNullable(chunk[((x & 15) << 4) | (z & 15)]);
    }

    static Optional<TerrainProbe> inspectTerrainColumn(BlockColumn column, int minY, int maxY) {
        for (int y = maxY; y >= minY; y--) {
            BlockState state = column.getBlock(y);
            if (isFluidOrIce(state)) {
                return Optional.of(new TerrainProbe(y, true));
            }
            if (state.isAir() || isTerrainDecoration(state)) {
                continue;
            }
            return Optional.of(new TerrainProbe(y, false));
        }
        return Optional.empty();
    }

    private TerrainProbe[] sampleChunk(int chunkX, int chunkZ) {
        TerrainProbe[] probes = new TerrainProbe[256];
        int cellWidth = this.noiseSettings.getCellWidth();
        int cellHeight = this.noiseSettings.getCellHeight();
        int cells = 16 / cellWidth;
        int minCellY = Math.floorDiv(this.noiseSettings.minY(), cellHeight);
        int cellCountY = Math.floorDiv(this.noiseSettings.height(), cellHeight);
        int chunkMinX = chunkX << 4;
        int chunkMinZ = chunkZ << 4;
        TerrainNoiseChunk chunk = new TerrainNoiseChunk(cells, this.context.randomState(),
                chunkMinX, chunkMinZ, this.noiseSettings, this.generatorSettings, this.fluidPicker);
        BlockState defaultBlock = this.generatorSettings.defaultBlock();

        chunk.initializeForFirstCellX();
        for (int cellX = 0; cellX < cells; cellX++) {
            chunk.advanceCellX(cellX);
            for (int cellZ = 0; cellZ < cells; cellZ++) {
                for (int cellY = cellCountY - 1; cellY >= 0; cellY--) {
                    chunk.selectCellYZ(cellY, cellZ);
                    for (int subY = cellHeight - 1; subY >= 0; subY--) {
                        int worldY = (minCellY + cellY) * cellHeight + subY;
                        chunk.updateForY(worldY, (double) subY / cellHeight);
                        for (int subX = 0; subX < cellWidth; subX++) {
                            int localX = cellX * cellWidth + subX;
                            int worldX = chunkMinX + localX;
                            chunk.updateForX(worldX, (double) subX / cellWidth);
                            for (int subZ = 0; subZ < cellWidth; subZ++) {
                                int localZ = cellZ * cellWidth + subZ;
                                int index = (localX << 4) | localZ;
                                if (probes[index] != null) {
                                    continue;
                                }
                                int worldZ = chunkMinZ + localZ;
                                chunk.updateForZ(worldZ, (double) subZ / cellWidth);
                                BlockState state = chunk.currentState();
                                if (state == null) {
                                    state = defaultBlock;
                                }
                                if (isFluidOrIce(state)) {
                                    probes[index] = new TerrainProbe(worldY, true);
                                } else if (!state.isAir() && !isTerrainDecoration(state)) {
                                    probes[index] = new TerrainProbe(worldY, false);
                                }
                            }
                        }
                    }
                }
            }
            chunk.swapSlices();
        }
        chunk.stopInterpolation();
        return probes;
    }

    private static Aquifer.FluidPicker createFluidPicker(NoiseGeneratorSettings settings) {
        Aquifer.FluidStatus lava = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        Aquifer.FluidStatus fluid = new Aquifer.FluidStatus(settings.seaLevel(), settings.defaultFluid());
        return (x, y, z) -> y < Math.min(-54, settings.seaLevel()) ? lava : fluid;
    }

    private static boolean isFluidOrIce(BlockState state) {
        return !state.getFluidState().isEmpty()
                || state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE) || state.is(Blocks.FROSTED_ICE);
    }

    private static boolean isTerrainDecoration(BlockState state) {
        return state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.POWDER_SNOW) || YardClearingPiece.isVegetation(state);
    }

    private static final class TerrainNoiseChunk extends NoiseChunk {
        private TerrainNoiseChunk(int cellCountXZ, RandomState random, int firstNoiseX, int firstNoiseZ,
                NoiseSettings noiseSettings, NoiseGeneratorSettings generatorSettings,
                Aquifer.FluidPicker fluidPicker) {
            super(cellCountXZ, random, firstNoiseX, firstNoiseZ, noiseSettings, NoBeardifier.INSTANCE,
                    generatorSettings, fluidPicker, Blender.empty());
        }

        private BlockState currentState() {
            return this.getInterpolatedState();
        }
    }

    private enum NoBeardifier implements DensityFunctions.BeardifierOrMarker {
        INSTANCE;
        @Override
        public double compute(DensityFunction.FunctionContext context) {
            return 0.0;
        }

        @Override
        public void fillArray(double[] values, DensityFunction.ContextProvider provider) {
            Arrays.fill(values, 0.0);
        }

        @Override
        public double minValue() {
            return 0.0;
        }

        @Override
        public double maxValue() {
            return 0.0;
        }
    }
}
