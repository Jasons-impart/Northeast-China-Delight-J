package com.gunmu.northeast_china_delight.common.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class DdStacks {
    private DdStacks() {
    }

    public static void hurtAndBreak(ItemStack stack, int amount, Player player, InteractionHand hand) {
        stack.hurtAndBreak(amount, player, broken -> broken.broadcastBreakEvent(hand));
    }

    /** 省略原版破损事件，由调用方负责破损音效和粒子。 */
    public static void hurtAndBreakSilently(ItemStack stack, int amount, Player player) {
        stack.hurtAndBreak(amount, player, broken -> { });
    }

    public static void consume(ItemStack stack, int amount, Player player) {
        if (!player.isCreative()) {
            stack.shrink(amount);
        }
    }

    public static ItemStack consumeAndReturn(ItemStack stack, int amount, Player player) {
        ItemStack taken = stack.copyWithCount(amount);
        if (!player.isCreative()) {
            stack.shrink(amount);
        }
        return taken;
    }

    public static boolean isEdible(ItemStack stack) {
        return stack.isEdible();
    }
}
