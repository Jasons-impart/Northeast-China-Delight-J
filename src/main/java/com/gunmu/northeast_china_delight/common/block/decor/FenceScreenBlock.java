package com.gunmu.northeast_china_delight.common.block.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 沿用铁栏杆的连接规则，额外连接同轴栅栏门以免门边留缝。 */
public class FenceScreenBlock extends IronBarsBlock {
    public static final BooleanProperty UP = BlockStateProperties.UP;

    /** 碰撞箱索引按北、东、南、西依次占用低四位。 */
    private static final VoxelShape[] COLLISION_SHAPES = makeCollisionShapes();

    public FenceScreenBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(UP, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (isGateAlong(level.getBlockState(pos.relative(direction)), direction)) {
                state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), true);
            }
        }
        return state.setValue(UP, level.getBlockState(pos.above()).is(this));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction == Direction.UP && updated.is(this)) {
            updated = updated.setValue(UP, neighborState.is(this));
        }
        if (direction.getAxis().isHorizontal() && updated.is(this) && isGateAlong(neighborState, direction)) {
            updated = updated.setValue(PROPERTY_BY_DIRECTION.get(direction), true);
        }
        return updated;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int index = (state.getValue(NORTH) ? 1 : 0) | (state.getValue(EAST) ? 2 : 0)
                | (state.getValue(SOUTH) ? 4 : 0) | (state.getValue(WEST) ? 8 : 0);
        return COLLISION_SHAPES[index];
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(UP);
    }

    private static VoxelShape[] makeCollisionShapes() {
        VoxelShape post = Block.box(7, 0, 7, 9, 24, 9);
        VoxelShape[] arms = {
                Block.box(7, 0, 0, 9, 24, 9), Block.box(7, 0, 7, 16, 24, 9),
                Block.box(7, 0, 7, 9, 24, 16), Block.box(0, 0, 7, 9, 24, 9)
        };
        VoxelShape[] shapes = new VoxelShape[16];
        for (int i = 0; i < shapes.length; i++) {
            VoxelShape shape = post;
            for (int side = 0; side < arms.length; side++) {
                if ((i & (1 << side)) != 0) {
                    shape = Shapes.or(shape, arms[side]);
                }
            }
            shapes[i] = shape;
        }
        return shapes;
    }

    /** 门扇与连接方向垂直时才连接。 */
    private static boolean isGateAlong(BlockState neighbor, Direction direction) {
        return neighbor.getBlock() instanceof FenceGateBlock && FenceGateBlock.connectsToDirection(neighbor, direction);
    }
}
