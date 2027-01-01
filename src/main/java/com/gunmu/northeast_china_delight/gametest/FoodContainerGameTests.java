package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Map;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class FoodContainerGameTests {
    @GameTest(template = "empty")
    public static void foodReturnsExactlyOneContainer(GameTestHelper helper) {
        samples().forEach((food, container) -> {
            Player player = helper.makeMockSurvivalPlayer();
            ItemStack held = new ItemStack(food, 2);
            ItemStack remaining = held.finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(remaining.is(food) && remaining.getCount() == 1
                    && player.getInventory().countItem(container) == 1, "堆叠进食返还错误 " + food);
            ItemStack last = remaining.finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(last.is(container) && last.getCount() == 1
                    && player.getInventory().countItem(container) == 1, "最后一份应在手里返还 " + food);
        });
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void creativeAndInterruptedMealsDoNotGiveContainers(GameTestHelper helper) {
        samples().forEach((food, container) -> {
            Player player = helper.makeMockSurvivalPlayer();
            ItemStack held = new ItemStack(food);
            held.releaseUsing(helper.getLevel(), player, 12);
            helper.assertTrue(held.is(food) && player.getInventory().countItem(container) == 0,
                    "进食中断不应返还 " + food);
            player.getAbilities().instabuild = true;
            ItemStack result = held.finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(result.is(food) && player.getInventory().countItem(container) == 0,
                    "创造进食不应返还 " + food);
        });
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fullInventoryDropsOneContainer(GameTestHelper helper) {
        Player player = helper.makeMockSurvivalPlayer();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            player.getInventory().items.set(i, new ItemStack(Items.STONE, 64));
        }
        ItemStack food = new ItemStack(ModItems.OLD_STYLE_GUO_BAO_ROU.get(), 2);
        ItemStack remaining = food.finishUsingItem(helper.getLevel(), player);
        int bowls = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2))
                .stream().map(ItemEntity::getItem).filter(stack -> stack.is(Items.BOWL))
                .mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(bowls == 1 && remaining.getCount() == 1, "满背包应只掉一个碗");
        helper.succeed();
    }

    private static Map<Item, Item> samples() {
        return Map.of(ModItems.KVASS.get(), Items.GLASS_BOTTLE,
                ModItems.CANNED_YELLOW_PEACH.get(), Items.GLASS_BOTTLE,
                ModItems.SOY_MILK.get(), Items.BOWL,
                ModItems.BRAISED_PORK_HOCK.get(), Items.BOWL,
                ModItems.OLD_STYLE_GUO_BAO_ROU.get(), Items.BOWL,
                ModItems.BUCKWHEAT_COLD_NOODLES.get(), ModItems.BRASS_BOWL.get());
    }
}
