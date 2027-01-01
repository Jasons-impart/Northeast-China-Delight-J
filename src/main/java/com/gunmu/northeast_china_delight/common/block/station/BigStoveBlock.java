package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.base.QuadProxyBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import vectorwing.farmersdelight.common.registry.ModDamageTypes;

import java.util.List;
import java.util.Locale;

public final class BigStoveBlock extends AbstractQuadBlock implements EntityBlock {
    public static final EnumProperty<Pot> POT = EnumProperty.create("pot", Pot.class);
    private static final VoxelShape[][][] SHAPES = buildShapes();

    public BigStoveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POT, Pot.NONE));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    private static VoxelShape shapeFor(BlockState state) {
        return SHAPES[state.getValue(FACING).get2DDataValue()][state.getValue(PART).ordinal()][state.getValue(POT).ordinal()];
    }

    private static VoxelShape[][][] buildShapes() {
        double[][][] stoveBoxes = {
                // NW
                {{0, 0, 0, 16, 3, 16}, {0, 3, 0, 4, 16, 16}, {4, 3, 0, 16, 16, 4}},
                // NE
                {{0, 0, 0, 16, 3, 16}, {12, 3, 0, 16, 16, 16}, {0, 3, 0, 12, 16, 4}},
                // SW
                {{0, 0, 0, 16, 3, 16}, {0, 3, 0, 4, 16, 16}, {4, 3, 12, 16, 16, 16}},
                // SE
                {{0, 0, 0, 16, 3, 16}, {12, 3, 0, 16, 16, 16}, {0, 3, 12, 12, 16, 16}}
        };
        double[][][] potBoxes = {
                // NW
                {{5, 8, 5, 16, 10, 16}, {5, 10, 5, 16, 16, 6}, {5, 10, 6, 6, 16, 16},
                        {3, 16, 3, 16, 17, 6}, {3, 16, 6, 6, 17, 16}},
                // NE
                {{0, 8, 5, 11, 10, 16}, {0, 10, 5, 11, 16, 6}, {10, 10, 6, 11, 16, 16},
                        {0, 16, 3, 13, 17, 6}, {10, 16, 6, 13, 17, 16}},
                // SW
                {{5, 8, 0, 16, 10, 11}, {5, 10, 10, 16, 16, 11}, {5, 10, 0, 6, 16, 10},
                        {3, 16, 10, 16, 17, 13}, {3, 16, 0, 6, 17, 10}},
                // SE
                {{0, 8, 0, 11, 10, 11}, {0, 10, 10, 11, 16, 11}, {10, 10, 0, 11, 16, 10},
                        {0, 16, 10, 13, 17, 13}, {10, 16, 0, 13, 17, 10}}
        };
        double[][][] lidBoxes = {
                // NW
                {{4, 17, 4, 16, 19, 16}},
                // NE
                {{0, 17, 4, 12, 19, 16}},
                // SW
                {{4, 17, 0, 16, 19, 12}},
                // SE
                {{0, 17, 0, 12, 19, 12}}
        };
        VoxelShape[][][] result = new VoxelShape[4][Part.values().length][Pot.values().length];
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            int f = facing.get2DDataValue();
            int steps = switch (facing) {
                case EAST -> 1;
                case SOUTH -> 2;
                case WEST -> 3;
                default -> 0;
            };
            for (Part part : Part.values()) {
                int p = part.ordinal();
                VoxelShape stove = unionRotated(stoveBoxes[p], steps);
                VoxelShape pot = Shapes.or(stove, unionRotated(potBoxes[p], steps));
                VoxelShape lid = Shapes.or(pot, unionRotated(lidBoxes[p], steps));
                result[f][p][Pot.NONE.ordinal()] = stove.optimize();
                result[f][p][Pot.POT.ordinal()] = pot.optimize();
                result[f][p][Pot.LID.ordinal()] = lid.optimize();
            }
        }
        return result;
    }

    private static VoxelShape unionRotated(double[][] boxes, int clockwiseSteps) {
        VoxelShape shape = Shapes.empty();
        for (double[] b : boxes) {
            double x1 = b[0];
            double y1 = b[1];
            double z1 = b[2];
            double x2 = b[3];
            double y2 = b[4];
            double z2 = b[5];
            for (int i = 0; i < clockwiseSteps; i++) {
                double nx1 = 16.0 - z2;
                double nz1 = x1;
                double nx2 = 16.0 - z1;
                double nz2 = x2;
                x1 = nx1;
                z1 = nz1;
                x2 = nx2;
                z2 = nz2;
            }
            shape = Shapes.or(shape, Block.box(x1, y1, z1, x2, y2, z2));
        }
        return shape;
    }

    public static void update(Level level, BlockPos root, BlockState state, Pot pot) {
        var facing = state.getValue(FACING);
        for (Part part : Part.values()) {
            BlockPos at = root.offset(part.getOffset(facing));
            BlockState cell = level.getBlockState(at);
            if (cell.is(state.getBlock()) && cell.getValue(PART) == part && cell.getValue(FACING) == facing) {
                BlockState next = cell.setValue(POT, pot);
                level.setBlockAndUpdate(at, next);
                if (level instanceof ServerLevel serverLevel) {
                    ClientboundBlockUpdatePacket packet = new ClientboundBlockUpdatePacket(at, next);
                    for (ServerPlayer watcher : serverLevel.getChunkSource().chunkMap.getPlayers(new ChunkPos(at), false)) {
                        watcher.connection.send(packet);
                    }
                }
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == Part.NW
                ? new BigPotBlockEntity(pos, state)
                : new QuadProxyBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
            BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.BIG_POT.get() || state.getValue(PART) != Part.NW) {
            return null;
        }
        return (world, pos, block, entity) -> ((BigPotBlockEntity) entity).tick();
    }

    @Override
    protected InteractionResult useController(BlockState state, Level level, BlockPos root,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            Pot current = state.getValue(POT);
            if (current == Pot.NONE) {
                return player.getItemInHand(hand).is(ModItems.BIG_IRON_POT.get())
                        ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(root) instanceof BigPotBlockEntity pot)) {
            return InteractionResult.PASS;
        }
        if (pot.interactInWorld(player, hand)) {
            return InteractionResult.CONSUME;
        }
        if (pot.isInstalled() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.awardRecipes(List.copyOf(serverPlayer.serverLevel().getRecipeManager()
                    .getAllRecipesFor(StationRecipes.BIG_POT.get())));
            NetworkHooks.openScreen(serverPlayer, pot, root);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || entity.fireImmune() || !(entity instanceof LivingEntity living)) {
            return;
        }
        Pot pot = state.getValue(POT);
        if (pot == Pot.NONE) {
            if (!EnchantmentHelper.hasFrostWalker(living)) {
                entity.setSecondsOnFire(3);
                entity.hurt(level.damageSources().inFire(), 1.0F);
            }
        } else if (pot == Pot.POT && !entity.isSteppingCarefully() && !EnchantmentHelper.hasFrostWalker(living)
                && !hasPotFluid(level, pos, state)) {
            entity.hurt(ModDamageTypes.getSimpleDamageSource(level, ModDamageTypes.STOVE_BURN), 1.0F);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && state.getValue(POT) == Pot.POT
                && !entity.isSteppingCarefully() && !entity.fireImmune()
                && entity instanceof LivingEntity living && !EnchantmentHelper.hasFrostWalker(living)
                && !hasPotFluid(level, pos, state)) {
            entity.hurt(ModDamageTypes.getSimpleDamageSource(level, ModDamageTypes.STOVE_BURN), 1.0F);
        }
        super.stepOn(level, pos, state, entity);
    }

    private static boolean hasPotFluid(Level level, BlockPos pos, BlockState state) {
        BlockPos root = getControllerPos(pos, state);
        return level.getBlockEntity(root) instanceof BigPotBlockEntity pot && !pot.getFluid().isEmpty();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(PART) != Part.NW) {
            return;
        }
        Direction facing = state.getValue(FACING);
        BlockPos se = Part.SE.getOffset(facing);
        double cx = pos.getX() + 0.5 + se.getX() * 0.5;
        double cz = pos.getZ() + 0.5 + se.getZ() * 0.5;

        // 填火灶口粒子（对齐农夫乐事炉灶：SMOKE + FLAME）
        Direction side = facing.getClockWise();
        double lateral = (random.nextDouble() - 0.5) * 0.44;
        double fx = cx + facing.getStepX() * 1.02 + side.getStepX() * lateral;
        double fy = pos.getY() + 0.22 + random.nextDouble() * 0.36;
        double fz = cz + facing.getStepZ() * 1.02 + side.getStepZ() * lateral;
        level.addParticle(ParticleTypes.SMOKE, fx, fy, fz, 0.0, 0.0, 0.0);
        level.addParticle(ParticleTypes.FLAME, fx, fy, fz, 0.0, 0.0, 0.0);

        if (state.getValue(POT) == Pot.NONE || !(level.getBlockEntity(pos) instanceof BigPotBlockEntity pot)) {
            return;
        }
        double cy = pos.getY() + 1.05;
        if (pot.isCooking()) {
            if (state.getValue(POT) == Pot.POT && !pot.getFluid().isEmpty()) {
                int count = 2 + random.nextInt(2);
                for (int i = 0; i < count; i++) {
                    double ox = (random.nextDouble() - 0.5) * 0.84;
                    double oz = (random.nextDouble() - 0.5) * 0.84;
                    level.addParticle(ModParticles.POT_BUBBLE.get(), cx + ox, cy, cz + oz, 0.0, 0.0, 0.0);
                }
            }
            double sx = cx + (random.nextDouble() - 0.5) * 0.6;
            double sz = cz + (random.nextDouble() - 0.5) * 0.6;
            double vy = 0.03 + random.nextDouble() * 0.02;
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, sx, cy + 0.05, sz, 0.0, vy, 0.0);
        } else if (random.nextInt(2) == 0) {
            double sx = cx + (random.nextDouble() - 0.5) * 0.5;
            double sz = cz + (random.nextDouble() - 0.5) * 0.5;
            level.addParticle(ParticleTypes.SMOKE, sx, cy + 0.05, sz, 0.0, 0.02, 0.0);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !next.is(this) && level.getBlockEntity(pos) instanceof BigPotBlockEntity pot) {
            pot.dropContents();
        }
        super.onRemove(state, level, pos, next, moving);
    }

    public enum Pot implements StringRepresentable {
        NONE, POT, LID;
        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
