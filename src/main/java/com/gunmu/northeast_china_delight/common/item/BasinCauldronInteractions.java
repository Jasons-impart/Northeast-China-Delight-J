package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** 原版炼药锅交互表不支持并发修改，须在 enqueueWork 中注册。 */
public final class BasinCauldronInteractions {
    private BasinCauldronInteractions() {
    }

    public static void register() {
        CauldronInteraction pour = BasinCauldronInteractions::pour;
        CauldronInteraction scoop = (state, level, pos, player, hand, stack) -> CauldronInteraction.fillBucket(
                state, level, pos, player, hand, stack, new ItemStack(ModItems.WATER_BASIN.get()),
                s -> s.getValue(LayeredCauldronBlock.LEVEL) == 3, SoundEvents.BUCKET_FILL);
        CauldronInteraction.EMPTY.put(ModItems.WATER_BASIN.get(), pour);
        CauldronInteraction.WATER.put(ModItems.WATER_BASIN.get(), pour);
        CauldronInteraction.WATER.put(ModItems.LARGE_BASIN.get(), scoop);
    }

    private static InteractionResult pour(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, ItemStack stack) {
        if (!level.isClientSide) {
            Item used = stack.getItem();
            player.setItemInHand(hand,
                    ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.LARGE_BASIN.get())));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(used));
            level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState()
                    .setValue(LayeredCauldronBlock.LEVEL, 3));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
