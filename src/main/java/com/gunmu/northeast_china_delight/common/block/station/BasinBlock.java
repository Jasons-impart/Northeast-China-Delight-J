package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.common.block.feast.DishBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BasinStandBlockEntity;
import com.gunmu.northeast_china_delight.common.item.WaterBasinItem;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class BasinBlock extends DishBlock {
    public static final IntegerProperty WASH_USES =
            IntegerProperty.create("wash_uses", 0, BasinStandBlockEntity.USES_BEFORE_EMPTY);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final boolean filled;

    public BasinBlock(BlockBehaviour.Properties properties, boolean filled) {
        super(properties, BASIN_SHAPE);
        this.filled = filled;
        this.registerDefaultState(this.defaultBlockState().setValue(WASH_USES, 0));
    }

    /** 空盆、水盆和盆装菜互换时保留原朝向。 */
    public static BlockState withFacing(BlockState next, BlockState from) {
        return next.hasProperty(FACING)
                && from.hasProperty(FACING) ? next.setValue(FACING, from.getValue(FACING)) : next;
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
        super.createBlockStateDefinition(builder);
        builder.add(FACING, WASH_USES);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        int uses = this.filled ? WaterBasinItem.getWashUses(context.getItemInHand()) : 0;
        return state.setValue(WASH_USES, uses);
    }

    @Override
    protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
        if (this.filled) {
            level.levelEvent(player, 2001, pos,
                    Block.getId(ModBlocks.LARGE_BASIN.get().defaultBlockState()));
            return;
        }
        super.spawnDestroyParticles(level, player, pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult) {
        ItemStack held = player.getItemInHand(hand);
        return held.isEmpty()
                ? pickUpBasin(state, level, pos, player) : pourOrScoop(held, state, level, pos, player, hand);
    }

    private InteractionResult pickUpBasin(BlockState state, Level level, BlockPos pos, Player player) {
        if (!player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int washUses = filled ? state.getValue(WASH_USES) : 0;
            level.removeBlock(pos, false);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F);
            ItemStack item = new ItemStack(filled ? ModItems.WATER_BASIN.get() : ModItems.LARGE_BASIN.get());
            if (filled && washUses > 0) {
                item = WaterBasinItem.withWashUses(item, washUses);
            }
            if (!player.getInventory().add(item)) {
                player.drop(item, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private InteractionResult pourOrScoop(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand) {
        boolean basin = held.is(ModItems.WATER_BASIN.get()) || held.is(ModItems.LARGE_BASIN.get());
        boolean pour = !filled && (held.is(Items.WATER_BUCKET) || held.is(ModItems.WATER_BASIN.get()));
        boolean scoop = filled && (held.is(Items.BUCKET) || held.is(ModItems.LARGE_BASIN.get()));
        if (!pour && !scoop) {
            return InteractionResult.PASS;
        }
        if (scoop && held.is(Items.BUCKET) && state.getValue(WASH_USES) > 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int washUses = pour
                    ? (held.is(ModItems.WATER_BASIN.get()) ? WaterBasinItem.getWashUses(held) : 0)
                    : state.getValue(WASH_USES);
            player.awardStat(Stats.ITEM_USED.get(held.getItem()));
            ItemStack result = new ItemStack(basin
                    ? (pour ? ModItems.LARGE_BASIN.get() : ModItems.WATER_BASIN.get())
                    : (pour ? Items.BUCKET : Items.WATER_BUCKET));
            if (scoop && basin && washUses > 0) {
                result = WaterBasinItem.withWashUses(result, washUses);
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
            Block next = pour ? ModBlocks.WATER_BASIN.get() : ModBlocks.LARGE_BASIN.get();
            BlockState nextState = withFacing(next.defaultBlockState(), state)
                    .setValue(WASH_USES, pour ? washUses : 0);
            level.setBlock(pos, nextState, Block.UPDATE_ALL);
            level.playSound(null, pos, pour ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_FILL,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, pour ? GameEvent.FLUID_PLACE : GameEvent.FLUID_PICKUP, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
