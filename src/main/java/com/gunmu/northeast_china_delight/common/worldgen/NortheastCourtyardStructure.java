package com.gunmu.northeast_china_delight.common.worldgen;

import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;

/** 院群至少需要两座不同模板的院子，找不到第二座时放弃整簇。 */
public class NortheastCourtyardStructure extends Structure {
    public static final List<String> DEFAULT_TEMPLATES = List.of(
            "northeast_china_delight:northeast_yard_garden",
            "northeast_china_delight:northeast_yard_compound",
            "northeast_china_delight:northeast_yard_livestock",
            "northeast_china_delight:northeast_yard_tiled_house",
            "northeast_china_delight:northeast_yard_long_house",
            "northeast_china_delight:northeast_yard_brick_green_roof",
            "northeast_china_delight:northeast_yard_manchu_thatch",
            "northeast_china_delight:northeast_yard_korean"
    );

    public static final List<String> DEFAULT_AVOID_STRUCTURES = List.of(
            "minecraft:village_plains",
            "minecraft:village_desert",
            "minecraft:village_savanna",
            "minecraft:village_snowy",
            "minecraft:village_taiga"
    );

    public static final int TEMPLATE_BASE_Y = 4;
    public static final int GROUND_LAYER_IN_TEMPLATE = TEMPLATE_BASE_Y;
    public static final int YARD_RAISE = 1;
    public static final int LATERAL_JITTER = 6;
    public static final int MAX_GATE_SLOPE = 4;
    private static final float CLUSTER_FACING_CHANCE = 0.8F;
    public static final float BLACK_SOIL_DENSITY = 0.12F;
    public static final float BIOME_SOIL_DENSITY = 0.25F;

    public static final float WALK_CHANCE_STEP = 0.15F;
    public static final float WALK_CHANCE_MIN = 0.20F;
    public static final int SECOND_YARD_DISTANCE_SAMPLES = 8;
    public static final int YARD_FOOTPRINT_DROP_LIMIT = 3;
    public static final int YARD_FOOTPRINT_RISE_LIMIT = 3;
    public static final int SECOND_YARD_FOOTPRINT_RELIEF_LIMIT = 6;
    private static final int MAX_CANDIDATE_ATTEMPTS = 5;
    private static final int LOCAL_CANDIDATE_RADIUS_CHUNKS = 3;

