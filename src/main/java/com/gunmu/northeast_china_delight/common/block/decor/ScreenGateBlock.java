package com.gunmu.northeast_china_delight.common.block.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** 开关门时保持朝向不变，避免从背面推门时合页换边。 */
public class ScreenGateBlock extends FenceGateBlock {
    private static final VoxelShape CLOSED_Z = Block.box(0, 0, 6, 16, 16, 10);
    private static final VoxelShape CLOSED_X = Block.box(6, 0, 0, 10, 16, 16);
    /** 开门后选框只覆盖本格内的门轴和门扇根部。 */
    private static final Map<Direction, VoxelShape> OPEN_LEFT = FacingDecorBlock.rotatedShapes(0, 0, 0, 1.75, 16, 9.75);
    private static final Map<Direction, VoxelShape> OPEN_RIGHT =
            FacingDecorBlock.rotatedShapes(14.25, 0, 0, 16, 16, 9.75);

    public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;

    private final WoodType woodType;

    public ScreenGateBlock(BlockBehaviour.Properties properties, WoodType woodType) {
        super(properties, woodType);
        this.woodType = woodType;
        registerDefaultState(defaultBlockState().setValue(HINGE, DoorHingeSide.RIGHT));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (state.getValue(OPEN)) {
            return (state.getValue(HINGE) == DoorHingeSide.RIGHT ? OPEN_RIGHT : OPEN_LEFT).get(facing);
        }
        return facing.getAxis() == Direction.Axis.Z ? CLOSED_Z : CLOSED_X;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = state.getValue(FACING);
        Vec3 from = context.getPlayer() != null ? context.getPlayer().position() : context.getClickLocation();
        // 仅一条轴线上有障子时，优先沿该轴放置。
        boolean lineX = lineAt(level, pos, Direction.EAST) || lineAt(level, pos, Direction.WEST);
        boolean lineZ = lineAt(level, pos, Direction.NORTH) || lineAt(level, pos, Direction.SOUTH);
        if (lineX && !lineZ && facing.getAxis() == Direction.Axis.X) {
            facing = from.z < pos.getZ() + 0.5 ? Direction.SOUTH : Direction.NORTH;
        } else if (lineZ && !lineX && facing.getAxis() == Direction.Axis.Z) {
            facing = from.x < pos.getX() + 0.5 ? Direction.EAST : Direction.WEST;
        }
        boolean inWall = facing.getAxis() == Direction.Axis.Z
                ? isWall(level.getBlockState(pos.west())) || isWall(level.getBlockState(pos.east()))
                : isWall(level.getBlockState(pos.north())) || isWall(level.getBlockState(pos.south()));
        // 成对的柴门将合页留在外侧，便于从中间推开。
        Direction right = facing.getClockWise();
        Direction hinge = right;
        for (Direction side : new Direction[]{right, right.getOpposite()}) {
            BlockState neighbor = level.getBlockState(pos.relative(side));
            if (neighbor.getBlock() instanceof ScreenGateBlock
                    && neighbor.getValue(FACING).getAxis() == facing.getAxis() && hingeSide(neighbor) == side) {
                hinge = side.getOpposite();
                break;
            }
        }
        return state.setValue(FACING, facing).setValue(IN_WALL, inWall)
                .setValue(HINGE, hinge == right ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state
                : state.rotate(mirror.getRotation(state.getValue(FACING))).cycle(HINGE);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HINGE);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult) {
        return toggle(state, level, pos, player);
    }

    private static Direction hingeSide(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(HINGE) == DoorHingeSide.RIGHT ? facing.getClockWise() : facing.getCounterClockWise();
    }

    private static boolean lineAt(BlockGetter level, BlockPos pos, Direction direction) {
        BlockState neighbor = level.getBlockState(pos.relative(direction));
        return neighbor.getBlock() instanceof FenceScreenBlock
                || neighbor.getBlock() instanceof ScreenGateBlock
                && FenceGateBlock.connectsToDirection(neighbor, direction);
    }

    private static boolean isWall(BlockState state) {
        return state.is(BlockTags.WALLS);
    }

    private InteractionResult toggle(BlockState state, Level level, BlockPos pos, Player player) {
        boolean open = !state.getValue(OPEN);
        level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        level.playSound(player, pos, open ? woodType.fenceGateOpen() : woodType.fenceGateClose(),
                SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
