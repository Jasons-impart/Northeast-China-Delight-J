package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.item.BellflowerSeedItem;
import com.gunmu.northeast_china_delight.common.item.DisplayOnlyBlockItem;
import com.gunmu.northeast_china_delight.common.item.GrillMasterBandanaItem;
import com.gunmu.northeast_china_delight.common.item.LargeBasinItem;
import com.gunmu.northeast_china_delight.common.item.ModArmorMaterials;
import com.gunmu.northeast_china_delight.common.item.PaperCutItem;
import com.gunmu.northeast_china_delight.common.item.PotLidItem;
import com.gunmu.northeast_china_delight.common.item.RedPaperItem;
import com.gunmu.northeast_china_delight.common.item.SkewerItem;
import com.gunmu.northeast_china_delight.common.item.WaterBasinItem;
import com.gunmu.northeast_china_delight.common.item.WoodenMalletItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.item.DrinkableItem;
import vectorwing.farmersdelight.common.item.MushroomColonyItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, NortheastChinaDelight.MODID);

    public static final Supplier<Item> SOYBEAN = selfSeeding("soybean", () -> ModBlocks.SOYBEAN_CROP.get());
    public static final Supplier<Item> EGGPLANT = food("eggplant", 2, 0.3F);
    public static final Supplier<Item> GREEN_PEPPER = food("green_pepper", 2, 0.3F);
    public static final Supplier<Item> CORN = food("corn", 3, 0.4F);
    public static final Supplier<Item> GREEN_BEANS = food("green_beans", 1, 0.3F);
    public static final Supplier<Item> BUCKWHEAT = selfSeeding("buckwheat", () -> ModBlocks.BUCKWHEAT_CROP.get());
    public static final Supplier<Item> NAPA_CABBAGE = food("napa_cabbage", 2, 0.4F);
    public static final Supplier<Item> SNOW_MUSTARD = food("snow_mustard", 2, 0.4F);
    public static final Supplier<Item> CUCUMBER = food("cucumber", 2, 0.4F);
    public static final Supplier<Item> SWEET_POTATO =
            selfSeedingFood("sweet_potato", () -> ModBlocks.SWEET_POTATO_CROP.get(), 2, 0.3F);
    public static final Supplier<Item> PEANUT = selfSeedingFood("peanut", () -> ModBlocks.PEANUT_CROP.get(), 1, 0.3F);
    public static final Supplier<Item> RED_BEAN = selfSeeding("red_bean", () -> ModBlocks.RED_BEAN_CROP.get());
    public static final Supplier<Item> RED_CHILI = food("red_chili", 1, 0.3F);
    public static final Supplier<Item> GREEN_ONION = food("green_onion", 1, 0.3F);
    public static final Supplier<Item> GREEN_RADISH = food("green_radish", 2, 0.4F);
    public static final Supplier<Item> BELLFLOWER_ROOT = food("bellflower_root", 2, 0.3F);
    public static final Supplier<Item> SHRIMP = food("shrimp", 2, 0.1F);
    public static final Supplier<Item> SPICY_CABBAGE = food("spicy_cabbage", 4, 0.5F);

    public static final Supplier<Item> EGGPLANT_SEEDS = seeds("eggplant_seeds", () -> ModBlocks.EGGPLANT_CROP.get());
    public static final Supplier<Item> GREEN_PEPPER_SEEDS =
            seeds("green_pepper_seeds", () -> ModBlocks.GREEN_PEPPER_CROP.get());
    public static final Supplier<Item> CORN_SEEDS = seeds("corn_seeds", () -> ModBlocks.CORN_CROP.get());
    public static final Supplier<Item> GREEN_BEANS_SEEDS =
            seeds("green_beans_seeds", () -> ModBlocks.GREEN_BEANS_CROP.get());
    public static final Supplier<Item> NAPA_CABBAGE_SEEDS =
            seeds("napa_cabbage_seeds", () -> ModBlocks.NAPA_CABBAGE_CROP.get());
    public static final Supplier<Item> SNOW_MUSTARD_SEEDS =
            seeds("snow_mustard_seeds", () -> ModBlocks.SNOW_MUSTARD_CROP.get());
    public static final Supplier<Item> CUCUMBER_SEEDS = seeds("cucumber_seeds", () -> ModBlocks.CUCUMBER_CROP.get());
    public static final Supplier<Item> RED_CHILI_SEEDS = seeds("red_chili_seeds", () -> ModBlocks.RED_CHILI_CROP.get());
    public static final Supplier<Item> GREEN_ONION_SEEDS =
            seeds("green_onion_seeds", () -> ModBlocks.GREEN_ONION_CROP.get());
    public static final Supplier<Item> GREEN_RADISH_SEEDS =
            seeds("green_radish_seeds", () -> ModBlocks.GREEN_RADISH_CROP.get());
    public static final Supplier<Item> GINSENG_SEEDS = seeds("ginseng_seeds", () -> ModBlocks.GINSENG_CROP.get());
    public static final Supplier<Item> BELLFLOWER_SEEDS = regItem(
            "bellflower_seeds",
            properties -> new BellflowerSeedItem(ModBlocks.BELLFLOWER_CROP.get(), properties),
            new Item.Properties());

    public static final Supplier<Item> SOUR_CABBAGE = food("sour_cabbage", 3, 0.4F);
    public static final Supplier<Item> PICKLED_SNOW_MUSTARD = food("pickled_snow_mustard", 3, 0.4F);
    public static final Supplier<Item> SOY_PASTE = simple("soy_paste");
    public static final Supplier<Item> SOY_PASTE_CHUNK = simple("soy_paste_chunk");
    public static final Supplier<Item> SOY_RESIDUE = simple("soy_residue");
    public static final Supplier<Item> CORN_STALK = simple("corn_stalk");
    public static final Supplier<Item> SALT = simple("salt");
    public static final Supplier<Item> SALTED_PORK = food("salted_pork", 5, 0.5F);
    public static final Supplier<Item> SALTED_FISH = food("salted_fish", 4, 0.4F);
    public static final Supplier<Item> PICKLED_CUCUMBER = food("pickled_cucumber", 3, 0.4F);
    public static final Supplier<Item> PICKLED_CARROT = food("pickled_carrot", 3, 0.4F);
    public static final Supplier<Item> PICKLED_GREEN_RADISH = food("pickled_green_radish", 3, 0.4F);
    public static final Supplier<Item> WATER_DOUGH = simple("sour_dough");
    public static final Supplier<Item> BUCKWHEAT_NOODLES = simple("buckwheat_noodles");
    public static final Supplier<Item> DRIED_TOFU = food("dried_tofu", 3, 0.4F);
    public static final Supplier<Item> TOFU = food("tofu", 3, 0.4F);
    public static final Supplier<Item> FROZEN_TOFU = food("frozen_tofu", 3, 0.4F);
    public static final Supplier<Item> COOKING_OIL = ModFluids.VEGETABLE_OIL.bottle();
    public static final Supplier<Item> CHILI_OIL = ModFluids.CHILI_OIL.bottle();
    public static final Supplier<Item> ANIMAL_OIL = ModFluids.ANIMAL_OIL.bottle();
    public static final Supplier<Item> KVASS = ModFluids.KVASS.bottle();
    public static final Supplier<Item> CANNED_YELLOW_PEACH = regItem("canned_yellow_peach",
            properties -> new ConsumableItem(properties, false),
            new Item.Properties()
                    .craftRemainder(Items.GLASS_BOTTLE)
                    .food(statsWithSaturationPoints(7, 3.0F).build()));
    public static final Supplier<Item> PEANUT_BUTTER = ModFluids.PEANUT_BUTTER.bottle();
    public static final Supplier<Item> ROASTED_PEANUTS = food("roasted_peanuts", 4, 0.5F);
    public static final Supplier<Item> RED_BEAN_PASTE = food("red_bean_paste", 2, 0.2F);
    public static final Supplier<Item> CHILI_SAUCE = seasoningBowl("chili_sauce");
    public static final Supplier<Item> BEAN_SPROUTS = food("bean_sprouts", 2, 0.3F);
    public static final Supplier<Item> SOUR_CORN_KERNELS = food("sour_corn_kernels", 3, 0.4F);
    public static final Supplier<Item> SWEET_POTATO_STARCH = simple("sweet_potato_starch");
    public static final Supplier<Item> WET_STARCH_DOUGH = simple("wet_starch_dough");
    public static final Supplier<Item> VERMICELLI = simple("vermicelli");
    public static final Supplier<Item> CORN_FLOUR = simple("corn_flour");
    public static final Supplier<Item> LA_PI = simple("mung_bean_sheet");
    public static final Supplier<Item> CRACKLINGS = food("cracklings", 4, 0.6F);
    public static final Supplier<Item> COLD_NOODLE_SHEET = food("cold_noodle_sheet", 2, 0.3F);
    public static final Supplier<Item> BAKED_SWEET_POTATO = food("baked_sweet_potato", 5, 0.6F);
    public static final Supplier<Item> SOUL_CABBAGE = food("spirit_cabbage", 4, 0.5F);

    public static final Supplier<Item> LARGE_BASIN = regItem("large_basin",
            properties -> new LargeBasinItem(ModBlocks.LARGE_BASIN.get(), properties),
            new Item.Properties());
    /** 注册时再取空盆实例，作为水盆的合成返还物。 */
    public static final Supplier<Item> WATER_BASIN = ITEMS.register("water_basin",
            () -> new WaterBasinItem(ModBlocks.WATER_BASIN.get(),
                    new Item.Properties().stacksTo(1).craftRemainder(LARGE_BASIN.get())));
    public static final Supplier<Item> BIG_STOVE = regItem("big_stove",
            properties -> new BlockItem(ModBlocks.BIG_STOVE.get(), properties), new Item.Properties());
    public static final Supplier<Item> GRILL_STOVE = regItem("grill_stove",
            properties -> new BlockItem(ModBlocks.GRILL_STOVE.get(), properties), new Item.Properties());
    public static final Supplier<Item> CUMIN = simple("cumin");
    public static final Supplier<Item> CHILI_POWDER = simple("chili_powder");
    public static final Supplier<Item> PEPPER_POWDER = simple("pepper_powder");
    public static final Supplier<Item> PEPPER_SALT = simple("pepper_salt");
    public static final Supplier<Item> GRILL_RACK = simple("grill_rack");
    public static final Supplier<Item> GRILL_CLAMP = regItem("grill_clamp", Item::new,
            new Item.Properties().stacksTo(16));
    public static final Supplier<Item> GRILL_MASTER_BANDANA = regItem("grill_master_bandana",
            GrillMasterBandanaItem::new, new Item.Properties().stacksTo(1));
    public static final Supplier<Item> BRASS_BOWL = simple("brass_bowl");

    public static final Supplier<Item> WOODEN_MALLET = regItem(
            "wooden_mallet",
            WoodenMalletItem::new,
            malletProperties()
    );

    public static final Supplier<Item> HAZELNUT =
            selfSeedingFood("hazelnut", () -> ModBlocks.HAZELNUT_BUSH.get(), 2, 0.3F);
    public static final Supplier<Item> HAZEL_MUSHROOM =
            selfSeeding("hazel_mushroom", () -> ModBlocks.HAZEL_MUSHROOM.get());
    public static final Supplier<Item> HAZEL_MUSHROOM_COLONY = regItem(
            "hazel_mushroom_colony",
            properties -> new MushroomColonyItem(ModBlocks.HAZEL_MUSHROOM_COLONY.get(), properties),
            new Item.Properties());
    public static final Supplier<Item> WOOD_EAR = selfSeeding("wood_ear", () -> ModBlocks.WOOD_EAR_CROP.get());
    public static final Supplier<Item> GINSENG = simple("ginseng");
    public static final Supplier<Item> FROZEN_PEAR = food("frozen_pear", 4, 0.4F);
    public static final Supplier<Item> HAIRTAIL = food("hairtail", 2, 0.1F);
    public static final Supplier<Item> OYSTER = food("oyster", 2, 0.2F);
    public static final Supplier<Item> SEA_CUCUMBER = food("sea_cucumber", 2, 0.2F);
    public static final Supplier<Item> CHICKEN_FRAME = food("chicken_frame", 2, 0.3F);

    public static final Supplier<Item> PORK_RIBS = food("pork_ribs", 3, 0.3F);
    public static final Supplier<Item> PORK_INTESTINE = food("pork_intestine", 2, 0.2F);
    public static final Supplier<Item> PORK_HOCK = food("pork_hock", 3, 0.3F);
    public static final Supplier<Item> PIG_BLOOD = food("pig_blood", 1, 0.1F);
    public static final Supplier<Item> PIG_LIVER = food("pig_liver", 2, 0.2F);
    public static final Supplier<Item> PORK_FAT = food("pork_fat", 2, 0.4F);
    public static final Supplier<Item> OIL_EDGE = food("oil_edge", 2, 0.3F);
    public static final Supplier<Item> RAW_SAUSAGE = food("raw_sausage", 3, 0.3F);
    public static final Supplier<Item> BLOOD_SAUSAGE = food("blood_sausage", 4, 0.5F);
    public static final Supplier<Item> RICE_SAUSAGE = food("rice_sausage", 4, 0.5F);
    public static final Supplier<Item> RED_SAUSAGE = food("red_sausage", 5, 0.6F);
    public static final Supplier<Item> SMOKED_PORK_HOCK = food("smoked_pork_hock", 6, 0.7F);
    public static final Supplier<Item> SMOKED_PIG_LIVER = food("smoked_pig_liver", 5, 0.5F);
    public static final Supplier<Item> SOY_SAUCE = ModFluids.SOY_SAUCE.bottle();
    public static final Supplier<Item> BRAISED_PORK_HOCK = bowlFood("braised_pork_hock", 9, 0.8F);
    public static final Supplier<Item> BRAISED_PORK_STRIPS = bowlFood("braised_pork_strips", 8, 0.7F);
    public static final Supplier<Item> VINEGAR = ModFluids.VINEGAR.bottle();
    public static final Supplier<Item> SOUR_WATER = ModFluids.SOUR_WATER.bottle();
    public static final Supplier<Item> WHITE_VINEGAR = ModFluids.WHITE_VINEGAR.bottle();
    public static final Supplier<Item> FISH_SAUCE = ModFluids.FISH_SAUCE.bottle();
    public static final Supplier<Item> SHRIMP_PASTE = ModFluids.SHRIMP_PASTE.bottle();

    public static final Supplier<Item> SOY_MILK = regItem("soy_milk",
            p -> new DrinkableItem(p, false),
            new Item.Properties().craftRemainder(Items.BOWL).food(stats(4, 0.4F).build()));
    public static final Supplier<Item> OLD_STYLE_GUO_BAO_ROU =
            bowlFood("old_style_crispy_pork", 9, 0.7F);
    public static final Supplier<Item> NEW_STYLE_GUO_BAO_ROU = bowlFood("new_style_crispy_pork", 9, 0.7F);
    public static final Supplier<Item> DI_SAN_XIAN = bowlFood("three_fresh_veggies", 8, 0.6F);
    public static final Supplier<Item> TU_DOU_MEN_QIE_ZI = bowlFood("braised_eggplant_potato", 7, 0.6F);
    public static final Supplier<Item> JIAN_JIAO_GAN_DOU_FU = bowlFood("pepper_dried_tofu", 7, 0.5F);
    public static final Supplier<Item> SUAN_CAI_DUN_GU_TOU =
            feastItem("sauerkraut_bone_stew", () -> ModBlocks.SUAN_CAI_DUN_GU_TOU_POT.get());
    public static final Supplier<Item> SUAN_CAI_DUN_GU_TOU_BOWL = bowlFood("sauerkraut_bone_stew_bowl", 10, 0.7F);
    public static final Supplier<Item> SUAN_CAI_JIAO_ZI = food("sauerkraut_crackling_dumpling", 9, 0.7F);
    public static final Supplier<Item> DI_GUO_JI = feastItem("ground_pot_chicken", () -> ModBlocks.DI_GUO_JI_POT.get());
    public static final Supplier<Item> DI_GUO_JI_BOWL = bowlFood("ground_pot_chicken_bowl", 10, 0.7F);
    public static final Supplier<Item> SOUR_TANGZI = bowlFood("sour_noodle_soup", 5, 0.5F);
    public static final Supplier<Item> EGG_SOY_PASTE = bowlFood("steamed_egg_soy_paste", 6, 0.5F);
    public static final Supplier<Item> DI_GUO_PAI_GU =
            feastItem("ground_pot_ribs", () -> ModBlocks.DI_GUO_PAI_GU_POT.get());
    public static final Supplier<Item> DI_GUO_PAI_GU_BOWL = bowlFood("ground_pot_ribs_bowl", 10, 0.7F);
    public static final Supplier<Item> JIANG_DA_GU = food("braised_pork_bone_sauce", 8, 0.7F);
    public static final Supplier<Item> SHA_ZHU_CAI =
            feastItem("slaughter_feast", () -> ModBlocks.SHA_ZHU_CAI_POT.get());
    public static final Supplier<Item> SHA_ZHU_CAI_BOWL = bowlFood("slaughter_feast_bowl", 12, 0.8F);
    public static final Supplier<Item> LA_ROU_DUN_DOU_JIAO = bowlFood("cured_pork_bean_stew", 8, 0.6F);
    public static final Supplier<Item> JIANG_NIU_ROU = food("braised_beef_sauce", 8, 0.7F);
    public static final Supplier<Item> LIU_ROU_DUAN = bowlFood("crispy_pork_strips", 9, 0.7F);
    public static final Supplier<Item> HONG_SHAO_PAI_GU = bowlFood("braised_pork_ribs", 9, 0.7F);
    public static final Supplier<Item> BA_SI_TU_DOU = bowlFood("candied_sweet_potato", 7, 0.5F);
    public static final Supplier<Item> SUAN_HUANG_GUA_CHAO_ROU_SI = bowlFood("pickled_cucumber_pork_stirfry", 7, 0.6F);
    public static final Supplier<Item> SWEET_POTATO_PORRIDGE = bowlFood("sweet_potato_porridge", 7, 0.6F);
    public static final Supplier<Item> ZHU_ROU_DUN_FEN_TIAO =
            feastItem("pork_vermicelli_stew", () -> ModBlocks.ZHU_ROU_DUN_FEN_TIAO_POT.get());
    public static final Supplier<Item> ZHU_ROU_DUN_FEN_TIAO_BOWL = bowlFood("pork_vermicelli_stew_bowl", 10, 0.7F);
    public static final Supplier<Item> SUAN_CAI_CHAO_FEN_TIAO = bowlFood("sauerkraut_fried_vermicelli", 6, 0.5F);
    public static final Supplier<Item> BUCKWHEAT_COLD_NOODLES = brassBowlFood("buckwheat_cold_noodles", 9, 0.6F);
    public static final Supplier<Item> DOG_BAO_PICKLES = brassBowlFood("dog_bao_pickles", 6, 0.6F);
    public static final Supplier<Item> LIANG_BAN_XIAN_CAI = bowlFood("pickled_veggie_salad", 6, 0.5F);
    public static final Supplier<Item> MING_TAI_YU_SI = brassBowlFood("shredded_pollack", 6, 0.5F);
    public static final Supplier<Item> ZHAN_JIANG_CAI = bowlFood("dip_veggie_platter", 7, 0.5F);
    public static final Supplier<Item> DA_FAN_BAO = food("northeast_rice_wrap", 10, 0.7F);
    public static final Supplier<Item> JIA_XIAN_HUANG_GUA_PAO_CAI = brassBowlFood("stuffed_cucumber_pickle", 6, 0.5F);
    public static final Supplier<Item> LIANG_BAN_HUA_CAI = bowlFood("peanut_potato_salad", 8, 0.5F);
    public static final Supplier<Item> DA_FENG_SHOU = feastItem("harvest_stew", () -> ModBlocks.DA_FENG_SHOU_POT.get());
    public static final Supplier<Item> DA_FENG_SHOU_BOWL = bowlFood("harvest_stew_bowl", 12, 0.8F);
    public static final Supplier<Item> BAI_CAI_DOU_FU_DUN_FEN_TIAO = bowlFood("cabbage_tofu_vermicelli_stew", 8, 0.6F);
    public static final Supplier<Item> LA_NIU_ROU_TANG_FAN = brassBowlFood("spicy_beef_soup", 10, 0.7F);
    public static final Supplier<Item> LA_BAI_CAI_CHAO_FAN = brassBowlFood("kimchi_fried_rice", 10, 0.7F);
    public static final Supplier<Item> TU_DOU_BING = bowlFood("potato_pancake", 7, 0.6F);
    public static final Supplier<Item> XIA_REN_ZHU_ROU_XIAN_SHUI_JIAO = food("shrimp_pork_dumpling", 10, 0.7F);
    public static final Supplier<Item> XIA_JIANG_CHAO_JI_DAN = bowlFood("shrimp_paste_scrambled_egg", 7, 0.6F);
    public static final Supplier<Item> XIA_JIANG_DUN_DOU_FU = bowlFood("shrimp_paste_tofu_stew", 7, 0.6F);
    public static final Supplier<Item> HAI_XIAN_DOU_FU_TANG = bowlFood("seafood_tofu_soup", 8, 0.6F);
    public static final Supplier<Item> SNOW_MUSTARD_TOFU_STEW = bowlFood("snow_mustard_tofu_stew", 8, 0.6F);
    public static final Supplier<Item> SAN_XIAN_XIAN_SHUI_JIAO = food("three_delicacy_dumpling", 10, 0.7F);
    public static final Supplier<Item> LA_BAI_CAI_TANG_FAN = brassBowlFood("kimchi_tofu_soup", 9, 0.6F);
    public static final Supplier<Item> YU_MI_LAO = bowlFood("corn_fritter", 7, 0.6F);
    public static final Supplier<Item> CHA_ZI_ZHOU = bowlFood("crushed_corn_porridge", 6, 0.5F);
    public static final Supplier<Item> NIAN_DOU_BAO = food("sticky_bean_bun", 7, 0.6F);
    public static final Supplier<Item> HONG_DOU_SONG_BING = food("red_bean_songpyeon", 3, 0.3F);
    public static final Supplier<Item> HUA_SHENG_SONG_BING = food("peanut_songpyeon", 3, 0.3F);
    public static final Supplier<Item> DA_GAO = food("pounded_rice_cake", 6, 0.5F);
    public static final Supplier<Item> PEANUT_CAKE = food("peanut_cake", 4, 0.5F);

    /** 唱片时长以游戏刻计，116.3 秒对应 2326 刻。 */
    public static final Supplier<Item> MUSIC_DISC_NORTHEAST = regItem("music_disc_northeast",
            properties -> new RecordItem(15, ModSounds.MUSIC_DISC_NORTHEAST::get, properties, 2326),
            new Item.Properties().stacksTo(1));
    public static final Supplier<Item> HAZELNUT_SUGAR_FIRE_BUN = food("hazelnut_sugar_fire_bun", 7, 0.6F);
    public static final Supplier<Item> XUN_JIANG_PIN_PAN = bowlFood("smoked_meat_platter", 10, 0.7F);
    public static final Supplier<Item> ORANGE_GUO_BAO_ROU = bowlFood("orange_crispy_pork", 9, 0.7F);
    public static final Supplier<Item> JIANG_BAN_LA_PI = bowlFood("mung_bean_sheet_salad", 9, 0.3F);
    public static final Supplier<Item> CONG_SHAO_HAI_SHEN = bowlFood("braised_sea_cucumber_scallion", 8, 0.7F);
    public static final Supplier<Item> HAI_SHEN_DOU_FU_TANG = bowlFood("sea_cucumber_tofu_soup", 7, 0.6F);
    public static final Supplier<Item> XIAN_YU_BING_ZI = bowlFood("salted_fish_flatbread", 8, 0.6F);
    public static final Supplier<Item> DRY_FRIED_HAIRTAIL = bowlFood("dry_fried_hairtail", 8, 0.6F);
    public static final Supplier<Item> BRAISED_HAIRTAIL = bowlFood("braised_hairtail", 8, 0.6F);
    public static final Supplier<Item> DA_JIANG_TANG = brassBowlFood("soy_paste_soup", 6, 0.5F);
    public static final Supplier<Item> DE_MO_LI_DUN_YU =
            feastItem("demoli_fish_stew", () -> ModBlocks.DE_MO_LI_DUN_YU_POT.get());
    public static final Supplier<Item> DE_MO_LI_DUN_YU_BOWL = bowlFood("demoli_fish_stew_bowl", 11, 0.8F);
    public static final Supplier<Item> SU_BO_TANG = bowlFood("borscht", 10, 0.7F);
    public static final Supplier<Item> SUAN_CAI_HAI_XIAN_GUO =
            feastItem("sauerkraut_seafood_stew", () -> ModBlocks.SUAN_CAI_HAI_XIAN_GUO_POT.get());
    public static final Supplier<Item> SUAN_CAI_HAI_XIAN_GUO_BOWL =
            bowlFood("sauerkraut_seafood_stew_bowl", 11, 0.8F);
    public static final Supplier<Item> SHEN_JI_TANG = brassBowlFood("ginseng_chicken_soup", 10, 0.7F);
    public static final Supplier<Item> XIAO_JI_DUN_MO_GU =
            feastItem("chicken_mushroom_stew", () -> ModBlocks.XIAO_JI_DUN_MO_GU_POT.get());
    public static final Supplier<Item> XIAO_JI_DUN_MO_GU_BOWL = bowlFood("chicken_mushroom_stew_bowl", 10, 0.7F);
    public static final Supplier<Item> PEN_MI_FAN = feastItem("steamed_rice", () -> ModBlocks.PEN_MI_FAN_POT.get());
    public static final Supplier<Item> BIBIMBAP = brassBowlFood("bibimbap", 10, 0.7F);
    public static final Supplier<Item> KIMCHI_PANCAKE = bowlFood("kimchi_pancake", 8, 0.6F);
    public static final Supplier<Item> GRILLED_CHICKEN_FRAME = food("grilled_chicken_frame", 6, 0.6F);
    public static final Supplier<Item> SNOWY_BEAN_PASTE = bowlFood("snowy_bean_paste", 7, 0.6F);
    public static final Supplier<Item> CANDIED_PEANUTS = bowlFood("candied_peanuts", 5, 0.5F);
    public static final Supplier<Item> TIGER_SALAD = bowlFood("tiger_salad", 6, 0.5F);
    public static final Supplier<Item> GRILLED_CORN = food("grilled_corn", 5, 0.5F);
    public static final Supplier<Item> RAW_OIL_EDGE_SKEWER = food("raw_oil_edge_skewer", 2, 0.3F);
    public static final Supplier<Item> GRILLED_OIL_EDGE = food("grilled_oil_edge", 6, 0.6F);
    public static final Supplier<Item> RAW_LAMB_SKEWER = food("raw_lamb_skewer", 2, 0.3F);
    public static final Supplier<Item> GRILLED_LAMB_SKEWER = food("grilled_lamb_skewer", 6, 0.6F);
    public static final Supplier<Item> RAW_BEEF_SKEWER = food("raw_beef_skewer", 3, 0.3F);
    public static final Supplier<Item> GRILLED_BEEF_SKEWER = food("grilled_beef_skewer", 7, 0.7F);
    public static final Supplier<Item> RAW_PORK_SKEWER = food("raw_pork_skewer", 3, 0.3F);
    public static final Supplier<Item> GRILLED_PORK_SKEWER = food("grilled_pork_skewer", 7, 0.7F);
    public static final Supplier<Item> RAW_CHICKEN_SKEWER = food("raw_chicken_skewer", 2, 0.3F);
    public static final Supplier<Item> GRILLED_CHICKEN_SKEWER = food("grilled_chicken_skewer", 6, 0.6F);
    public static final Supplier<Item> GRILLED_HAIRTAIL = food("grilled_hairtail", 6, 0.6F);
    public static final Supplier<Item> GRILLED_SHRIMP = food("grilled_shrimp", 5, 0.5F);
    public static final Supplier<Item> GRILLED_EGGPLANT = food("grilled_eggplant", 5, 0.5F);
    public static final Supplier<Item> GRILLED_GREEN_PEPPER = food("grilled_green_pepper", 4, 0.4F);
    public static final Supplier<Item> GRILLED_GREEN_ONION = food("grilled_green_onion", 4, 0.4F);
    public static final Supplier<Item> GRILLED_COLD_NOODLES = food("grilled_cold_noodles", 7, 0.6F);

    public static final Supplier<Item> UNFIRED_VAT_BLANK = regItem(
            "unfired_vat_blank",
            (properties) -> new DisplayOnlyBlockItem(ModBlocks.UNFIRED_VAT_BLANK.get(),
                    "message.northeast_china_delight.unfired_vat_blank.place_hint", properties),
            new Item.Properties().stacksTo(1)
    );

    public static final Supplier<Item> VAT = regItem(
            "vat",
            (properties) -> new BlockItem(ModBlocks.VAT.get(), properties),
            new Item.Properties().stacksTo(1)
    );

    public static final Supplier<Item> CREATIVE_VAT = regItem(
            "creative_vat",
            (properties) -> new BlockItem(ModBlocks.CREATIVE_VAT.get(), properties),
            new Item.Properties().stacksTo(1)
    );

    public static final Supplier<Item> WOODEN_MORTAR = regItem(
            "wooden_mortar",
            (properties) -> new BlockItem(ModBlocks.WOODEN_MORTAR.get(), properties),
            new Item.Properties().stacksTo(16)
    );

    public static final Supplier<Item> ANIMAL_OIL_BLOCK_ITEM = regItem(
            "animal_oil_block",
            (properties) -> new BlockItem(ModBlocks.ANIMAL_OIL_BLOCK.get(), properties),
            new Item.Properties()
    );

    public static final Supplier<Item> CORN_SKEWER = regItem(
            "corn_skewer",
            properties -> new SkewerItem(ModBlocks.CORN_SKEWER.get(), properties),
            new Item.Properties()
    );
    public static final Supplier<Item> CHILI_SKEWER = regItem(
            "chili_skewer",
            properties -> new SkewerItem(ModBlocks.CHILI_SKEWER.get(), properties),
            new Item.Properties()
    );

    public static final Supplier<Item> BLUE_BRICK = simple("blue_brick");
    public static final Supplier<Item> PAPER_CUT = regItem("paper_cut", PaperCutItem::new, new Item.Properties());
    public static final Supplier<Item> RED_STEEL_ROOFING = simple("red_steel_roofing");
    public static final Supplier<Item> BLUE_STEEL_ROOFING = simple("blue_steel_roofing");
    public static final Supplier<Item> GREEN_STEEL_ROOFING = simple("green_steel_roofing");
    public static final Supplier<Item> BIG_IRON_POT =
            regItem("big_iron_pot", Item::new, new Item.Properties().stacksTo(1));
    public static final Supplier<Item> BIG_POT_LID = regItem("big_pot_lid", PotLidItem::new,
            new Item.Properties().durability(PotLidItem.DURABILITY));
    public static final Supplier<Item> FLORAL_JACKET = regItem("floral_jacket",
            properties -> new ArmorItem(ModArmorMaterials.FLORAL_JACKET, ArmorItem.Type.CHESTPLATE, properties),
            jacketProperties());
    public static final Supplier<Item> RED_PAPER = regItem("red_paper", RedPaperItem::new, new Item.Properties());

    public static final List<Supplier<? extends Item>> BUILDING_BLOCK_ITEMS = List.of(
            BLUE_BRICK,
            blockItem("blue_bricks", () -> ModBlocks.BLUE_BRICKS.get()),
            blockItem("blue_brick_stairs", () -> ModBlocks.BLUE_BRICK_STAIRS.get()),
            blockItem("blue_brick_slab", () -> ModBlocks.BLUE_BRICK_SLAB.get()),
            blockItem("blue_brick_wall", () -> ModBlocks.BLUE_BRICK_WALL.get()),
            blockItem("paper_lattice_window", () -> ModBlocks.PAPER_LATTICE_WINDOW.get()),
            blockItem("glass_lattice_window", () -> ModBlocks.GLASS_LATTICE_WINDOW.get()),
            blockItem("sorghum_stalk_fence", () -> ModBlocks.SORGHUM_STALK_FENCE.get()),
            blockItem("board_fence", () -> ModBlocks.BOARD_FENCE.get()),
            blockItem("sorghum_stalk_gate", () -> ModBlocks.SORGHUM_STALK_GATE.get()),
            blockItem("board_fence_gate", () -> ModBlocks.BOARD_FENCE_GATE.get()),
            blockItem("plain_door_curtain", () -> ModBlocks.PLAIN_DOOR_CURTAIN.get()),
            blockItem("cotton_door_curtain", () -> ModBlocks.COTTON_DOOR_CURTAIN.get()),
            blockItem("floral_door_curtain", () -> ModBlocks.FLORAL_DOOR_CURTAIN.get()),
            blockItem("army_green_door_curtain", () -> ModBlocks.ARMY_GREEN_DOOR_CURTAIN.get()),
            RED_PAPER,
            PAPER_CUT,
            RED_STEEL_ROOFING,
            blockItem("red_steel_roof_slab", () -> ModBlocks.RED_STEEL_ROOF_SLAB.get()),
            blockItem("red_steel_roof_stairs", () -> ModBlocks.RED_STEEL_ROOF_STAIRS.get()),
            BLUE_STEEL_ROOFING,
            blockItem("blue_steel_roof_slab", () -> ModBlocks.BLUE_STEEL_ROOF_SLAB.get()),
            blockItem("blue_steel_roof_stairs", () -> ModBlocks.BLUE_STEEL_ROOF_STAIRS.get()),
            GREEN_STEEL_ROOFING,
            blockItem("green_steel_roof_slab", () -> ModBlocks.GREEN_STEEL_ROOF_SLAB.get()),
            blockItem("green_steel_roof_stairs", () -> ModBlocks.GREEN_STEEL_ROOF_STAIRS.get()),
            blockItem("white_tiles", () -> ModBlocks.WHITE_TILES.get()),
            blockItem("blue_tiles", () -> ModBlocks.BLUE_TILES.get()),
            regItem("red_iron_gate", p -> new DoubleHighBlockItem(ModBlocks.RED_IRON_GATE.get(), p),
                    new Item.Properties()),
            regItem("korean_paper_door",
                    p -> new DoubleHighBlockItem(ModBlocks.KOREAN_PAPER_DOOR.get(), p), new Item.Properties()),
            blockItem("floral_double_bed", () -> ModBlocks.FLORAL_DOUBLE_BED.get()),
            blockItem("folded_quilt", () -> ModBlocks.FOLDED_QUILT.get()),
            blockItem("pillow", () -> ModBlocks.PILLOW.get()),
            blockItem("small_stool", () -> ModBlocks.SMALL_STOOL.get()),
            blockItem("hand_pump", () -> ModBlocks.HAND_PUMP.get()),
            blockItem("red_lantern", () -> ModBlocks.RED_LANTERN.get()),
            blockItem("kang_wall_flower", () -> ModBlocks.KANG_WALL_FLOWER.get()),
            blockItem("kang_wall_landscape", () -> ModBlocks.KANG_WALL_LANDSCAPE.get()),
            blockItem("kang_wall_fret", () -> ModBlocks.KANG_WALL_FRET.get()),
            blockItem("radiator", () -> ModBlocks.RADIATOR.get()),
            blockItem("basin_stand", () -> ModBlocks.BASIN_STAND.get())
    );

    public static final List<Supplier<? extends Item>> INGREDIENT_TAB_ITEMS = List.of(
            EGGPLANT_SEEDS, GREEN_PEPPER_SEEDS, CORN_SEEDS, GREEN_BEANS_SEEDS,
            NAPA_CABBAGE_SEEDS, SNOW_MUSTARD_SEEDS, CUCUMBER_SEEDS,
            RED_CHILI_SEEDS, GREEN_ONION_SEEDS, GREEN_RADISH_SEEDS,
            GINSENG_SEEDS, BELLFLOWER_SEEDS,
            NAPA_CABBAGE, SNOW_MUSTARD, CUCUMBER, EGGPLANT, GREEN_PEPPER, GREEN_ONION, RED_CHILI,
            GREEN_BEANS, CORN, SWEET_POTATO, GREEN_RADISH, BELLFLOWER_ROOT,
            SOYBEAN, PEANUT, RED_BEAN, BUCKWHEAT,
            HAZELNUT, HAZEL_MUSHROOM, HAZEL_MUSHROOM_COLONY, WOOD_EAR, GINSENG,
            FROZEN_PEAR,
            PORK_RIBS, PORK_INTESTINE, PORK_HOCK, PIG_BLOOD, PIG_LIVER, PORK_FAT, OIL_EDGE, CHICKEN_FRAME,
            SHRIMP, HAIRTAIL, OYSTER, SEA_CUCUMBER,
            RAW_SAUSAGE, BLOOD_SAUSAGE, RICE_SAUSAGE, RED_SAUSAGE,
            SMOKED_PORK_HOCK, SMOKED_PIG_LIVER,
            SOUR_CABBAGE, PICKLED_SNOW_MUSTARD, SPICY_CABBAGE, PICKLED_CUCUMBER, PICKLED_CARROT, PICKLED_GREEN_RADISH,
            SALTED_PORK, SALTED_FISH,
            SALT, SOY_PASTE, CHILI_SAUCE, SOY_SAUCE, VINEGAR, SOUR_WATER, WHITE_VINEGAR,
            FISH_SAUCE, SHRIMP_PASTE, CHILI_OIL, PEANUT_BUTTER, COOKING_OIL, ANIMAL_OIL,
            SOY_PASTE_CHUNK, SOY_RESIDUE,
            WATER_DOUGH, BUCKWHEAT_NOODLES, DRIED_TOFU, TOFU, FROZEN_TOFU, WET_STARCH_DOUGH, SWEET_POTATO_STARCH,
            VERMICELLI, LA_PI, CORN_FLOUR, CRACKLINGS, COLD_NOODLE_SHEET,
            BEAN_SPROUTS, SOUR_CORN_KERNELS, ROASTED_PEANUTS, RED_BEAN_PASTE,
            CORN_STALK,
            LARGE_BASIN, WATER_BASIN, BRASS_BOWL, WOODEN_MALLET, BIG_IRON_POT,
            BIG_POT_LID, FLORAL_JACKET, ANIMAL_OIL_BLOCK_ITEM,
            CUMIN, CHILI_POWDER, PEPPER_POWDER, PEPPER_SALT, UNFIRED_VAT_BLANK, MUSIC_DISC_NORTHEAST
    );

    public static final List<Supplier<? extends Item>> COMPOSTABLE_SEEDS = List.of(
            EGGPLANT_SEEDS, GREEN_PEPPER_SEEDS, CORN_SEEDS, GREEN_BEANS_SEEDS,
            NAPA_CABBAGE_SEEDS, SNOW_MUSTARD_SEEDS, CUCUMBER_SEEDS, RED_CHILI_SEEDS,
            GREEN_ONION_SEEDS, GREEN_RADISH_SEEDS, GINSENG_SEEDS, BELLFLOWER_SEEDS
    );

    public static final List<Supplier<? extends Item>> COMPOSTABLE_CROPS = List.of(
            SOYBEAN, EGGPLANT, GREEN_PEPPER, CORN, GREEN_BEANS, BUCKWHEAT,
            NAPA_CABBAGE, SNOW_MUSTARD, CUCUMBER, SWEET_POTATO, PEANUT, RED_BEAN,
            RED_CHILI, GREEN_ONION, GREEN_RADISH, BELLFLOWER_ROOT, GINSENG,
            HAZELNUT, HAZEL_MUSHROOM, HAZEL_MUSHROOM_COLONY, WOOD_EAR, CORN_STALK
    );

    public static final Map<String, Supplier<Item>> STORAGE_BLOCK_ITEMS = storageBlockItems();

    public static final Map<DyeColor, Supplier<Item>> GINGHAM_TABLECLOTH_ITEMS = ginghamTableclothItems();

    public static final List<Supplier<? extends Item>> BLOCK_TAB_ITEMS = blockTabItems();

    /** 借用餐盘模型的无容器菜仍按无容器菜排序。 */
    public static final List<Supplier<? extends Item>> DISH_TAB_ITEMS = List.of(
            KVASS, CANNED_YELLOW_PEACH,
            OLD_STYLE_GUO_BAO_ROU, NEW_STYLE_GUO_BAO_ROU, ORANGE_GUO_BAO_ROU,
            LIU_ROU_DUAN, HONG_SHAO_PAI_GU, DI_SAN_XIAN, JIAN_JIAO_GAN_DOU_FU,
            BRAISED_PORK_HOCK, BRAISED_PORK_STRIPS, BA_SI_TU_DOU,
            XUN_JIANG_PIN_PAN, SNOWY_BEAN_PASTE, CANDIED_PEANUTS,
            TU_DOU_BING, YU_MI_LAO, XIAN_YU_BING_ZI, KIMCHI_PANCAKE,
            SUAN_CAI_CHAO_FEN_TIAO, SUAN_HUANG_GUA_CHAO_ROU_SI,
            LIANG_BAN_XIAN_CAI, LIANG_BAN_HUA_CAI,
            ZHAN_JIANG_CAI, TIGER_SALAD, XIA_JIANG_CHAO_JI_DAN,
            JIANG_BAN_LA_PI, CONG_SHAO_HAI_SHEN, LA_ROU_DUN_DOU_JIAO,
            DRY_FRIED_HAIRTAIL, BRAISED_HAIRTAIL,
            BAKED_SWEET_POTATO, DA_FAN_BAO, NIAN_DOU_BAO, HONG_DOU_SONG_BING,
            HUA_SHENG_SONG_BING, HAZELNUT_SUGAR_FIRE_BUN, DA_GAO, PEANUT_CAKE,
            GRILLED_CHICKEN_FRAME, GRILLED_CORN,
            RAW_OIL_EDGE_SKEWER, GRILLED_OIL_EDGE,
            RAW_LAMB_SKEWER, GRILLED_LAMB_SKEWER,
            RAW_BEEF_SKEWER, GRILLED_BEEF_SKEWER,
            RAW_PORK_SKEWER, GRILLED_PORK_SKEWER,
            RAW_CHICKEN_SKEWER, GRILLED_CHICKEN_SKEWER,
            GRILLED_HAIRTAIL, GRILLED_SHRIMP, GRILLED_EGGPLANT, GRILLED_GREEN_PEPPER, GRILLED_GREEN_ONION,
            GRILLED_COLD_NOODLES,
            SUAN_CAI_JIAO_ZI, XIA_REN_ZHU_ROU_XIAN_SHUI_JIAO, SAN_XIAN_XIAN_SHUI_JIAO,
            JIANG_DA_GU, JIANG_NIU_ROU,
            SOY_MILK, SOUR_TANGZI, CHA_ZI_ZHOU, SWEET_POTATO_PORRIDGE,
            EGG_SOY_PASTE, XIA_JIANG_DUN_DOU_FU, HAI_XIAN_DOU_FU_TANG, SNOW_MUSTARD_TOFU_STEW, TU_DOU_MEN_QIE_ZI,
            HAI_SHEN_DOU_FU_TANG, SU_BO_TANG,
            BAI_CAI_DOU_FU_DUN_FEN_TIAO,
            DI_GUO_JI_BOWL, DI_GUO_PAI_GU_BOWL, SHA_ZHU_CAI_BOWL,
            SUAN_CAI_DUN_GU_TOU_BOWL, ZHU_ROU_DUN_FEN_TIAO_BOWL,
            XIAO_JI_DUN_MO_GU_BOWL, SUAN_CAI_HAI_XIAN_GUO_BOWL, DA_FENG_SHOU_BOWL, DE_MO_LI_DUN_YU_BOWL,
            LA_NIU_ROU_TANG_FAN, LA_BAI_CAI_CHAO_FAN, LA_BAI_CAI_TANG_FAN,
            DA_JIANG_TANG, SHEN_JI_TANG, BUCKWHEAT_COLD_NOODLES, DOG_BAO_PICKLES, BIBIMBAP,
            JIA_XIAN_HUANG_GUA_PAO_CAI, MING_TAI_YU_SI,
            DI_GUO_JI, DI_GUO_PAI_GU, SHA_ZHU_CAI, DA_FENG_SHOU,
            SUAN_CAI_DUN_GU_TOU, ZHU_ROU_DUN_FEN_TIAO,
            XIAO_JI_DUN_MO_GU, SUAN_CAI_HAI_XIAN_GUO, DE_MO_LI_DUN_YU, PEN_MI_FAN
    );

    /** Items that intentionally stay out of the creative tab. */
    public static final List<Supplier<? extends Item>> HIDDEN_CREATIVE_ITEMS =
            List.of(CREATIVE_VAT, SOUL_CABBAGE);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    private static Map<String, Supplier<Item>> storageBlockItems() {
        Map<String, Supplier<Item>> map = new LinkedHashMap<>();
        for (String id : StorageBlockIds.CRATE_IDS) {
            map.put(id, blockItem(id, () -> ModBlocks.CRATES.get(id).get()));
        }
        for (String id : StorageBlockIds.SACK_IDS) {
            map.put(id, blockItem(id, () -> ModBlocks.SACKS.get(id).get()));
        }
        return Collections.unmodifiableMap(map);
    }

    private static Supplier<Item> blockItem(String id, Supplier<? extends Block> block) {
        return regItem(id, properties -> new BlockItem(block.get(), properties), new Item.Properties());
    }

    private static Item.Properties jacketProperties() {
        return new Item.Properties();
    }

    private static Item.Properties malletProperties() {
        return new Item.Properties().stacksTo(1).durability(WoodenMalletItem.DURABILITY);
    }

    private static Map<DyeColor, Supplier<Item>> ginghamTableclothItems() {
        Map<DyeColor, Supplier<Item>> map = new LinkedHashMap<>();
        for (DyeColor color : DyeColor.values()) {
            String id = color.getName() + "_gingham_tablecloth";
            map.put(color, blockItem(id, () -> ModBlocks.GINGHAM_TABLECLOTHS.get(color).get()));
        }
        return Collections.unmodifiableMap(map);
    }

    private static List<Supplier<? extends Item>> blockTabItems() {
        List<Supplier<? extends Item>> list = new ArrayList<>();
        list.add(VAT);
        list.add(WOODEN_MORTAR);
        list.add(GRILL_RACK);
        list.add(GRILL_CLAMP);
        list.add(GRILL_MASTER_BANDANA);
        list.add(BIG_STOVE);
        list.add(GRILL_STOVE);
        list.add(CORN_SKEWER);
        list.add(CHILI_SKEWER);
        list.addAll(STORAGE_BLOCK_ITEMS.values());
        list.addAll(BUILDING_BLOCK_ITEMS);
        list.addAll(GINGHAM_TABLECLOTH_ITEMS.values());
        return List.copyOf(list);
    }

    private static <I extends Item> Supplier<I> regItem(String id,
            Function<Item.Properties, ? extends I> factory,
            Item.Properties properties) {
        return ITEMS.register(id, () -> factory.apply(properties));
    }

    private static Supplier<Item> simple(String id) {
        return regItem(id, Item::new, new Item.Properties());
    }

    private static Supplier<Item> seasoningBowl(String id) {
        return regItem(id, Item::new, new Item.Properties()
                .craftRemainder(Items.BOWL));
    }

    private static Supplier<Item> selfSeeding(String id, Supplier<? extends Block> crop) {
        return regItem(id,
                properties -> new ItemNameBlockItem(crop.get(), properties),
                new Item.Properties());
    }

    private static Supplier<Item> selfSeedingFood(String id, Supplier<? extends Block> crop,
            int nutrition, float saturation) {
        return regItem(id,
                properties -> new ItemNameBlockItem(crop.get(), properties),
                new Item.Properties().food(stats(nutrition, saturation).build()));
    }

    /** 使用 ItemNameBlockItem 让种子保留独立于作物的翻译键。 */
    private static Supplier<Item> seeds(String id, Supplier<? extends Block> crop) {
        return regItem(id, properties -> new ItemNameBlockItem(crop.get(), properties), new Item.Properties());
    }

    private static Supplier<Item> food(String id, int nutrition, float saturation) {
        return regItem(id, Item::new,
                new Item.Properties().food(stats(nutrition, saturation).build()));
    }

    private static Supplier<Item> bowlFood(String id, int nutrition, float saturation) {
        return regItem(id, properties -> new ConsumableItem(properties, false), new Item.Properties()
                .craftRemainder(Items.BOWL)
                .food(stats(nutrition, saturation).build()));
    }

    private static Supplier<Item> feastItem(String id, Supplier<? extends Block> block) {
        return regItem(id, properties -> new BlockItem(block.get(), properties),
                new Item.Properties().stacksTo(1));
    }

    private static Supplier<Item> brassBowlFood(String id, int nutrition, float saturation) {
        return ITEMS.register(id, () -> new ConsumableItem(new Item.Properties()
                .craftRemainder(BRASS_BOWL.get())
                .food(stats(nutrition, saturation).build()), false));
    }

    private static FoodProperties.Builder stats(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation);
    }

    /** 原版饱和度点数等于营养值乘以饱和度系数的两倍。 */
    private static FoodProperties.Builder statsWithSaturationPoints(int nutrition, float saturationPoints) {
        return stats(nutrition, saturationPoints / (nutrition * 2.0F));
    }
}
