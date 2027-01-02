package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.common.block.decor.FacingDecorBlock;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.registry.ModDamageTypes;
import vectorwing.farmersdelight.common.registry.ModSounds;

import java.util.Map;

public final class GrillStoveBlock extends StationBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<GrillShape> SHAPE = EnumProperty.create("shape", GrillShape.class);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    // 基准朝向 NORTH：长轴 X 占满 0..16，短轴 Z 居中 3..13（外宽 10 px / 内口 8 px），高 0..14。
    private static final Map<Direction, VoxelShape> SHAPES =
            FacingDecorBlock.rotatedShapes(0, 0, 3, 16, 14, 13);

    public enum GrillShape implements StringRepresentable {
        SINGLE("single"),
        LEFT("left"),
        MIDDLE("middle"),
        RIGHT("right");

        private final String name;

        GrillShape(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public GrillStoveBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, GrillShape.SINGLE)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE, POWERED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean powered = level.hasNeighborSignal(pos);
        return defaultBlockState()
                .setValue(FACING, facing)
                .setValue(SHAPE, computeShape(level, pos, facing))
                .setValue(POWERED, powered);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction facing = state.getValue(FACING);
        if (direction == leftDirection(facing) || direction == rightDirection(facing)) {
            return state.setValue(SHAPE, computeShape(level, pos, facing));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
            BlockPos neighborPos, boolean isMoving) {
        if (level.isClientSide) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        boolean wasPowered = state.getValue(POWERED);
        if (powered != wasPowered) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (powered && level.getBlockEntity(pos) instanceof GrillStoveBlockEntity be) {
                be.flipAll();
            }
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        burnIfHot(level, entity);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.getY() >= pos.getY() + 0.5) {
            burnIfHot(level, entity);
        }
        super.entityInside(state, level, pos, entity);
    }

    private static void burnIfHot(Level level, Entity entity) {
        if (!level.isClientSide && !entity.isSteppingCarefully() && !entity.fireImmune()
                && entity instanceof LivingEntity living && !EnchantmentHelper.hasFrostWalker(living)) {
            entity.hurt(ModDamageTypes.getSimpleDamageSource(level, ModDamageTypes.STOVE_BURN), 1.0F);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.68;
        double cz = pos.getZ() + 0.5;
        if (random.nextDouble() < 0.1) {
            level.playLocalSound(cx, pos.getY() + 0.6, cz,
                    ModSounds.BLOCK_STOVE_CRACKLE.get(), SoundSource.BLOCKS, 0.35F, 1.0F, false);
        }
        Direction facing = state.getValue(FACING);
        boolean alongX = facing.getAxis() == Direction.Axis.Z;
        double along = (random.nextDouble() - 0.5) * 0.72;
        double across = (random.nextDouble() - 0.5) * 0.38;
        double px = cx + (alongX ? along : across);
        double pz = cz + (alongX ? across : along);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, px, cy, pz, 0.0, 0.015, 0.0);
        }
        if (random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.FLAME, px, cy, pz, 0.0, 0.008, 0.0);
        }
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrillStoveBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
            BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.GRILL_STOVE.get(),
                (world, pos, block, entity) -> entity.tick());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        int index = slotIndex(state.getValue(FACING), local);
        return level.getBlockEntity(pos) instanceof GrillStoveBlockEntity be
                && be.use(player, hand, index)
                ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    /** 以炉体正面为参照，左端为 0、右端为 1。 */
    public static int slotIndex(Direction facing, Vec3 local) {
        double u = switch (facing) {
            case NORTH -> local.x;
            case SOUTH -> 1.0 - local.x;
            case WEST -> 1.0 - local.z;
            case EAST -> local.z;
            default -> local.x;
        };
        return Mth.clamp((int) (u * 4.0), 0, 3);
    }

    public static Direction leftDirection(Direction facing) {
        return facing.getCounterClockWise();
    }

    public static Direction rightDirection(Direction facing) {
        return facing.getClockWise();
    }

    private static GrillShape computeShape(LevelAccessor level, BlockPos pos, Direction facing) {
        boolean left = connects(level.getBlockState(pos.relative(leftDirection(facing))), facing);
        boolean right = connects(level.getBlockState(pos.relative(rightDirection(facing))), facing);
        if (left && right) {
            return GrillShape.MIDDLE;
        }
        if (left) {
            return GrillShape.RIGHT;
        }
        if (right) {
            return GrillShape.LEFT;
        }
        return GrillShape.SINGLE;
    }

    private static boolean connects(BlockState neighbor, Direction facing) {
        return neighbor.getBlock() instanceof GrillStoveBlock
                && neighbor.getValue(FACING).getAxis() == facing.getAxis();
    }
}
