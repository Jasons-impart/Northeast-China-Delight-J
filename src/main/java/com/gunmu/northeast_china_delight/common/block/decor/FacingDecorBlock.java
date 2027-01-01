package com.gunmu.northeast_china_delight.common.block.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/** towardPlayer 决定正面朝向放置者还是沿其视线方向。 */
public class FacingDecorBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final Map<Direction, VoxelShape> shapes;
    private final boolean towardPlayer;

    public FacingDecorBlock(BlockBehaviour.Properties properties, VoxelShape shape, boolean towardPlayer) {
        this(properties, Map.of(Direction.NORTH, shape, Direction.EAST, shape,
                Direction.SOUTH, shape, Direction.WEST, shape), towardPlayer);
    }

    public FacingDecorBlock(BlockBehaviour.Properties properties,
            Map<Direction, VoxelShape> shapes, boolean towardPlayer) {
        super(properties);
        this.shapes = shapes;
        this.towardPlayer = towardPlayer;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** 以朝北的模型为基准，按方块状态的 Y 轴旋转方向生成选框。 */
    public static Map<Direction, VoxelShape> rotatedShapes(double x0, double y0, double z0,
            double x1, double y1, double z1) {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        map.put(Direction.NORTH, Block.box(x0, y0, z0, x1, y1, z1));
        map.put(Direction.EAST, Block.box(16 - z1, y0, x0, 16 - z0, y1, x1));
        map.put(Direction.SOUTH, Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0));
        map.put(Direction.WEST, Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0));
        return map;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction look = context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, towardPlayer ? look.getOpposite() : look);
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
