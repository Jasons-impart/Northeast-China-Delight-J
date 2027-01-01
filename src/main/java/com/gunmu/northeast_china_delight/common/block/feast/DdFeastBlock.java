package com.gunmu.northeast_china_delight.common.block.feast;

import com.gunmu.northeast_china_delight.common.block.station.BasinBlock;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import vectorwing.farmersdelight.common.block.FeastBlock;

import java.util.function.Supplier;

/** FD handles portions, containers, inventory overflow, stats and sounds. */
public final class DdFeastBlock extends FeastBlock {
    public DdFeastBlock(Properties properties, Supplier<Item> serving) {
        super(properties, serving, true, false);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).is(Items.BOWL)) {
            if (hand != InteractionHand.MAIN_HAND || !player.getOffhandItem().is(Items.BOWL)) {
                return InteractionResult.PASS;
            }
            hand = InteractionHand.OFF_HAND;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = takeServing(level, pos, state, player, hand);
        BlockState remaining = level.getBlockState(pos);
        if (remaining.is(this) && remaining.getValue(SERVINGS) == 0) {
            level.setBlockAndUpdate(pos, BasinBlock.withFacing(ModBlocks.LARGE_BASIN.get().defaultBlockState(), state));
        }
        return result;
    }
}
