package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.api.event.DishEffectApplyEvent;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningNbt;
import com.gunmu.northeast_china_delight.common.effect.DishEffectEvents;
import com.gunmu.northeast_china_delight.common.effect.DishEffects;
import com.gunmu.northeast_china_delight.common.registry.ModEffects;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdEffects;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class DishEffectGameTests {
    private DishEffectGameTests() {
    }

    @GameTest(template = "empty")
    public static void onlyGreasyDishesWithManyIngredientsSlow(GameTestHelper helper) {
        Holder<MobEffect> slowness = DdEffects.hold(MobEffects.MOVEMENT_SLOWDOWN);
        for (String dish : List.of("smoked_meat_platter")) {
            helper.assertTrue(gives(dish, slowness), "食材多于 3 种的油腻菜应保留缓慢：" + dish);
        }
        for (String dish : List.of("three_fresh_veggies", "old_style_crispy_pork", "braised_pork_ribs",
                "kimchi_pancake", "snowy_bean_paste", "grilled_chicken_frame", "braised_beef_sauce")) {
            helper.assertTrue(!gives(dish, slowness), "食材不多于 3 种的油腻菜不应缓慢：" + dish);
            helper.assertTrue(gives(dish, DdEffects.hold(MobEffects.HEALTH_BOOST))
                            && gives(dish, DdEffects.hold(ModEffects.GREASY)),
                    "去掉缓慢后其余油腻效果应照常：" + dish);
            helper.assertTrue(find(dish, DdEffects.hold(MobEffects.HEALTH_BOOST)).amplifier() == 0,
                    "不是大盆菜的生命提升只给 I：" + dish);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void feastBowlsGiveHealthBoostTwoForNinetySeconds(GameTestHelper helper) {
        Holder<MobEffect> healthBoost = DdEffects.hold(MobEffects.HEALTH_BOOST);
        Holder<MobEffect> haste = DdEffects.hold(MobEffects.DIG_SPEED);
        Holder<MobEffect> greasy = DdEffects.hold(ModEffects.GREASY);
        for (String dish : List.of("harvest_stew_bowl", "slaughter_feast_bowl", "ground_pot_chicken_bowl",
                "ground_pot_ribs_bowl", "pork_vermicelli_stew_bowl", "chicken_mushroom_stew_bowl",
                "sauerkraut_seafood_stew_bowl", "sauerkraut_bone_stew_bowl", "demoli_fish_stew_bowl")) {
            DishEffects.Applied boost = find(dish, healthBoost);
            helper.assertTrue(boost != null && boost.amplifier() == 1 && boost.durationTicks() == 1800,
                    "大盆菜应给 90 秒生命提升 II：" + dish);
            helper.assertTrue(gives(dish, haste), "大盆菜应给急迫：" + dish);
            helper.assertTrue(!gives(dish, DdEffects.hold(MobEffects.MOVEMENT_SLOWDOWN)), "大盆菜不应缓慢：" + dish);
            boolean balanced = dish.startsWith("sauerkraut_") || dish.equals("demoli_fish_stew_bowl");
            helper.assertTrue(gives(dish, greasy) != balanced,
                    "酸菜海鲜锅、酸菜炖大骨、得莫利炖鱼给滋养，其余给油腻：" + dish);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void wholeDishEffectsMatchDisplayedValues(GameTestHelper helper) {
        for (Item item : List.of(ModItems.CANNED_YELLOW_PEACH.get(), ModItems.ORANGE_GUO_BAO_ROU.get(),
                ModItems.SHEN_JI_TANG.get(), ModItems.CONG_SHAO_HAI_SHEN.get(), ModItems.HAI_SHEN_DOU_FU_TANG.get())) {
            var player = helper.makeMockSurvivalPlayer();
            var effects = DishEffects.forItem(item);
            helper.assertTrue(!effects.isEmpty(), "提示缺少效果 " + item);
            DishEffectEvents.applyDishEffects(player, item);
            for (var effect : effects) {
                var actual = player.getEffect(effect.effect().value());
                helper.assertTrue(actual != null && actual.getDuration() == effect.durationTicks()
                        && actual.getAmplifier() == effect.amplifier(), "整份效果与提示不符 " + item);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void matchingFlavorKeepsEatingDuration(GameTestHelper helper) {
        for (Item item : List.of(ModItems.OLD_STYLE_GUO_BAO_ROU.get(), ModItems.TIGER_SALAD.get())) {
            var player = helper.makeMockSurvivalPlayer();
            DishEffectEvents.applyDishEffects(player, item);
            var flavor = item == ModItems.TIGER_SALAD.get() ? ModEffects.REFRESHING : ModEffects.GREASY;
            helper.assertTrue(player.hasEffect(flavor.get()), "缺少同口味效果 " + item);
            var meal = new ItemStack(item);
            player.setItemInHand(InteractionHand.MAIN_HAND, meal);
            player.startUsingItem(InteractionHand.MAIN_HAND);
            helper.assertTrue(player.isUsingItem() && player.getUseItemRemainingTicks() == meal.getUseDuration(),
                    "同口味效果不应改变进食时长 " + item);
            player.stopUsingItem();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void dishTooltipMatchesVanillaWithoutDuplicates(GameTestHelper helper) {
        Item item = ModItems.XUN_JIANG_PIN_PAN.get();
        var effects = DishEffects.forItem(item).stream().map(DishEffects.Applied::instance).toList();
        List<Component> expected = new ArrayList<>();
        PotionUtils.addPotionTooltip(effects, expected, 1.0F);
        List<Component> tooltip = new ArrayList<>();
        DishEffectEvents.addDishEffectTooltip(item, tooltip);
        helper.assertTrue(tooltip.equals(expected), "效果颜色、等级、时长和属性提示应与原版一致");
        DishEffectEvents.addDishEffectTooltip(item, tooltip);
        helper.assertTrue(tooltip.equals(expected), "已有的效果与属性不应重复显示");

        tooltip.clear();
        PotionUtils.addPotionTooltip(List.of(effects.get(0)), tooltip, 1.0F);
        DishEffectEvents.addDishEffectTooltip(item, tooltip);
        helper.assertTrue(tooltip.equals(expected), "已有部分效果时应共用一个属性区");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void warmthTooltipShowsConditionalSpeed(GameTestHelper helper) {
        List<Component> tooltip = new ArrayList<>();
        DishEffectEvents.addDishEffectTooltip(ModItems.BAKED_SWEET_POTATO.get(), tooltip);
        Component speed = Component.translatable("tooltip.northeast_china_delight.cold_biomes",
                Component.translatable(Attributes.MOVEMENT_SPEED.getDescriptionId()));
        Component header = Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE);
        helper.assertTrue(tooltip.size() == 4 && tooltip.get(1).equals(CommonComponents.EMPTY)
                && tooltip.get(2).equals(header)
                && tooltip.get(3).equals(Component.translatable("attribute.modifier.plus.1", "5", speed)
                        .withStyle(ChatFormatting.BLUE)), "暖身应显示寒冷群系下的 5% 移速加成");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void greasyAdjustsOnlyNewExhaustion(GameTestHelper helper) {
        var player = helper.makeMockSurvivalPlayer();
        player.getFoodData().setExhaustion(1.0F);
        DishEffectEvents.applyDishEffects(player, ModItems.OLD_STYLE_GUO_BAO_ROU.get());
        player.getFoodData().addExhaustion(1.0F);
        player.getEffect(ModEffects.GREASY.get()).tick(player, () -> {});
        helper.assertTrue(Math.abs(player.getFoodData().getExhaustionLevel() - 1.3F) < 0.0001F,
                "油腻 II 只应减少新增消耗的 70%");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void dishEventIsAtomicAndEditable(GameTestHelper helper) {
        var player = helper.makeMockSurvivalPlayer();
        Item dish = ModItems.OLD_STYLE_GUO_BAO_ROU.get();
        helper.assertTrue(dish.builtInRegistryHolder().is(NcdTags.Items.GREASY),
                "Missing generated greasy tag");
        player.addEffect(new MobEffectInstance(ModEffects.REFRESHING.get(), 100));
        class EditDishEffects {
            int count;

            @SubscribeEvent
            public void onEditDishEffects(DishEffectApplyEvent event) {
                if (event.getPlayer() != player) {
                    return;
                }
                if (++count == 1) {
                    event.setCanceled(true);
                } else {
                    event.getEffects().clear();
                    event.getEffects().add(new MobEffectInstance(MobEffects.LUCK, 123, 2));
                }
            }
        }
        var listener = new EditDishEffects();
        var bus = MinecraftForge.EVENT_BUS;
        bus.register(listener);
        try {
            DishEffectEvents.applyDishEffects(player, dish);
            helper.assertTrue(player.getActiveEffects().size() == 1 && player.hasEffect(ModEffects.REFRESHING.get()),
                    "Cancelled dish changed effects");
            DishEffectEvents.applyDishEffects(player, dish);
            var luck = player.getEffect(MobEffects.LUCK);
            helper.assertTrue(listener.count == 2 && luck != null
                    && luck.getDuration() == 123 && luck.getAmplifier() == 2
                    && !player.hasEffect(ModEffects.GREASY.get()), "Dish effect replacement failed");
        } finally {
            bus.unregister(listener);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void lastBitePrecedesNutrition(GameTestHelper helper) {
        var player = helper.makeMockSurvivalPlayer();
        player.setPos(helper.absolutePos(new BlockPos(2, 2, 2)).getCenter());
        var dish = new ItemStack(ModItems.CANNED_YELLOW_PEACH.get());
        player.getFoodData().setFoodLevel(8);
        player.setItemInHand(InteractionHand.MAIN_HAND, dish);
        class ObserveLastBite {
            int count;
            int hunger;

            @SubscribeEvent
            public void onObserveLastBite(DishEffectApplyEvent event) {
                if (event.getPlayer() == player) {
                    count++;
                    hunger = player.getFoodData().getFoodLevel();
                    event.setCanceled(true);
                }
            }
        }
        var listener = new ObserveLastBite();
        var bus = MinecraftForge.EVENT_BUS;
        bus.register(listener);
        try {
            player.startUsingItem(InteractionHand.MAIN_HAND);
            for (int i = 0; i < 64 && player.isUsingItem(); i++) {
                player.tick();
            }
            helper.assertTrue(listener.count == 1 && listener.hunger == 8, "Expected a single pre-meal event");
            helper.assertTrue(player.getFoodData().getFoodLevel() > 8 && !player.hasEffect(MobEffects.REGENERATION),
                    "Cancellation must skip only the dish effects");
        } finally {
            bus.unregister(listener);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void grillSeasoningFoodPropertiesMixinAndCache(GameTestHelper helper) {
        var player = helper.makeMockSurvivalPlayer();
        var plain = new ItemStack(Items.COOKED_BEEF);
        var baseProps = plain.getFoodProperties(player);
        helper.assertTrue(baseProps != null && baseProps == Items.COOKED_BEEF.getFoodProperties(plain, player),
                "Unseasoned fast path must return exact base FoodProperties");

        var a = new ItemStack(Items.COOKED_BEEF);
        var b = new ItemStack(Items.COOKED_BEEF);
        var cumin = DdIds.of(NortheastChinaDelight.MODID, "cumin");
        var chili = DdIds.of(NortheastChinaDelight.MODID, "chili_powder");
        GrillSeasoningNbt.apply(a, List.of(cumin, chili));
        GrillSeasoningNbt.apply(b, List.of(chili, cumin));
        helper.assertTrue(ItemStack.isSameItemSameTags(a, b),
                "Normalized seasoning NBT must allow stacking regardless of application order");

        var merged = a.getFoodProperties(player);
        helper.assertTrue(merged != null && merged.getNutrition() == baseProps.getNutrition() + 2,
                "Seasoned food nutrition mismatch");
        helper.assertTrue(merged.isMeat() == baseProps.isMeat()
                && merged.canAlwaysEat() == baseProps.canAlwaysEat()
                && merged.isFastFood() == baseProps.isFastFood(),
                "Merged FoodProperties must preserve base flags");
        helper.assertTrue(merged.getEffects().stream()
                .anyMatch(p -> p.getFirst() != null && p.getFirst().getEffect() == ModEffects.WARMTH.get()),
                "Merged FoodProperties missing chili_powder warmth effect");

        var cached = b.getFoodProperties(player);
        helper.assertTrue(merged == cached, "Expected WeakHashMap cache hit");
        GrillSeasoningNbt.clearCache();
        var refreshed = b.getFoodProperties(player);
        helper.assertTrue(refreshed != null && refreshed != merged, "Cache clear did not invalidate entry");
        helper.succeed();
    }

    private static boolean gives(String dish, Holder<MobEffect> effect) {
        return find(dish, effect) != null;
    }

    private static DishEffects.Applied find(String dish, Holder<MobEffect> effect) {
        Item item = BuiltInRegistries.ITEM.get(DdIds.of(NortheastChinaDelight.MODID, dish));
        return DishEffects.forItem(item).stream()
                .filter(applied -> applied.effect().value() == effect.value())
                .findFirst().orElse(null);
    }
}
