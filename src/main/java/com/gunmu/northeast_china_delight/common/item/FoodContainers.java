package com.gunmu.northeast_china_delight.common.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 方块物品不能继承 FD 的 ConsumableItem，统一在进食完成后返还容器。 */
final class FoodContainers {
    private FoodContainers() {
    }

    static ItemStack returnContainer(ItemStack stack, ItemStack container, LivingEntity consumer) {
        if (container.isEmpty()) {
            return stack;
        }
        if (stack.isEmpty()) {
            return container;
        }
        if (consumer instanceof Player player && !player.getAbilities().instabuild) {
            if (!player.getInventory().add(container)) {
                player.drop(container, false);
            }
        }
        return stack;
    }
}
