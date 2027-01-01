package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;

/** 剪刀没有右键动作，因此红纸放在副手也能触发剪纸。 */
public class RedPaperItem extends Item {
    public RedPaperItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack paper = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack shears = player.getItemInHand(otherHand);
        if (!(shears.getItem() instanceof ShearsItem)) {
            return InteractionResultHolder.pass(paper);
        }
        if (!level.isClientSide) {
            shears.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(otherHand));
            if (!player.getAbilities().instabuild) {
                paper.shrink(1);
            }
            ItemStack cut = new ItemStack(ModItems.PAPER_CUT.get());
            if (!player.getInventory().add(cut)) {
                player.drop(cut, false);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHEEP_SHEAR,
                    SoundSource.PLAYERS, 0.8F, 1.3F);
        }
        return InteractionResultHolder.sidedSuccess(paper, level.isClientSide());
    }
}
