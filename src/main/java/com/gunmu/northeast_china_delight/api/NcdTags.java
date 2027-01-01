package com.gunmu.northeast_china_delight.api;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/** Public data pack keys. Resolve membership at use time so reloads take effect immediately. */
public final class NcdTags {
    private static final String ID = "northeast_china_delight";
    public static final TagKey<Item> VAT_SEALS = item("vat_seals");
    public static final TagKey<Item> GRILL_SEASONINGS = item("grill_seasonings");
    public static final TagKey<Item> DRY_SEASONINGS = item("dry_seasonings");
    public static final TagKey<Item> FLUID_BOTTLES = item("fluid_bottles");
    public static final TagKey<Item> FLUID_JARS = item("fluid_jars");
    public static final TagKey<Item> KNIVES =
            TagKey.create(Registries.ITEM, new ResourceLocation("farmersdelight", "tools/knives"));
    public static final TagKey<Block> HEAT_SOURCES =
            TagKey.create(Registries.BLOCK, new ResourceLocation("farmersdelight", "heat_sources"));
    public static final TagKey<Fluid> SEASONING_FLUIDS =
            TagKey.create(Registries.FLUID, new ResourceLocation(ID, "seasoning_fluids"));

    private NcdTags() {
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, new ResourceLocation(ID, name));
    }

    public static final class Items {
        public static final TagKey<Item> DRY_SEASONINGS = NcdTags.DRY_SEASONINGS;
        public static final TagKey<Item> GRILL_SEASONINGS = NcdTags.GRILL_SEASONINGS;
        public static final TagKey<Item> GREASY = dish("greasy");
        public static final TagKey<Item> REFRESHING = dish("refreshing");
        public static final TagKey<Item> BALANCED = dish("balanced");
        public static final TagKey<Item> FEAST = dish("feast");
        public static final TagKey<Item> WARMTH = dish("warmth");
        public static final TagKey<Item> BRIEF_WARMTH = dish("brief_warmth");
        public static final TagKey<Item> SLOWING = dish("slowing");
        public static final TagKey<Item> NOURISHING = dish("nourishing");
        public static final TagKey<Item> REGENERATION = dish("regeneration");
        public static final TagKey<Item> LONG_REGENERATION = dish("long_regeneration");

        private Items() {
        }

        public static TagKey<Item> dish(String group) {
            return item("dishes/" + group);
        }
    }

    public static final class Blocks {
        public static final TagKey<Block> VAT_SEALS =
                TagKey.create(Registries.BLOCK, new ResourceLocation(ID, "vat_seals"));
        public static final TagKey<Block> CLOTH_SEALS =
                TagKey.create(Registries.BLOCK, new ResourceLocation(ID, "cloth_seals"));
        public static final TagKey<Block> PRESS_STONES =
                TagKey.create(Registries.BLOCK, new ResourceLocation(ID, "vat_press_stones"));

        private Blocks() {
        }
    }
}
