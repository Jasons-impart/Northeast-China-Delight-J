package com.gunmu.northeast_china_delight.common.block.crop;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CornStalkBlock extends Block {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 2);
    public static final int STAGE_YOUNG = 0;
    public static final int STAGE_GROWN = 1;
    public static final int STAGE_RIPE = 2;

    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    public CornStalkBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(STAGE, STAGE_YOUNG));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** 空手收获要求双手都空，防止主手施骨粉时被副手误收。 */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (state.getValue(STAGE) != STAGE_RIPE) {
            return InteractionResult.PASS;
        }
        boolean withShears = stack.is(Items.SHEARS);
        boolean emptyHand = player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
        if (!withShears && !emptyHand) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            popResource(level, pos, new ItemStack(ModItems.CORN.get(), 2));
            level.setBlock(pos, state.setValue(STAGE, STAGE_YOUNG), 2);
            BlockPos belowPos = pos.below();
            if (level.getBlockState(belowPos).getBlock() instanceof CornCropBlock crop) {
                level.setBlock(belowPos, crop.getStateForAge(CornCropBlock.STALK_AGE), 2);
            }
            if (withShears) {
                DdStacks.hurtAndBreak(stack, 1, player, hand);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).getBlock() instanceof CornCropBlock;
    }

    /** 打掉上半格后将下株退回单格阶段，避免下一随机刻直接补回茎秆。 */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !newState.is(this)) {
            BlockPos belowPos = pos.below();
            BlockState below = level.getBlockState(belowPos);
            if (below.getBlock() instanceof CornCropBlock crop
                    && crop.getAge(below) >= CornCropBlock.STALK_AGE) {
                level.setBlock(belowPos, crop.getStateForAge(CornCropBlock.STALK_AGE - 1), 3);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
