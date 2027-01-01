package com.gunmu.northeast_china_delight.common.worldgen;

import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.AvoidSettings;
import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.FootprintTerrain;
import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.GateSettings;
import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.SoilSettings;
import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.TerrainProbe;
import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.Yard;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.GROUND_LAYER_IN_TEMPLATE;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.YARD_FOOTPRINT_DROP_LIMIT;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.YARD_FOOTPRINT_RISE_LIMIT;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.YARD_RAISE;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.chooseRotation;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.footprintColumnsPass;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.footprintMinX;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.footprintMinZ;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.gateCenterX;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.gateEdgeZ;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.gatePathPasses;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.gateStep;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.isFootprintHeightSuitable;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.isFootprintReliefSuitable;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.isTerrainHeightWithinBounds;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.rectanglesOverlap;
import static com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure.templateOrigin;

record CourtyardPlacement(int minGap, int maxSlope, boolean allowFlip, SoilSettings soil,
                          GateSettings gate, AvoidSettings avoid) {
    private static final int FOOTPRINT_INTERIOR_SAMPLE_STEP = 2;

    Yard tryMakeYard(GenerationContext context, CourtyardTerrainSampler terrain, WorldgenRandom random,
            Map<String, StructureTemplate> sizes, String template, int x, int z,
            Rotation preferred, List<Yard> existingYards) {
        Optional<TerrainProbe> anchor = terrain.probe(x, z);
        if (anchor.isEmpty() || anchor.get().wet()) {
            return null;
        }
        int anchorSurface = anchor.get().groundY() + 1;
        int minY = context.heightAccessor().getMinBuildHeight();
        int maxY = context.heightAccessor().getMaxBuildHeight();
        if (!isTerrainHeightWithinBounds(anchorSurface, minY, maxY)) {
            return null;
        }
        Holder<Biome> biome = context.biomeSource().getNoiseBiome(
                QuartPos.fromBlock(x), QuartPos.fromBlock(anchorSurface), QuartPos.fromBlock(z),
                context.randomState().sampler());
        if (!context.validBiome().test(biome)) {
            return null;
        }
        if (biome.is(BiomeTags.IS_RIVER)
                || biome.is(BiomeTags.IS_OCEAN)) {
            return null;
        }
        StructureTemplate templateSize = sizes.computeIfAbsent(template,
                id -> context.structureTemplateManager().getOrCreate(DdIds.parse(id)));
        Optional<FootprintTerrain> footprint = this.footprintTerrain(terrain, templateSize, x, z);
        if (footprint.isEmpty()) {
            return null;
        }
        int groundY = footprint.get().medianGroundY();
        if (!isFootprintHeightSuitable(groundY, footprint.get().minGroundY(), footprint.get().maxGroundY(),
                Math.min(this.maxSlope, YARD_FOOTPRINT_DROP_LIMIT),
                Math.min(this.maxSlope, YARD_FOOTPRINT_RISE_LIMIT))) {
            return null;
        }
        int surface = groundY + 1;
        if (!isTerrainHeightWithinBounds(surface, minY, maxY)) {
            return null;
        }
        if (this.tooCloseToAvoidedStructures(context, template, x, z)) {
            return null;
        }
        boolean blackSoil = this.soil.chance() > 0.0F && random.nextFloat() < this.soil.chance();
        BlockPos footprintMin = new BlockPos(x,
                surface - GROUND_LAYER_IN_TEMPLATE - 1 + YARD_RAISE, z);
        Rotation rotation = this.pickRotation(terrain, templateSize, footprintMin, surface,
                random, preferred, existingYards, sizes);
        if (rotation == null) {
            return null;
        }
        if (!this.foundationWaterClear(terrain, templateSize, x, z)) {
            return null;
        }
        BlockPos placedPos = templateOrigin(footprintMin, templateSize.getSize().getX(),
                templateSize.getSize().getZ(), rotation);
        return new Yard(template, placedPos, rotation, blackSoil);
    }

    Yard tryMakeSecondYard(GenerationContext context, CourtyardTerrainSampler terrain, WorldgenRandom random,
            Map<String, StructureTemplate> sizes, String template,
            int x, int z, Yard first) {
        Optional<TerrainProbe> anchor = terrain.probe(x, z);
        if (anchor.isEmpty() || anchor.get().wet()) {
            return null;
        }
        StructureTemplate size = sizes.computeIfAbsent(template,
                id -> context.structureTemplateManager().getOrCreate(DdIds.parse(id)));
        Optional<FootprintTerrain> footprint = this.footprintTerrain(terrain, size, x, z);
        if (footprint.isEmpty()
                || !isFootprintReliefSuitable(footprint.get().minGroundY(),
                        footprint.get().maxGroundY(),
                        Math.min(this.maxSlope, NortheastCourtyardStructure.SECOND_YARD_FOOTPRINT_RELIEF_LIMIT))) {
            return null;
        }
        int groundY = footprint.get().medianGroundY();
        int surface = groundY + 1;
        if (!isTerrainHeightWithinBounds(surface,
                context.heightAccessor().getMinBuildHeight(),
                context.heightAccessor().getMaxBuildHeight())) {
            return null;
        }
        boolean blackSoil = this.soil.chance() > 0.0F && random.nextFloat() < this.soil.chance();
        BlockPos footprintMin = new BlockPos(x,
                surface - GROUND_LAYER_IN_TEMPLATE - 1 + YARD_RAISE, z);
        Rotation rotation = this.pickSecondRotation(terrain, size, footprintMin, first, sizes, random, surface);
        if (rotation == null) {
            return null;
        }
        if (!this.foundationWaterClear(terrain, size, x, z)) {
            return null;
        }
        BlockPos placedPos = templateOrigin(footprintMin, size.getSize().getX(), size.getSize().getZ(), rotation);
        return new Yard(template, placedPos, rotation, blackSoil);
    }

    boolean overlaps(Yard candidate, List<Yard> yards, Map<String, StructureTemplate> sizes) {
        StructureTemplate a = sizes.get(candidate.template());
        int aw = a.getSize().getX();
        int ad = a.getSize().getZ();
        int aMinX = footprintMinX(candidate.pos().getX(), aw, candidate.rotation());
        int aMinZ = footprintMinZ(candidate.pos().getZ(), ad, candidate.rotation());
        for (Yard other : yards) {
            StructureTemplate b = sizes.get(other.template());
            int bw = b.getSize().getX();
            int bd = b.getSize().getZ();
            int bMinX = footprintMinX(other.pos().getX(), bw, other.rotation());
            int bMinZ = footprintMinZ(other.pos().getZ(), bd, other.rotation());
            int overlapX = Math.min(aMinX + aw, bMinX + bw) - Math.max(aMinX, bMinX);
            int overlapZ = Math.min(aMinZ + ad, bMinZ + bd) - Math.max(aMinZ, bMinZ);
            if (overlapX > -this.minGap && overlapZ > -this.minGap) {
                return true;
            }
            int otherCenterX = gateCenterX(bMinX, bw);
            int otherEdgeZ = other.rotation() == Rotation.CLOCKWISE_180 ? bMinZ : bMinZ + bd - 1;
            int otherStep = gateStep(other.rotation());
            int apronNearZ = otherEdgeZ + otherStep;
            int apronFarZ = otherEdgeZ + otherStep * YardClearingPiece.GATE_PATH_LENGTH;
            if (rectanglesOverlap(aMinX, aMinZ, aMinX + aw - 1, aMinZ + ad - 1,
                    otherCenterX - YardClearingPiece.GATE_PATH_HALF_WIDTH, Math.min(apronNearZ, apronFarZ),
                    otherCenterX + YardClearingPiece.GATE_PATH_HALF_WIDTH, Math.max(apronNearZ, apronFarZ))) {
                return true;
            }
        }
        return false;
    }

    /** 主门向只作偏好，门前受阻时允许反向。 */
    private Rotation pickRotation(CourtyardTerrainSampler terrain, StructureTemplate template,
            BlockPos footprintMin, int surface, WorldgenRandom random, Rotation preferred,
            List<Yard> existingYards, Map<String, StructureTemplate> sizes) {
        int sizeX = template.getSize().getX();
        int sizeZ = template.getSize().getZ();
        boolean noneGateOk = this.gatePathOk(terrain, template, footprintMin, Rotation.NONE, surface, true);
        boolean noneFrontageClear = !this.gateApronBlocked(footprintMin, sizeX, sizeZ,
                Rotation.NONE, existingYards, sizes);
        if (!this.allowFlip) {
            return noneGateOk && noneFrontageClear ? Rotation.NONE : null;
        }
        boolean flippedGateOk = this.gatePathOk(terrain, template, footprintMin, Rotation.CLOCKWISE_180,
                surface, true);
        boolean flippedFrontageClear = !this.gateApronBlocked(footprintMin, sizeX, sizeZ,
                Rotation.CLOCKWISE_180, existingYards, sizes);
        return chooseRotation(preferred, noneGateOk, flippedGateOk,
                noneFrontageClear, flippedFrontageClear, random.nextFloat());
    }

    private Rotation pickSecondRotation(CourtyardTerrainSampler terrain, StructureTemplate template,
            BlockPos footprintMin, Yard first, Map<String, StructureTemplate> sizes,
            WorldgenRandom random, int surface) {
        int sizeX = template.getSize().getX();
        int sizeZ = template.getSize().getZ();
        boolean noneGateOk = this.gatePathOk(terrain, template, footprintMin, Rotation.NONE, surface, false);
        boolean noneFrontageClear = !this.gateApronBlocked(footprintMin, sizeX, sizeZ,
                Rotation.NONE, List.of(first), sizes);
        if (!this.allowFlip) {
            return noneGateOk && noneFrontageClear ? Rotation.NONE : null;
        }
        boolean flippedGateOk = this.gatePathOk(terrain, template, footprintMin, Rotation.CLOCKWISE_180,
                surface, false);
        boolean flippedFrontageClear = !this.gateApronBlocked(footprintMin, sizeX, sizeZ,
                Rotation.CLOCKWISE_180, List.of(first), sizes);
        return chooseRotation(first.rotation(), noneGateOk, flippedGateOk,
                noneFrontageClear, flippedFrontageClear, random.nextFloat());
    }

    private boolean gateApronBlocked(BlockPos footprintMin, int sizeX, int sizeZ, Rotation rotation,
            List<Yard> yards, Map<String, StructureTemplate> sizes) {
        if (yards.isEmpty()) {
            return false;
        }
        int centerX = gateCenterX(footprintMin, sizeX);
        int edgeZ = gateEdgeZ(footprintMin, sizeZ, rotation);
        int step = gateStep(rotation);
        int apronMinX = centerX - YardClearingPiece.GATE_PATH_HALF_WIDTH;
        int apronMaxX = centerX + YardClearingPiece.GATE_PATH_HALF_WIDTH;
        int apronNearZ = edgeZ + step;
        int apronFarZ = edgeZ + step * YardClearingPiece.GATE_PATH_LENGTH;
        int apronMinZ = Math.min(apronNearZ, apronFarZ);
        int apronMaxZ = Math.max(apronNearZ, apronFarZ);
        for (Yard yard : yards) {
            StructureTemplate other = sizes.get(yard.template());
            if (other == null) {
                continue;
            }
            int otherSizeX = other.getSize().getX();
            int otherSizeZ = other.getSize().getZ();
            int otherMinX = footprintMinX(yard.pos().getX(), otherSizeX, yard.rotation());
            int otherMinZ = footprintMinZ(yard.pos().getZ(), otherSizeZ, yard.rotation());
            if (rectanglesOverlap(apronMinX, apronMinZ, apronMaxX, apronMaxZ,
                    otherMinX, otherMinZ, otherMinX + otherSizeX - 1, otherMinZ + otherSizeZ - 1)) {
                return true;
            }
        }
        return false;
    }

    /** 仅填地通道需要逐格查水，gate_check_depth 只扩展通行高度检查。 */
    private boolean gatePathOk(CourtyardTerrainSampler terrain, StructureTemplate template, BlockPos footprintMin,
            Rotation rotation, int yardSurface, boolean checkHeight) {
        if (!this.gate.checkFront()) {
            return true;
        }
        int sizeX = template.getSize().getX();
        int sizeZ = template.getSize().getZ();
        boolean waterClear = gatePathPasses(footprintMin.getX(), footprintMin.getZ(), sizeX, sizeZ,
                gateStep(rotation),
                (x, z) -> {
                    Optional<TerrainProbe> probe = terrain.probe(x, z);
                    return dryGround(probe);
                }, YardClearingPiece.GATE_PATH_LENGTH);
        if (!waterClear || !checkHeight) {
            return waterClear;
        }
        if (this.gate.checkDepth() <= 0) {
            return true;
        }
        int heightDepth = Math.max(YardClearingPiece.GATE_PATH_LENGTH, this.gate.checkDepth());
        int halfWidth = Math.max(0, (this.gate.checkWidth() - 1) / 2);
        return gatePathPasses(footprintMin.getX(), footprintMin.getZ(), sizeX, sizeZ, gateStep(rotation),
                (x, z) -> {
                    Optional<TerrainProbe> probe = terrain.probe(x, z);
                    return dryGround(probe)
                            && Math.abs(probe.get().groundY() + 1 - yardSurface) <= this.gate.maxSlope();
                }, heightDepth, halfWidth, halfWidth);
    }

    private Optional<FootprintTerrain> footprintTerrain(CourtyardTerrainSampler terrain, StructureTemplate template,
            int x, int z) {
        int sizeX = template.getSize().getX();
        int sizeZ = template.getSize().getZ();
        int margin = YardClearingPiece.FOUNDATION_MARGIN;
        int minDx = -margin;
        int maxDx = sizeX - 1 + margin;
        int minDz = -margin;
        int maxDz = sizeZ - 1 + margin;
        int[] heights = new int[(maxDx - minDx + 1) * (maxDz - minDz + 1)];
        int count = 0;
        for (int dx = minDx; dx <= maxDx; dx++) {
            boolean borderX = dx == minDx || dx == maxDx;
            for (int dz = minDz; dz <= maxDz; dz++) {
                boolean borderZ = dz == minDz || dz == maxDz;
                if (!borderX && !borderZ
                        && (dx % FOOTPRINT_INTERIOR_SAMPLE_STEP != 0
                        || dz % FOOTPRINT_INTERIOR_SAMPLE_STEP != 0)) {
                    continue;
                }
                Optional<TerrainProbe> probe = terrain.probe(x + dx, z + dz);
                if (!dryGround(probe)) {
                    return Optional.empty();
                }
                heights[count++] = probe.get().groundY();
            }
        }
        if (count == 0) {
            return Optional.empty();
        }
        Arrays.sort(heights, 0, count);
        return Optional.of(new FootprintTerrain(heights[0], heights[count - 1], heights[count / 2]));
    }

    /** 填地范围必须逐格无水；内部采样只用于高度，不能拿来代替临水判定。 */
    private boolean foundationWaterClear(CourtyardTerrainSampler terrain, StructureTemplate template, int x, int z) {
        return footprintColumnsPass(template.getSize().getX(), template.getSize().getZ(),
                YardClearingPiece.FOUNDATION_MARGIN,
                (dx, dz) -> dryGround(terrain.probe(x + dx, z + dz)));
    }

    private static boolean dryGround(Optional<TerrainProbe> probe) {
        return probe.isPresent() && !probe.get().wet();
    }

    private boolean tooCloseToAvoidedStructures(GenerationContext context, String template, int x, int z) {
        if (this.avoid.margin() <= 0 || this.avoid.structures().isEmpty()) {
            return false;
        }
        Registry<StructureSet> sets;
        try {
            sets = context.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        } catch (Exception e) {
            return false;
        }
        StructureTemplate t = context.structureTemplateManager().getOrCreate(DdIds.parse(template));
        int sizeX = t.getSize().getX();
        int sizeZ = t.getSize().getZ();
        int minX = x - this.avoid.margin();
        int maxX = x + sizeX - 1 + this.avoid.margin();
        int minZ = z - this.avoid.margin();
        int maxZ = z + sizeZ - 1 + this.avoid.margin();
        long seed = context.seed();
        for (String id : this.avoid.structures()) {
            ResourceLocation key = ResourceLocation.tryParse(id);
            if (key == null) {
                continue;
            }
            Optional<Holder.Reference<StructureSet>> holder =
                    sets.getHolder(ResourceKey.create(Registries.STRUCTURE_SET, key));
            if (holder.isEmpty()
                    || !(holder.get().value().placement() instanceof RandomSpreadStructurePlacement spread)) {
                continue;
            }
            int spacing = Math.max(1, spread.spacing());
            int minRegionX = Math.floorDiv(minX >> 4, spacing) - 1;
            int maxRegionX = Math.floorDiv(maxX >> 4, spacing) + 1;
            int minRegionZ = Math.floorDiv(minZ >> 4, spacing) - 1;
            int maxRegionZ = Math.floorDiv(maxZ >> 4, spacing) + 1;
            for (int regionX = minRegionX; regionX <= maxRegionX; regionX++) {
                for (int regionZ = minRegionZ; regionZ <= maxRegionZ; regionZ++) {
                    ChunkPos candidate = spread.getPotentialStructureChunk(seed, regionX * spacing, regionZ * spacing);
                    int centerX = candidate.getMinBlockX() + 8;
                    int centerZ = candidate.getMinBlockZ() + 8;
                    if (centerX < minX || centerX > maxX || centerZ < minZ || centerZ > maxZ) {
                        continue;
                    }
                    if (this.avoidedStructureCouldGenerate(context, holder.get().value(), centerX, centerZ)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean avoidedStructureCouldGenerate(GenerationContext context, StructureSet set, int blockX, int blockZ) {
        int surface = context.chunkGenerator().getBaseHeight(blockX, blockZ, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        Holder<Biome> biomeHere = context.biomeSource().getNoiseBiome(
                QuartPos.fromBlock(blockX), QuartPos.fromBlock(surface), QuartPos.fromBlock(blockZ),
                context.randomState().sampler());
        for (StructureSet.StructureSelectionEntry entry : set.structures()) {
            if (entry.structure().value().biomes().contains(biomeHere)) {
                return true;
            }
        }
        return false;
    }
}
