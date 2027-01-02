package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.integration.OptionalMods;
import com.gunmu.northeast_china_delight.integration.curios.CuriosCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 烧烤师头巾：佩戴在原版头盔槽或 Curios 头部饰品槽时，在准星旁显示烧烤炉单烤位详情 HUD。
 */
public final class GrillMasterBandanaItem extends ArmorItem {
    public static final ArmorMaterial MATERIAL = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(Type type) {
            return 0;
        }

        @Override
        public int getDefenseForType(Type type) {
            return 0;
        }

        @Override
        public int getEnchantmentValue() {
            return 10;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.WHITE_WOOL);
        }

        @Override
        public String getName() {
            return NortheastChinaDelight.MODID + ":grill_master";
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    };

    public GrillMasterBandanaItem(Properties properties) {
        super(MATERIAL, Type.HELMET, properties);
    }

    public static boolean isWearing(Player player) {
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.GRILL_MASTER_BANDANA.get())) {
            return true;
        }
        return OptionalMods.curios() && CuriosCompat.hasBandana(player);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.northeast_china_delight.grill_master_bandana")
                .withStyle(ChatFormatting.GRAY));
    }
}