    private static final List<Direction> HORIZONTALS =
            List.of(Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH);
    private static final int[][] SECOND_YARD_STEPS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    public static final MapCodec<NortheastCourtyardStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i),
            Codec.STRING.listOf().optionalFieldOf("templates", DEFAULT_TEMPLATES).forGetter(s -> s.templates),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("origin_chance", 0.85F).forGetter(s -> s.originChance),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("walk_chance", 0.80F).forGetter(s -> s.walkChance),
            Codec.intRange(1, 256).optionalFieldOf("step_min", 20).forGetter(s -> s.stepMin),
            Codec.intRange(1, 256).optionalFieldOf("step_max", 50).forGetter(s -> s.stepMax),
            Codec.INT.optionalFieldOf("max_houses", Integer.MAX_VALUE).forGetter(s -> s.maxHouses),
            Codec.intRange(-8, 64).optionalFieldOf("min_gap", 1).forGetter(s -> s.placement.minGap()),
            Codec.intRange(0, 32).optionalFieldOf("max_slope", 6).forGetter(s -> s.placement.maxSlope()),
            Codec.BOOL.optionalFieldOf("allow_flip", true).forGetter(s -> s.placement.allowFlip()),
            SoilSettings.CODEC.forGetter(s -> s.placement.soil()),
            Codec.STRING.optionalFieldOf("step_measure", "gap").forGetter(s -> s.stepMeasure),
            Codec.intRange(0, 32).optionalFieldOf("lateral_jitter", LATERAL_JITTER).forGetter(s -> s.lateralJitter),
            ClearSettings.CODEC.optionalFieldOf("clear", new ClearSettings(20, 30))
                    .forGetter(s -> s.clear),
            GateSettings.CODEC.forGetter(s -> s.placement.gate()),
            AvoidSettings.CODEC.optionalFieldOf("avoid", AvoidSettings.DEFAULT)
                    .forGetter(s -> s.placement.avoid())
    ).apply(i, NortheastCourtyardStructure::new));

    private final List<String> templates;
    private final float originChance;
    private final float walkChance;
    private final int stepMin;
    private final int stepMax;
    private final int maxHouses;
    private final String stepMeasure;
    private final int lateralJitter;
    private final ClearSettings clear;
    private final CourtyardPlacement placement;

    public NortheastCourtyardStructure(StructureSettings settings, List<String> templates, float originChance,
            float walkChance, int stepMin, int stepMax, int maxHouses, int minGap,
            int maxSlope, boolean allowFlip, SoilSettings soil,
            String stepMeasure, int lateralJitter, ClearSettings clear,
            GateSettings gate, AvoidSettings avoid) {
        super(settings);
        this.templates = templates.isEmpty() ? DEFAULT_TEMPLATES : templates;
        this.originChance = originChance;
        this.walkChance = walkChance;
        this.stepMin = Math.min(stepMin, stepMax);
        this.stepMax = Math.max(stepMin, stepMax);
        this.maxHouses = maxHouses;
        this.stepMeasure = "center".equalsIgnoreCase(stepMeasure) ? "center" : "gap";
        this.lateralJitter = lateralJitter;
        this.clear = clear;
        this.placement = new CourtyardPlacement(minGap, maxSlope, allowFlip, soil, gate, avoid);
    }

    public static int gapStepOrigin(int currentMin, int currentSize,
            int nextSize, int step, int distance, int lateral) {
        if (step > 0) {
            return currentMin + currentSize + distance;
        }
        if (step < 0) {
            return currentMin - nextSize - distance;
        }
        return currentMin + lateral;
    }

    public static List<String> secondTemplatePool(List<String> templates, String firstTemplate) {
        return templates.stream()
                .filter(template -> !template.equals(firstTemplate))
                .distinct()
                .toList();
    }

    public static boolean isTerrainHeightWithinBounds(int surface, int minY, int maxY) {
        return surface >= minY + 12 && surface <= maxY - 32;
    }

    public static String pickTemplate(WorldgenRandom random, List<String> templates) {
        return templates.get(random.nextInt(templates.size()));
    }

    public static float walkChanceFor(int placedCount, float baseChance) {
        float chance = baseChance - WALK_CHANCE_STEP * Math.max(0, placedCount - 1);
        return Math.max(WALK_CHANCE_MIN, chance);
    }

    public static Rotation chooseRotation(Rotation preferred, boolean noneGateOk, boolean flippedGateOk,
            boolean noneFrontageClear, boolean flippedFrontageClear, float roll) {
        boolean noneUsable = noneGateOk && noneFrontageClear;
        boolean flippedUsable = flippedGateOk && flippedFrontageClear;
        if (!noneUsable && !flippedUsable) {
            return null;
        }
        if (noneUsable != flippedUsable) {
            return noneUsable ? Rotation.NONE : Rotation.CLOCKWISE_180;
        }
        if (preferred == Rotation.CLOCKWISE_180) {
            return roll < CLUSTER_FACING_CHANCE ? Rotation.CLOCKWISE_180 : Rotation.NONE;
        }
        if (preferred == Rotation.NONE) {
            return roll < CLUSTER_FACING_CHANCE ? Rotation.NONE : Rotation.CLOCKWISE_180;
        }
        return roll < 0.5F ? Rotation.NONE : Rotation.CLOCKWISE_180;
    }

    /** 选区统一使用院子包围盒最小角；180 度模板原点在包围盒的对角。 */
    public static BlockPos templateOrigin(BlockPos footprintMin, int sizeX, int sizeZ, Rotation rotation) {
        return rotation == Rotation.CLOCKWISE_180
                ? footprintMin.offset(sizeX - 1, 0, sizeZ - 1)
                : footprintMin;
    }

    public static int gateCenterX(BlockPos footprintMin, int sizeX) {
        return gateCenterX(footprintMin.getX(), sizeX);
    }

    public static int gateCenterX(int minX, int sizeX) {
        return minX + sizeX / 2;
    }

    public static int gateEdgeZ(BlockPos footprintMin, int sizeZ, Rotation rotation) {
        return rotation == Rotation.CLOCKWISE_180
                ? footprintMin.getZ()
                : footprintMin.getZ() + sizeZ - 1;
    }

    public static int gateStep(Rotation rotation) {
        return rotation == Rotation.CLOCKWISE_180 ? -1 : 1;
    }

    static boolean rectanglesOverlap(int aMinX, int aMinZ, int aMaxX, int aMaxZ,
            int bMinX, int bMinZ, int bMaxX, int bMaxZ) {
        return aMinX <= bMaxX && aMaxX >= bMinX && aMinZ <= bMaxZ && aMaxZ >= bMinZ;
    }

    public static boolean gatePathPasses(int minX, int minZ, int sizeX, int sizeZ, int gateDir,
            BiPredicate<Integer, Integer> passable, int depth) {
        return gatePathPasses(minX, minZ, sizeX, sizeZ, gateDir, passable, depth,
                YardClearingPiece.GATE_PATH_HALF_WIDTH, 0);
    }

    public static boolean gatePathPasses(int minX, int minZ, int sizeX, int sizeZ, int gateDir,
            BiPredicate<Integer, Integer> passable, int depth,
            int nearHalfWidth, int farHalfWidth) {
        int centerX = gateCenterX(minX, sizeX);
        int edgeZ = gateDir > 0 ? minZ + sizeZ - 1 : minZ;
        for (int dz = 1; dz <= depth; dz++) {
            int z = edgeZ + gateDir * dz;
            int halfWidth = dz <= YardClearingPiece.GATE_PATH_LENGTH ? nearHalfWidth : farHalfWidth;
            for (int dx = -halfWidth; dx <= halfWidth; dx++) {
                if (!passable.test(centerX + dx, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean footprintColumnsPass(int sizeX, int sizeZ, int margin,
            BiPredicate<Integer, Integer> passable) {
        int min = -margin;
        int maxX = sizeX - 1 + margin;
        int maxZ = sizeZ - 1 + margin;
        for (int dx = min; dx <= maxX; dx++) {
            for (int dz = min; dz <= maxZ; dz++) {
                if (!passable.test(dx, dz)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isFootprintHeightSuitable(int referenceY, int minGroundY, int maxGroundY,
            int dropLimit, int riseLimit) {
        return minGroundY >= referenceY - dropLimit && maxGroundY <= referenceY + riseLimit;
    }

    public static boolean isFootprintReliefSuitable(int minGroundY, int maxGroundY, int reliefLimit) {
        return maxGroundY >= minGroundY && maxGroundY - minGroundY <= reliefLimit;
    }

    public static Optional<TerrainProbe> inspectTerrainColumn(BlockColumn column, int minY, int maxY) {
        return CourtyardTerrainSampler.inspectTerrainColumn(column, minY, maxY);
    }

    public static int footprintMinX(int originX, int sizeX, Rotation rotation) {
        return rotation == Rotation.CLOCKWISE_180 ? originX - sizeX + 1 : originX;
    }

    public static int footprintMinZ(int originZ, int sizeZ, Rotation rotation) {
        return rotation == Rotation.CLOCKWISE_180 ? originZ - sizeZ + 1 : originZ;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        WorldgenRandom random = context.random();
        if (random.nextFloat() > this.originChance) {
            return Optional.empty();
        }
        int baseX = context.chunkPos().getMinBlockX();
        int baseZ = context.chunkPos().getMinBlockZ();
        CourtyardTerrainSampler terrain = new CourtyardTerrainSampler(context);
        List<Yard> yards = List.of();
        for (int attempt = 0; attempt < MAX_CANDIDATE_ATTEMPTS && yards.isEmpty(); attempt++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            if (attempt > 0) {
                x += (random.nextInt(LOCAL_CANDIDATE_RADIUS_CHUNKS * 2 + 1)
                        - LOCAL_CANDIDATE_RADIUS_CHUNKS) * 16;
                z += (random.nextInt(LOCAL_CANDIDATE_RADIUS_CHUNKS * 2 + 1)
                        - LOCAL_CANDIDATE_RADIUS_CHUNKS) * 16;
            }
            yards = this.growCluster(context, terrain, random, x, z);
        }
        if (yards.isEmpty()) {
            return Optional.empty();
        }
        List<Yard> generatedYards = yards;
        BlockPos origin = yards.get(0).pos();
        return Optional.of(new GenerationStub(origin, builder -> {
            int[] excludedBoxes = new int[generatedYards.size() * 4];
            for (int index = 0; index < generatedYards.size(); index++) {
                Yard yard = generatedYards.get(index);
                StructureTemplate template = context.structureTemplateManager()
                        .getOrCreate(DdIds.parse(yard.template()));
                int sizeX = template.getSize().getX();
                int sizeZ = template.getSize().getZ();
                int minX = footprintMinX(yard.pos().getX(), sizeX, yard.rotation());
                int minZ = footprintMinZ(yard.pos().getZ(), sizeZ, yard.rotation());
                int base = index * 4;
                excludedBoxes[base] = minX;
                excludedBoxes[base + 1] = minZ;
                excludedBoxes[base + 2] = minX + sizeX - 1;
                excludedBoxes[base + 3] = minZ + sizeZ - 1;
            }
            for (Yard yard : generatedYards) {
                if (clear.radius() <= 0 && clear.above() <= 0) {
                    break;
                }
                StructureTemplate template = context.structureTemplateManager()
                        .getOrCreate(DdIds.parse(yard.template()));
                int sizeX = template.getSize().getX();
                int sizeZ = template.getSize().getZ();
                BlockPos clearingOrigin = new BlockPos(
                        footprintMinX(yard.pos().getX(), sizeX, yard.rotation()),
                        yard.pos().getY(),
                        footprintMinZ(yard.pos().getZ(), sizeZ, yard.rotation()));
                builder.addPiece(new YardClearingPiece(clearingOrigin,
                        sizeX, sizeZ,
                        yard.pos().getY() + GROUND_LAYER_IN_TEMPLATE,
                        clear.radius(), clear.above(),
                        yard.rotation() == Rotation.CLOCKWISE_180 ? -1 : 1));
            }
            for (Yard yard : generatedYards) {
                StructureTemplate yardTemplate = context.structureTemplateManager()
                        .getOrCreate(DdIds.parse(yard.template()));
                builder.addPiece(new CourtyardPiece(context.structureTemplateManager(),
                        yard.template(), yard.pos(), yard.rotation()));
                if (yard.blackSoil() && placement.soil().radius() > 0) {
                    int sizeX = yardTemplate.getSize().getX();
                    int sizeZ = yardTemplate.getSize().getZ();
                    BlockPos center = new BlockPos(
                            footprintMinX(yard.pos().getX(), sizeX, yard.rotation()) + sizeX / 2,
                            yard.pos().getY(),
                            footprintMinZ(yard.pos().getZ(), sizeZ, yard.rotation()) + sizeZ / 2);
                    if (placement.soil().density() > 0.0F) {
                        builder.addPiece(new BlackSoilPiece(center, placement.soil().radius(),
                                placement.soil().density(), excludedBoxes));
                    }
                    builder.addPiece(new BiomeRichSoilPiece(center, placement.soil().radius() * 4,
                            BIOME_SOIL_DENSITY, excludedBoxes));
                }
            }
        }));
    }

    @Override
    public StructureType<?> type() {
        return ModWorldGen.COURTYARD_TYPE.get();
    }

    private List<Yard> growCluster(GenerationContext context, CourtyardTerrainSampler terrain, WorldgenRandom random,
            int startX, int startZ) {
        if (this.maxHouses < 2) {
            return List.of();
        }
        List<Yard> yards = new ArrayList<>();
        Map<String, StructureTemplate> sizes = new HashMap<>();
        Yard first = placement.tryMakeYard(context, terrain, random, sizes,
                this.pickTemplate(random), startX, startZ, null, List.of());
        if (first == null) {
            return List.of();
        }
        yards.add(first);
        Rotation preferred = first.rotation();
        Yard second = this.makeSecondYard(context, terrain, random, sizes, first);
        if (second == null) {
            return List.of();
        }
        yards.add(second);
        ArrayDeque<Yard> queue = new ArrayDeque<>();
        queue.add(first);
        queue.add(second);

        while (!queue.isEmpty()) {
            Yard current = queue.poll();
            for (Direction direction : HORIZONTALS) {
                if (yards.size() >= this.maxHouses) {
                    return yards;
                }
                if (random.nextFloat() >= this.walkChanceFor(yards)) {
                    continue;
                }
                int distance = this.stepMin + random.nextInt(this.stepMax - this.stepMin + 1);
                String template = this.pickTemplate(random);
                StructureTemplate currentSize = sizes.computeIfAbsent(current.template(),
                        id -> context.structureTemplateManager().getOrCreate(DdIds.parse(id)));
                StructureTemplate nextSize = sizes.computeIfAbsent(template,
                        id -> context.structureTemplateManager().getOrCreate(DdIds.parse(id)));
                int lateral = this.lateralJitter > 0
                        ? random.nextInt(this.lateralJitter * 2 + 1) - this.lateralJitter : 0;
                int[] next = this.stepPosition(current, currentSize, nextSize,
                        direction.getStepX(), direction.getStepZ(), distance, lateral);
                Yard candidate = placement.tryMakeYard(context, terrain, random, sizes, template,
                        next[0], next[1], preferred, yards);
                if (candidate == null || placement.overlaps(candidate, yards, sizes)) {
                    continue;
                }
                yards.add(candidate);
                queue.add(candidate);
            }
        }
        return yards;
    }

    /** 第二座是成群的必要条件，跳过游走概率判定。 */
    private Yard makeSecondYard(GenerationContext context, CourtyardTerrainSampler terrain, WorldgenRandom random,
            Map<String, StructureTemplate> sizes, Yard first) {
        List<String> alternatives = secondTemplatePool(this.templates, first.template());
        if (alternatives.isEmpty()) {
            return null;
        }
        List<String> candidates = new ArrayList<>(alternatives);
        for (int index = candidates.size() - 1; index > 0; index--) {
            int swap = random.nextInt(index + 1);
            String template = candidates.get(index);
            candidates.set(index, candidates.get(swap));
            candidates.set(swap, template);
        }
        StructureTemplate firstSize = sizes.computeIfAbsent(first.template(),
                id -> context.structureTemplateManager().getOrCreate(DdIds.parse(id)));
        int startDirection = random.nextInt(SECOND_YARD_STEPS.length);
        int distanceSpan = this.stepMax - this.stepMin;
        for (String template : candidates) {
            StructureTemplate secondSize = sizes.computeIfAbsent(template,
                    id -> context.structureTemplateManager().getOrCreate(DdIds.parse(id)));
            for (int directionIndex = 0; directionIndex < SECOND_YARD_STEPS.length; directionIndex++) {
                int[] step = SECOND_YARD_STEPS[(startDirection + directionIndex) % SECOND_YARD_STEPS.length];
                for (int sample = 0; sample < SECOND_YARD_DISTANCE_SAMPLES; sample++) {
                    int distance = this.stepMin + (SECOND_YARD_DISTANCE_SAMPLES == 1 ? 0
                            : Math.round((float) distanceSpan * sample / (SECOND_YARD_DISTANCE_SAMPLES - 1)));
                    int lateral = (step[0] == 0 || step[1] == 0) && this.lateralJitter > 0
                            ? random.nextInt(this.lateralJitter * 2 + 1) - this.lateralJitter : 0;
                    int[] next = this.stepPosition(first, firstSize, secondSize,
                            step[0], step[1], distance, lateral);
                    Yard candidate = placement.tryMakeSecondYard(context, terrain, random, sizes, template,
                            next[0], next[1], first);
                    if (candidate != null && !placement.overlaps(candidate, List.of(first), sizes)) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    private int[] stepPosition(Yard current, StructureTemplate currentSize, StructureTemplate nextSize,
            int stepX, int stepZ, int distance, int lateral) {
        if ("center".equals(this.stepMeasure)) {
            int currentCenterX = footprintMinX(current.pos().getX(),
                    currentSize.getSize().getX(), current.rotation()) + currentSize.getSize().getX() / 2;
            int currentCenterZ = footprintMinZ(current.pos().getZ(),
                    currentSize.getSize().getZ(), current.rotation()) + currentSize.getSize().getZ() / 2;
            int nextCenterX = currentCenterX + stepX * distance + (stepX == 0 ? lateral : 0);
            int nextCenterZ = currentCenterZ + stepZ * distance + (stepZ == 0 ? lateral : 0);
            return new int[]{
                    nextCenterX - nextSize.getSize().getX() / 2,
                    nextCenterZ - nextSize.getSize().getZ() / 2
            };
        }
        int currentMinX = footprintMinX(current.pos().getX(), currentSize.getSize().getX(), current.rotation());
        int currentMinZ = footprintMinZ(current.pos().getZ(), currentSize.getSize().getZ(), current.rotation());
        int x = gapStepOrigin(currentMinX, currentSize.getSize().getX(), nextSize.getSize().getX(),
                stepX, distance, lateral);
        int z = gapStepOrigin(currentMinZ, currentSize.getSize().getZ(), nextSize.getSize().getZ(),
                stepZ, distance, lateral);
        return new int[]{x, z};
    }

    private String pickTemplate(WorldgenRandom random) {
        return pickTemplate(random, this.templates);
    }

    private float walkChanceFor(List<Yard> placed) {
        return walkChanceFor(placed.size(), this.walkChance);
    }

    public record ClearSettings(int radius, int above) {
        public static final Codec<ClearSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(0, 64).optionalFieldOf("radius", 20).forGetter(ClearSettings::radius),
                Codec.intRange(4, 96).optionalFieldOf("above", 30).forGetter(ClearSettings::above)
        ).apply(i, ClearSettings::new));
    }

    public record SoilSettings(float chance, int radius, float density) {
        public static final MapCodec<SoilSettings> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("black_soil_chance", 0.35F)
                        .forGetter(SoilSettings::chance),
                Codec.intRange(0, 64).optionalFieldOf("black_soil_radius", 18).forGetter(SoilSettings::radius),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("black_soil_density", BLACK_SOIL_DENSITY)
                        .forGetter(SoilSettings::density)
        ).apply(i, SoilSettings::new));
    }

    public record GateSettings(boolean checkFront, int checkDepth, int checkWidth, int maxSlope) {
        public static final MapCodec<GateSettings> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.BOOL.optionalFieldOf("check_gate_front", true).forGetter(GateSettings::checkFront),
                Codec.intRange(0, 48).optionalFieldOf("gate_check_depth", 12).forGetter(GateSettings::checkDepth),
                Codec.intRange(1, 64).optionalFieldOf("gate_check_width",
                        YardClearingPiece.GATE_PATH_HALF_WIDTH * 2 + 1).forGetter(GateSettings::checkWidth),
                Codec.intRange(0, 32).optionalFieldOf("max_gate_slope", MAX_GATE_SLOPE)
                        .forGetter(GateSettings::maxSlope)
        ).apply(i, GateSettings::new));
    }

    public record AvoidSettings(List<String> structures, int margin) {
        public static final Codec<AvoidSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.listOf().optionalFieldOf("structures", DEFAULT_AVOID_STRUCTURES)
                        .forGetter(AvoidSettings::structures),
                Codec.intRange(0, 256).optionalFieldOf("margin", 64).forGetter(AvoidSettings::margin)
        ).apply(i, AvoidSettings::new));

        public static final AvoidSettings DEFAULT = new AvoidSettings(DEFAULT_AVOID_STRUCTURES, 64);
    }

    public record Yard(String template, BlockPos pos, Rotation rotation, boolean blackSoil) {
    }

    public record TerrainProbe(int groundY, boolean wet) {
    }

    record FootprintTerrain(int minGroundY, int maxGroundY, int medianGroundY) {
    }
}
