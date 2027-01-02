package com.gunmu.northeast_china_delight.common.effect;

import com.gunmu.northeast_china_delight.api.event.DishEffectApplyEvent;
import com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoning;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningNbt;
import com.gunmu.northeast_china_delight.common.registry.ModEffects;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import vectorwing.farmersdelight.common.Configuration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DishEffectEvents {
    // Forge fires Finish after Item.finishUsingItem. Prepare on the last use tick so
    // listeners can see pre-meal hunger, but only commit on an actual Finish.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeLastBite(LivingEntityUseItemEvent.Tick event) {
        if (event.getDuration() != 1 || !(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        Item item = event.getItem().getItem();
        DishPlayerState.get(player).ifPresent(state -> state.pending = prepare(player, item));
    }

    @SubscribeEvent
    public static void onFinishUsingItem(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        var state = DishPlayerState.get(player).orElse(null);
        var pending = state == null ? null : state.pending;
        if (state != null) {
            state.pending = null;
        }
        Item item = event.getItem().getItem();
        if (pending != null && pending.getDish() == item) {
            commit(pending);
        } else {
            applyDishEffects(player, item);
        }
    }

    public static void applyDishEffects(Player player, Item item) {
        commit(prepare(player, item));
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        SeasoningFluidRegistry.findByItem(stack.getItem()).ifPresent(entry ->
                event.getToolTip().add(Component.translatable("tooltip.northeast_china_delight.container_capacity",
                        entry.getCapacity(stack.getItem())).withStyle(ChatFormatting.GRAY)));
        if (stack.is(ModItems.GRILL_RACK.get())) {
            event.getToolTip().add(Component.translatable("tooltip.northeast_china_delight.grill_rack")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.GRILL_CLAMP.get())) {
            event.getToolTip().add(Component.translatable("tooltip.northeast_china_delight.grill_clamp")
                    .withStyle(ChatFormatting.GRAY));
        }
        List<ResourceLocation> seasoningIds = GrillSeasoningNbt.read(stack);
        if (!seasoningIds.isEmpty()) {
            List<Component> names = new ArrayList<>(seasoningIds.size());
            for (ResourceLocation id : seasoningIds) {
                GrillSeasoning s = GrillSeasoningManager.get(id);
                if (s != null) {
                    names.add(Component.translatable(s.translationKey())
                            .withStyle(style -> style.withColor(s.color())));
                } else {
                    names.add(Component.literal(id.getPath()).withStyle(ChatFormatting.GRAY));
                }
            }
            event.getToolTip().add(Component.translatable("tooltip.northeast_china_delight.seasoned_with",
                    ComponentUtils.formatList(names, Component.literal("、"))).withStyle(ChatFormatting.GOLD));
        }
        if (Configuration.ENABLE_FOOD_EFFECT_TOOLTIP.get()) {
            addDishEffectTooltip(stack.getItem(), event.getToolTip());
        }
    }

    public static void addDishEffectTooltip(Item item, List<Component> tooltip) {
        var applied = DishEffects.forItem(item);
        if (applied.isEmpty()) {
            return;
        }

        // FD can hide FoodProperties tooltips per item. Only skip effects it actually displayed.
        Set<String> shown = new HashSet<>();
        for (Component line : tooltip) {
            shown.add(effectKey(line));
        }
        List<MobEffectInstance> effects = new ArrayList<>();
        for (var entry : applied) {
            if (shown.add(entry.effect().value().getDescriptionId())) {
                effects.add(entry.instance());
            }
        }
        if (effects.isEmpty()) {
            return;
        }

        Component header = Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE);
        appendPotionTooltip(effects, tooltip, header);
        for (var instance : effects) {
            if (instance.getEffect() == ModEffects.WARMTH.get()) {
                addWarmthSpeed(tooltip, header, instance.getAmplifier());
            }
        }
    }

    private static void appendPotionTooltip(List<MobEffectInstance> effects, List<Component> tooltip,
                                            Component header) {
        int start = tooltip.indexOf(header);
        if (start < 0) {
            PotionUtils.addPotionTooltip(effects, tooltip, 1.0F);
            return;
        }

        // Insert new effects before FD's attribute section and share its heading.
        if (start > 0 && tooltip.get(start - 1).equals(CommonComponents.EMPTY)) {
            start--;
        }
        List<Component> lines = new ArrayList<>();
        PotionUtils.addPotionTooltip(effects, lines, 1.0F);
        tooltip.addAll(start, lines.subList(0, effects.size()));
        int newHeader = lines.indexOf(header);
        if (newHeader >= 0) {
            tooltip.addAll(lines.subList(newHeader + 1, lines.size()));
        }
    }

    private static String effectKey(Component line) {
        while (line.getContents() instanceof TranslatableContents text) {
            String key = text.getKey();
            if ((key.equals("potion.withDuration") || key.equals("potion.withAmplifier"))
                    && text.getArgs().length > 0 && text.getArgs()[0] instanceof Component name) {
                line = name;
            } else {
                return key;
            }
        }
        return "";
    }

    // Warmth grants speed dynamically in cold biomes, outside the static modifiers read by PotionUtils.
    private static void addWarmthSpeed(List<Component> tooltip, Component header, int amplifier) {
        if (!tooltip.contains(header)) {
            tooltip.add(CommonComponents.EMPTY);
            tooltip.add(header);
        }
        var speed = Component.translatable("tooltip.northeast_china_delight.cold_biomes",
                Component.translatable(Attributes.MOVEMENT_SPEED.getDescriptionId()));
        String amount = ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(DishEffectSettings.warmthSpeed(amplifier) * 100);
        int operation = AttributeModifier.Operation.MULTIPLY_BASE.toValue();
        tooltip.add(Component.translatable("attribute.modifier.plus." + operation, amount, speed)
                .withStyle(ChatFormatting.BLUE));
    }

    /** 油腻生效时记录基线，不用在没有效果时跟踪每个玩家的消耗。 */
    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide
                && event.getEffectInstance().getEffect() == ModEffects.GREASY.get()
                && event.getOldEffectInstance() == null) {
            DishPlayerState.get(player).ifPresent(state ->
                    state.lastExhaustion = player.getFoodData().getExhaustionLevel());
        }
    }

    private static DishEffectApplyEvent prepare(Player player, Item item) {
        var effects = DishEffects.forItem(item);
        if (effects.isEmpty()) {
            return null;
        }
        var event = new DishEffectApplyEvent(player, item, effects.stream()
                .map(DishEffects.Applied::instance).toList());
        MinecraftForge.EVENT_BUS.post(event);
        return event;
    }

    private static void commit(DishEffectApplyEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        var player = event.getPlayer();
        for (var instance : event.getEffects()) {
            MobEffect effect = instance.getEffect();
            if (effect instanceof DishMobEffect dish && !dish.ready(player)) {
                continue;
            }
            if (effect == ModEffects.GREASY.get()) {
                player.removeEffect(ModEffects.REFRESHING.get());
            }
            if (effect == ModEffects.REFRESHING.get()) {
                player.removeEffect(ModEffects.GREASY.get());
            }
            if (player.addEffect(instance) && effect instanceof DishMobEffect dish) {
                dish.startCooldown(player);
            }
        }
    }
}
