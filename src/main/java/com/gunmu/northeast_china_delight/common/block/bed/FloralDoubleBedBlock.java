package com.gunmu.northeast_china_delight.common.block.bed;

import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Each column owns its pillow and occupancy. Only the fabric colour is shared. */
public final class FloralDoubleBedBlock extends AbstractQuadBlock {
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);
    public static final BooleanProperty OCCUPIED = BedBlock.OCCUPIED;
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 9, 16);

    public FloralDoubleBedBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(COLOR, DyeColor.RED).setValue(OCCUPIED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLOR, OCCUPIED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, @Nullable Entity sleeper) {
        return true;
    }

    @Override
    public Direction getBedDirection(BlockState state, LevelReader level, BlockPos pos) {
        return state.getValue(FACING);
    }

    @Override
    public void setBedOccupied(BlockState state, Level level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
        BlockPos head = pillow(state, pos);
        for (int row = 0; row < 2; row++) {
            BlockPos cell = head.relative(state.getValue(FACING).getOpposite(), row);
            BlockState current = level.getBlockState(cell);
            if (current.is(this) && getControllerPos(cell, current).equals(getControllerPos(pos, state))) {
                level.setBlock(cell, current.setValue(OCCUPIED, occupied), UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public Optional<Vec3> getRespawnPosition(BlockState state, EntityType<?> type, LevelReader world,
            BlockPos pos, float angle, @Nullable LivingEntity entity) {
        if (!(world instanceof Level level) || !BedBlock.canSetSpawn(level)) {
            return Optional.empty();
        }
        return BedBlock.findStandUpPosition(type, world, pillow(state, pos), state.getValue(FACING), angle);
    }

    @Override
    protected InteractionResult useController(BlockState state, Level level, BlockPos root, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        var stack = player.getItemInHand(hand);
        Direction facing = state.getValue(FACING);
        if (stack.getItem() instanceof DyeItem dye) {
            if (state.getValue(COLOR) == dye.getDyeColor()) {
                return InteractionResult.CONSUME;
            }
            for (Part part : Part.values()) {
                BlockPos cell = root.offset(part.getOffset(facing));
                BlockState current = level.getBlockState(cell);
                if (!current.is(this) || current.getValue(PART) != part || current.getValue(FACING) != facing) {
                    return InteractionResult.FAIL;
                }
            }
            for (Part part : Part.values()) {
                BlockPos cell = root.offset(part.getOffset(facing));
                level.setBlock(cell, level.getBlockState(cell).setValue(COLOR, dye.getDyeColor()), UPDATE_CLIENTS);
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResult.CONSUME;
        }

        BlockPos clicked = hit.getBlockPos();
        BlockPos head = pillow(level.getBlockState(clicked), clicked);
        if (!BedBlock.canSetSpawn(level)) {
            level.removeBlock(root, false);
            Vec3 center = head.getCenter();
            level.explode(null, level.damageSources().badRespawnPointExplosion(center), null, center,
                    5.0F, true, Level.ExplosionInteraction.BLOCK);
        } else if (level.getBlockState(head).getValue(OCCUPIED)) {
            player.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
        } else {
            player.startSleepInBed(head).ifLeft(reason -> {
                if (reason.getMessage() != null) {
                    player.displayClientMessage(reason.getMessage(), true);
                }
            });
        }
        return InteractionResult.CONSUME;
    }

    private static BlockPos pillow(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING), state.getValue(PART).getRow());
    }
}
