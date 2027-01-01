package com.gunmu.northeast_china_delight.common.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** 模板中的空气不会清除已有树木，须在放置院子前清场以保留模板自带的树。 */
public class YardClearingPiece extends StructurePiece {
    public static final int FOUNDATION_DEPTH = 32;
    public static final int FOUNDATION_MARGIN = 1;
    public static final int TREE_DFS_MARGIN = 16;
    public static final int GATE_PATH_LENGTH = 8;
    public static final int GATE_PATH_HALF_WIDTH = 5;

    private static final Direction[] TREE_NEIGHBORS = {
            Direction.DOWN, Direction.UP, Direction.NORTH,
            Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private final int groundY;
    private final int radius;
    private final int clearAbove;
    private final int yardMinX;
    private final int yardMaxX;
    private final int yardMinZ;
    private final int yardMaxZ;
    private final int gateDir;
    /** 缓存跨区块的树块和未加载的边界，供相邻区块继续清理。 */
    private final Set<BlockPos> pendingTreeBlocks = new HashSet<>();

    public YardClearingPiece(BlockPos yardOrigin, int sizeX, int sizeZ, int groundY,
            int radius, int clearAbove, int gateDir) {
        super(ModWorldGen.CLEARING_PIECE.get(), 0,
                new BoundingBox(
                        yardOrigin.getX() - radius - TREE_DFS_MARGIN,
                        yardOrigin.getY() - 8,
                        yardOrigin.getZ() - radius - TREE_DFS_MARGIN,
                        yardOrigin.getX() + sizeX - 1 + radius + TREE_DFS_MARGIN,
                        groundY + clearAbove,
                        yardOrigin.getZ() + sizeZ - 1 + radius + TREE_DFS_MARGIN));
        this.boundingBox = new DetectionFreeBoundingBox(this.boundingBox);
        this.groundY = groundY;
        this.radius = radius;
        this.clearAbove = clearAbove;
        this.yardMinX = yardOrigin.getX();
        this.yardMaxX = yardOrigin.getX() + sizeX - 1;
        this.yardMinZ = yardOrigin.getZ();
        this.yardMaxZ = yardOrigin.getZ() + sizeZ - 1;
        this.gateDir = gateDir >= 0 ? 1 : -1;
    }

    public YardClearingPiece(CompoundTag tag) {
        super(ModWorldGen.CLEARING_PIECE.get(), tag);
        this.boundingBox = new DetectionFreeBoundingBox(this.boundingBox);
        this.groundY = tag.getInt("GroundY");
        this.radius = tag.getInt("Radius");
        this.clearAbove = tag.getInt("ClearAbove");
        this.yardMinX = tag.getInt("YardMinX");
        this.yardMaxX = tag.getInt("YardMaxX");
        this.yardMinZ = tag.getInt("YardMinZ");
        this.yardMaxZ = tag.getInt("YardMaxZ");
        this.gateDir = tag.getInt("GateDir") >= 0 ? 1 : -1;
        for (long packed : tag.getLongArray("PendingTreeBlocks")) {
            this.pendingTreeBlocks.add(BlockPos.of(packed));
        }
    }

    public static Set<BlockPos> collectTreeBlocks(BlockGetter level, BoundingBox seedBox,
            BoundingBox traversalBox) {
        return collectTreeBlocks(level, seedBox, traversalBox, Set.of(), null);
    }

    public static Set<BlockPos> collectTreeBlocks(BlockGetter level, BoundingBox seedBox,
            BoundingBox traversalBox, Collection<BlockPos> extraSeeds,
            @Nullable Set<BlockPos> unloadedFrontier) {
        Set<BlockPos> visited = new HashSet<>();
        Set<BlockPos> treeBlocks = new HashSet<>();
        ArrayDeque<BlockPos> stack = new ArrayDeque<>();
        for (int x = seedBox.minX(); x <= seedBox.maxX(); x++) {
            for (int z = seedBox.minZ(); z <= seedBox.maxZ(); z++) {
                if (!isChunkAvailable(level, x, z)) {
                    continue;
                }
                for (int y = seedBox.minY(); y <= seedBox.maxY(); y++) {
                    BlockPos seed = new BlockPos(x, y, z);
                    if (level.getBlockState(seed).is(BlockTags.LEAVES)
                            && visited.add(seed)) {
                        stack.addLast(seed);
                    }
                }
            }
        }
        for (BlockPos extra : extraSeeds) {
            if (!traversalBox.isInside(extra)) {
                continue;
            }
            if (!isChunkAvailable(level, extra.getX(), extra.getZ())) {
                if (unloadedFrontier != null) {
                    unloadedFrontier.add(extra);
                }
                continue;
            }
            if (isTreeBlock(level.getBlockState(extra)) && visited.add(extra)) {
                stack.addLast(extra);
            }
        }
        while (!stack.isEmpty()) {
            BlockPos current = stack.removeLast();
            BlockState state = level.getBlockState(current);
            if (!isTreeBlock(state)) {
                continue;
            }
            treeBlocks.add(current);
            for (Direction direction : TREE_NEIGHBORS) {
                BlockPos next = current.relative(direction);
                if (!traversalBox.isInside(next) || visited.contains(next)) {
                    continue;
                }
                if (!isChunkAvailable(level, next.getX(), next.getZ())) {
                    if (unloadedFrontier != null) {
                        unloadedFrontier.add(next);
                    }
                    continue;
                }
                BlockState nextState = level.getBlockState(next);
                if (isTreeBlock(nextState)) {
                    visited.add(next);
                    stack.addLast(next);
                }
            }
        }
        return treeBlocks;
    }

    public static void clearTreeBlocks(WorldGenLevel level, Set<BlockPos> treeBlocks, BoundingBox box) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos treeBlock : treeBlocks) {
            if (box.isInside(treeBlock)) {
                level.setBlock(treeBlock, air, 2);
            }
        }
    }

    public static boolean shouldFillFoundation(BlockState state) {
        return state.getFluidState().isEmpty() && !isIce(state)
                && (state.isAir() || isVegetation(state));
    }

    public static boolean isVegetation(BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.FLOWERS) || state.is(BlockTags.SMALL_FLOWERS)
                || state.is(BlockTags.TALL_FLOWERS) || state.is(BlockTags.CROPS)) {
            return true;
        }
        Block block = state.getBlock();
        return
                block == Blocks.GRASS
                || block == Blocks.TALL_GRASS
                || block == Blocks.FERN
                || block == Blocks.LARGE_FERN
                || block == Blocks.DEAD_BUSH
                || block == Blocks.CACTUS
                || block == Blocks.BAMBOO
                || block == Blocks.VINE
                || block == Blocks.BROWN_MUSHROOM
                || block == Blocks.RED_MUSHROOM
                || block == Blocks.SWEET_BERRY_BUSH
                || block == Blocks.AZALEA
                || block == Blocks.FLOWERING_AZALEA
                || block == Blocks.LILY_PAD
                || block == Blocks.SUGAR_CANE
                || block == Blocks.PUMPKIN
                || block == Blocks.MELON
                || block == Blocks.CHORUS_FLOWER;
    }

    static boolean isNonTreeVegetation(BlockState state) {
        return !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS) && isVegetation(state);
    }

    @Override
    protected synchronized void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("GroundY", this.groundY);
        tag.putInt("Radius", this.radius);
        tag.putInt("ClearAbove", this.clearAbove);
        tag.putInt("YardMinX", this.yardMinX);
        tag.putInt("YardMaxX", this.yardMaxX);
        tag.putInt("YardMinZ", this.yardMinZ);
        tag.putInt("YardMaxZ", this.yardMaxZ);
        tag.putInt("GateDir", this.gateDir);
        if (!this.pendingTreeBlocks.isEmpty()) {
            long[] packed = new long[this.pendingTreeBlocks.size()];
            int i = 0;
            for (BlockPos p : this.pendingTreeBlocks) {
                packed[i++] = p.asLong();
            }
            tag.putLongArray("PendingTreeBlocks", packed);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
        int minX = Math.max(box.minX(), this.boundingBox.minX());
        int maxX = Math.min(box.maxX(), this.boundingBox.maxX());
        int minZ = Math.max(box.minZ(), this.boundingBox.minZ());
        int maxZ = Math.min(box.maxZ(), this.boundingBox.maxZ());
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        int yardTop = Math.min(maxY, this.groundY + this.clearAbove);
        // 同一个结构片段可由多个区块并发处理。读取边界、清树与交接必须和存档互斥。
        synchronized (this) {
            Set<BlockPos> unloadedFrontier = new HashSet<>();
            Set<BlockPos> treeBlocks = collectTreeBlocks(level, this.treeSeedBox(maxY),
                    this.treeTraversalBox(minY, maxY), this.pendingTreeBlocks, unloadedFrontier);
            clearTreeBlocks(level, treeBlocks, box);
            this.pendingTreeBlocks.clear();
            for (BlockPos treeBlock : treeBlocks) {
                if (!box.isInside(treeBlock)) {
                    this.pendingTreeBlocks.add(treeBlock);
                }
            }
            for (BlockPos frontier : unloadedFrontier) {
                if (!box.isInside(frontier)) {
                    this.pendingTreeBlocks.add(frontier);
                }
            }
        }
        int gateCenterX = this.yardMinX + (this.yardMaxX - this.yardMinX + 1) / 2;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean inClearRadius = x >= this.yardMinX - this.radius
                        && x <= this.yardMaxX + this.radius
                        && z >= this.yardMinZ - this.radius
                        && z <= this.yardMaxZ + this.radius;
                if (inClearRadius) {
                    int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                    int yFrom = Math.max(minY, Math.min(surface, this.groundY) - 1);
                    for (int y = yFrom; y <= yardTop; y++) {
                        cursor.set(x, y, z);
                        BlockState state = level.getBlockState(cursor);
                        if (state.isAir()) {
                            continue;
                        }
                        if (isNonTreeVegetation(state)) {
                            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
                boolean inYard = x >= this.yardMinX - FOUNDATION_MARGIN
                        && x <= this.yardMaxX + FOUNDATION_MARGIN
                        && z >= this.yardMinZ - FOUNDATION_MARGIN
                        && z <= this.yardMaxZ + FOUNDATION_MARGIN;
                boolean inGatePath = x >= gateCenterX - GATE_PATH_HALF_WIDTH
                        && x <= gateCenterX + GATE_PATH_HALF_WIDTH
                        && (this.gateDir > 0
                        ? (z >= this.yardMaxZ && z <= this.yardMaxZ + GATE_PATH_LENGTH)
                        : (z <= this.yardMinZ && z >= this.yardMinZ - GATE_PATH_LENGTH));
                if (inYard || inGatePath) {
                    int top = inYard ? this.groundY
                            : Math.max(this.groundY - 4, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z));
                    int from = Math.max(level.getMinBuildHeight(), top - FOUNDATION_DEPTH);
                    // 模板自带地面层，地基只填到它的下一格。
                    int fillTo = inYard ? this.groundY - 1 : top - 1;
                    for (int y = from; y <= fillTo; y++) {
                        cursor.set(x, y, z);
                        BlockState here = level.getBlockState(cursor);
                        if (shouldFillFoundation(here)) {
                            level.setBlock(cursor, Blocks.DIRT.defaultBlockState(), 2);
                        }
                    }
                    int coverTop = Math.min(yardTop, this.groundY + 4);
                    for (int y = this.groundY + 1; y <= coverTop; y++) {
                        cursor.set(x, y, z);
                        BlockState cover = level.getBlockState(cursor);
                        if (cover.is(Blocks.SNOW) || cover.is(Blocks.SNOW_BLOCK) || isIce(cover)
                                || isNonTreeVegetation(cover)) {
                            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
    }

    private BoundingBox treeSeedBox(int maxY) {
        return new BoundingBox(
                this.yardMinX - this.radius,
                Math.min(maxY, this.groundY),
                this.yardMinZ - this.radius,
                this.yardMaxX + this.radius,
                Math.min(maxY, this.groundY + this.clearAbove),
                this.yardMaxZ + this.radius);
    }

    private BoundingBox treeTraversalBox(int minY, int maxY) {
        return new BoundingBox(
                this.boundingBox.minX(),
                Math.max(minY, this.boundingBox.minY()),
                this.boundingBox.minZ(),
                this.boundingBox.maxX(),
                Math.min(maxY, this.boundingBox.maxY()),
                this.boundingBox.maxZ());
    }

    private static boolean isChunkAvailable(BlockGetter level, int x, int z) {
        return !(level instanceof LevelReader reader) || reader.hasChunk(x >> 4, z >> 4);
    }

    private static boolean isTreeBlock(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS);
    }

    private static boolean isIce(BlockState state) {
        return state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE) || state.is(Blocks.FROSTED_ICE);
    }

    static final class DetectionFreeBoundingBox extends BoundingBox {
        DetectionFreeBoundingBox(BoundingBox src) {
            super(src.minX(), src.minY(), src.minZ(), src.maxX(), src.maxY(), src.maxZ());
        }

        @Override
        public boolean isInside(Vec3i v) {
            return false;
        }

        @Override
        public boolean isInside(int x, int y, int z) {
            return false;
        }
    }
}
