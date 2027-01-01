package com.gunmu.northeast_china_delight.common.util;

import com.gunmu.northeast_china_delight.common.item.SeasoningContainerItem;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

/** 统一封装模组水容器（水盆、水瓶、水桶及 Forge 流体容器）的识别与交互逻辑。 */
public final class WaterContainerHelper {
    public static final int BASIN_VOLUME_MB = 1000;
    public static final int BOTTLE_VOLUME_MB = 250;

    private WaterContainerHelper() {
    }

    public static ItemStack waterBottle() {
        return PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
    }

    public static boolean isWaterBottle(ItemStack stack) {
        return stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER;
    }

    /** 将空水桶/空盆/玻璃瓶装满清水，未匹配时返回 null。 */
    @Nullable
    public static ItemStack fillFromWaterSource(ItemStack held) {
        if (held.is(Items.BUCKET)) {
            return new ItemStack(Items.WATER_BUCKET);
        }
        if (held.is(ModItems.LARGE_BASIN.get())) {
            return new ItemStack(ModItems.WATER_BASIN.get());
        }
        if (held.is(Items.GLASS_BOTTLE)) {
            return waterBottle();
        }
        return null;
    }

    /** 判断物品是否为需要让出空手交互的流体容器（兼容第三方 FluidHandlerItem）。 */
    public static boolean isFluidContainerItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof BucketItem
                || stack.is(Items.MILK_BUCKET)
                || stack.is(Items.GLASS_BOTTLE)
                || stack.is(Items.POTION)
                || stack.is(ModItems.LARGE_BASIN.get())
                || stack.is(ModItems.WATER_BASIN.get())
                || SeasoningContainerItem.isFilled(stack)
                || FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent();
    }

    /** 尝试将手持水盆或水瓶中的清水倒入目标流体槽。 */
    public static boolean tryPourInto(Player player, InteractionHand hand, ItemStack held,
            IFluidHandler target, BiConsumer<Player, ItemStack> exchange) {
        boolean basin = held.is(ModItems.WATER_BASIN.get());
        if (!basin && !isWaterBottle(held)) {
            return false;
        }
        FluidStack water = new FluidStack(Fluids.WATER, basin ? BASIN_VOLUME_MB : BOTTLE_VOLUME_MB);
        if (target.fill(water, SIMULATE) != water.getAmount()) {
            return false;
        }
        target.fill(water, EXECUTE);
        exchange.accept(player, new ItemStack(basin ? ModItems.LARGE_BASIN.get() : Items.GLASS_BOTTLE));
        return true;
    }

    /** 尝试使用手持空盆或玻璃瓶从清水槽中舀取清水。 */
    public static boolean tryCollectFrom(Player player, InteractionHand hand, ItemStack held,
            FluidTank tank, BiConsumer<Player, ItemStack> exchange) {
        if (tank.getFluid().getFluid() != Fluids.WATER) {
            return false;
        }
        boolean basin = held.is(ModItems.LARGE_BASIN.get());
        if (!basin && !held.is(Items.GLASS_BOTTLE)) {
            return false;
        }
        int amount = basin ? BASIN_VOLUME_MB : BOTTLE_VOLUME_MB;
        if (tank.getFluidAmount() < amount) {
            return false;
        }
        tank.drain(amount, EXECUTE);
        exchange.accept(player, basin ? new ItemStack(ModItems.WATER_BASIN.get()) : waterBottle());
        return true;
    }
}
