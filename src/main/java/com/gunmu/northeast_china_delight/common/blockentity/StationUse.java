package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

final class StationUse {
    private StationUse() {
    }

    static void award(Player player, ResourceLocation id, String criterion) {
        if (player instanceof ServerPlayer server) {
            ModAdvancements.award(server, id, criterion);
        }
    }

    static ItemStack take(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return player.getAbilities().instabuild ? stack.copyWithCount(1) : stack.split(1);
    }

    static void consume(Player player, InteractionHand hand) {
        if (!player.getAbilities().instabuild) {
            give(player, take(player, hand).getCraftingRemainingItem());
        }
    }

    static void give(Player player, ItemStack stack) {
        if (!stack.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, stack);
        }
    }
}
