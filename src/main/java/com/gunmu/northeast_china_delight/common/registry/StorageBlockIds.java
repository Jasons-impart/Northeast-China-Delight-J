package com.gunmu.northeast_china_delight.common.registry;

import java.util.List;

/** 方块和物品共用相同的注册顺序，不依赖任一注册表的初始化。 */
final class StorageBlockIds {
    static final List<String> CRATE_IDS = List.of(
            "napa_cabbage_crate", "cucumber_crate", "green_radish_crate", "green_onion_crate",
            "eggplant_crate", "green_pepper_crate", "red_chili_crate", "green_beans_crate",
            "corn_crate", "sweet_potato_crate", "sour_cabbage_crate", "spicy_cabbage_crate",
            "pickled_cucumber_crate", "pickled_carrot_crate", "pickled_green_radish_crate", "frozen_pear_crate",
            "bellflower_crate", "snow_mustard_crate", "pickled_snow_mustard_crate"
    );

    static final List<String> SACK_IDS = List.of(
            "corn_seeds_sack", "buckwheat_sack", "soybean_sack", "red_bean_sack", "peanut_sack",
            "hazelnut_sack", "hazel_mushroom_sack", "wood_ear_sack", "ginseng_sack"
    );

    private StorageBlockIds() {
    }
}
