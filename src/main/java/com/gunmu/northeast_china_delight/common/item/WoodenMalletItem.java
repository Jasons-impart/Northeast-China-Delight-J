package com.gunmu.northeast_china_delight.common.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class WoodenMalletItem extends Item {
    public static final int DURABILITY = 118;
    public static final double ATTACK_DAMAGE_BONUS = 4.0D;
    public static final double ATTACK_SPEED_BONUS = -3.0D;

    private static volatile Supplier<IClientItemExtensions> clientExtensions;
    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public WoodenMalletItem(Item.Properties properties) {
        super(properties);
        this.defaultModifiers = ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "base_attack_damage",
                        ATTACK_DAMAGE_BONUS, AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "base_attack_speed",
                        ATTACK_SPEED_BONUS, AttributeModifier.Operation.ADDITION))
                .build();
    }

    /** 由客户端初始化阶段注入渲染扩展，避免 common 反向依赖 client。 */
    public static void registerClientExtensions(Supplier<IClientItemExtensions> supplier) {
        clientExtensions = supplier;
    }

    /** 使用原版攻击属性的 UUID，物品提示才会显示含玩家基础值的总数。 */
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, broken -> broken.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return Tiers.WOOD.getEnchantmentValue();
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getMaxStackSize() == 1 && stack.isDamageableItem();
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        Supplier<IClientItemExtensions> supplier = clientExtensions;
        if (supplier != null) {
            consumer.accept(supplier.get());
        }
    }
}
