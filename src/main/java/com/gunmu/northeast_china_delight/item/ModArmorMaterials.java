package com.gunmu.northeast_china_delight.item;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvent;

/**
 * 本模组的盔甲材料。现在只有大花袄一件：
 * 护甲值 1；耐久、附魔能力照皮革胸甲（耐久 80、附魔能力 15），用羊毛在铁砧上修。
 * 穿在身上的样子是 textures/models/armor/floral_jacket_layer_1.png。
 *
 * <p>1.21.1 的盔甲材料是注册表里的东西（{@code Registries.ARMOR_MATERIAL}），ArmorItem 拿的是它的 Holder，
 * 贴图由 {@link ArmorMaterial.Layer} 的名字拼出来；1.20.1 还是个接口，名字写成「模组 id:材料名」，
 * Forge 就去本模组的 textures/models/armor 下找同一张贴图。</p>
 */
public final class ModArmorMaterials {

    /** 材料名，也是穿在身上那张贴图的名字（floral_jacket_layer_1.png） */
    private static final String FLORAL_JACKET_NAME = "floral_jacket";
    /** 胸甲护甲值（皮革胸甲为 3） */
    private static final int CHEST_DEFENSE = 1;
    /** 胸甲的耐久：皮革的倍数 5 × 胸甲的 16 */
    public static final int CHEST_DURABILITY = 16 * 5;
    private static final int ENCHANTMENT_VALUE = 15;

    private ModArmorMaterials() {
    }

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

    /** 只做了胸甲，别的槽位给 0 */
    private static int defense(ArmorItem.Type type) {
        return type == ArmorItem.Type.CHESTPLATE ? CHEST_DEFENSE : 0;
    }
}
