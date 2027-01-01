package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModArmorMaterials {
    /** 材料名决定穿戴时使用的盔甲贴图。 */
    private static final String FLORAL_JACKET_NAME = "floral_jacket";
    private static final int CHEST_DEFENSE = 1;
    public static final int CHEST_DURABILITY = 16 * 5;
    private static final int ENCHANTMENT_VALUE = 15;

    public static final ArmorMaterial FLORAL_JACKET = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return type == ArmorItem.Type.CHESTPLATE ? CHEST_DURABILITY : 0;
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return defense(type);
        }

        @Override
        public int getEnchantmentValue() {
            return ENCHANTMENT_VALUE;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ItemTags.WOOL);
        }

        @Override
        public String getName() {
            return NortheastChinaDelight.MODID + ":" + FLORAL_JACKET_NAME;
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

    private ModArmorMaterials() {
    }

    private static int defense(ArmorItem.Type type) {
        return type == ArmorItem.Type.CHESTPLATE ? CHEST_DEFENSE : 0;
    }
}
