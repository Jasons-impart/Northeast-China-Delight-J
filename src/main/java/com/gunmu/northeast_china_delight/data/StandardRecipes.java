package com.gunmu.northeast_china_delight.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

final class StandardRecipes extends RecipeWriter {
    StandardRecipes(Consumer<FinishedRecipe> output) {
        super(output);
    }

    void generate() {
        ModBlocks.CRATE_IDS.forEach(this::storage);
        ModBlocks.SACK_IDS.forEach(this::storage);
        for (DyeColor color : DyeColor.values()) {
            String name = color.getName();
            var cloth = crafting("building", name + "_gingham_tablecloth", 2);
            cloth.addProperty("group", "gingham_tablecloth");
            cloth.add("ingredients", ingredients(Ingredient.of(Items.WHITE_CARPET),
                    item("minecraft:" + name + "_carpet")));
            save(name + "_gingham_tablecloth", "crafting_shapeless", cloth);
        }
        for (String color : List.of("blue", "green", "red")) {
            String roof = color + "_steel_roof";
            shaped(roof + "ing", 9, "misc", List.of(" A ", "BBB"),
                    Map.of("A", item("minecraft:" + color + "_dye"), "B", Ingredient.of(Items.IRON_INGOT)));
            shaped(roof + "_slab", 6, "building", List.of("AAA"), Map.of("A", item(roof + "ing")));
            shaped(roof + "_stairs", 4, "building", List.of("A  ", "AA ", "AAA"), Map.of("A", item(roof + "ing")));
        }
        for (String crop : List.of("cucumber", "eggplant", "green_beans", "green_onion", "green_pepper",
                "green_radish", "napa_cabbage", "red_chili", "snow_mustard")) {
            String tagName = switch (crop) {
                case "green_beans" -> "green_bean";
                case "green_radish" -> "radish";
                case "red_chili" -> "chile_pepper";
                default -> crop;
            };
            shapeless(crop + "_seeds_from_" + crop, crop + "_seeds", 2, null, tag("forge:crops/" + tagName));
        }
        shapedRecipes();
        shapelessRecipes();
        processing();
        cooking();
    }

    private void storage(String block) {
        String contents = block.equals("bellflower_crate") ? "bellflower_root"
                : block.replaceFirst("_(crate|sack)$", "");
        shaped(block, 1, "building", List.of("XXX", "XXX", "XXX"), Map.of("X", item(contents)));
        shapeless(block + "_unpack", contents, 9, "misc", item(block));
    }

    private void shapedRecipes() {
        shaped("basin_stand", 1, "misc", List.of(" C ", "ABA", "A A"), Map.of("A", Ingredient.of(Items.STICK),
                "B", Ingredient.of(Items.WHITE_WOOL), "C", Ingredient.of(Items.GLASS_PANE)));
        shaped("big_iron_pot", 1, "misc", List.of(" L ", "A A", "ABA"), Map.of("L", item("big_pot_lid"),
                "A", tag("forge:ingots/iron"), "B", tag("forge:storage_blocks/iron")));
        shaped("big_pot_lid", 1, "misc", List.of(" A ", "BBB"), Map.of("A", Ingredient.of(Items.STICK),
                "B", tag("minecraft:wooden_slabs")));
        shaped("blue_brick", 8, "misc", List.of("AAA", "ABA", "AAA"), Map.of("A", Ingredient.of(Items.BRICK),
                "B", Ingredient.of(Items.WATER_BUCKET)));
        shaped("blue_brick_slab", 6, "building", List.of("AAA"), Map.of("A", item("blue_bricks")));
        shaped("blue_brick_stairs", 4, "building", List.of("A  ", "AA ", "AAA"), Map.of("A", item("blue_bricks")));
        shaped("blue_brick_wall", 6, "building", List.of("AAA", "AAA"), Map.of("A", item("blue_bricks")));
        shaped("blue_bricks", 1, "building", List.of("AA", "AA"), Map.of("A", item("blue_brick")));
        shaped("blue_tiles", 4, "building", List.of("AA", "AA"), Map.of("A", Ingredient.of(Items.BLUE_TERRACOTTA)));
        shaped("blue_tiles_from_white_tiles", "blue_tiles", 8, "building", List.of("AAA", "ABA", "AAA"),
                Map.of("A", item("white_tiles"), "B", Ingredient.of(Items.BLUE_DYE)));
        shaped("board_fence", 6, "misc", List.of("AAA", "ABA"), Map.of("A", tag("minecraft:planks"),
                "B", Ingredient.of(Items.IRON_NUGGET)));
        shaped("board_fence_gate", 1, "misc", List.of("ABA", "ABA"), Map.of("A", item("board_fence"),
                "B", tag("minecraft:planks")));
        shaped("brass_bowl", 1, "misc", List.of("A A", " A "), Map.of("A", tag("forge:plates/brass")));
        shaped("chili_skewer", 1, "misc", List.of("AOA", "AOA", "AOA"), Map.of("A", tag("forge:crops/chile_pepper"),
                "O", Ingredient.of(Items.STRING)));
        shaped("corn_skewer", 1, "misc", List.of("AOA", "AOA", "AOA"), Map.of("A", tag("forge:crops/corn"),
                "O", Ingredient.of(Items.STRING)));
        shaped("floral_jacket", 1, "equipment", List.of("A A", "AAA", "AAA"),
                Map.of("A", Ingredient.of(Items.RED_WOOL)));
        shaped("folded_quilt", 1, "misc", List.of("AAA", "A A", "AAA"), Map.of("A", tag("minecraft:wool")));
        shaped("glass_lattice_window", 4, "building", List.of("ABA", "ABA"), Map.of("A", Ingredient.of(Items.STICK),
                "B", Ingredient.of(Items.GLASS_PANE)));
        shaped("grill_rack", 1, "misc", List.of("ABA", "A A"), Map.of("A", tag("forge:ingots/iron"),
                "B", Ingredient.of(Items.IRON_BARS)));
        shaped("korean_paper_door", 3, "redstone", List.of("AA", "BB", "AA"), Map.of("A", tag("minecraft:planks"),
                "B", Ingredient.of(Items.PAPER)));
        shaped("large_basin", 1, "misc", List.of("   ", "ABA", " A "), Map.of("A", tag("forge:plates/iron"),
                "B", Ingredient.of(Items.RED_DYE)));
        shaped("large_basin_from_iron_ingots", "large_basin", 1, "misc", List.of("ABA", " A "),
                Map.of("A", tag("forge:ingots/iron"), "B", Ingredient.of(Items.RED_DYE)));
        shaped("paper_lattice_window", 4, "building", List.of("ABA", "ABA"), Map.of("A", Ingredient.of(Items.STICK),
                "B", Ingredient.of(Items.PAPER)));
        shaped("plain_door_curtain", 1, "misc", List.of("AA", "BB", "BB"), Map.of("A", Ingredient.of(Items.STICK),
                "B", tag("minecraft:wool")));
        shaped("radiator", 1, "misc", List.of("ABA", "ABA"), Map.of("A", Ingredient.of(Items.IRON_INGOT),
                "B", Ingredient.of(Items.IRON_BARS)));
        shaped("red_iron_gate", 3, "redstone", List.of("A A", "ABA", "A A"),
                Map.of("A", Ingredient.of(Items.IRON_INGOT), "B", Ingredient.of(Items.RED_DYE)));
        shaped("red_lantern", 1, "misc", List.of(" A ", "BCB", " B "), Map.of("A", Ingredient.of(Items.STRING),
                "B", item("red_paper"), "C", Ingredient.of(Items.TORCH, Items.SOUL_TORCH)));
        shaped("small_stool", 2, "misc", List.of(" A ", "B B"), Map.of("A", tag("minecraft:planks"),
                "B", Ingredient.of(Items.STICK)));
        shaped("sorghum_stalk_fence", 6, "misc", List.of("AAA", "ABA"), Map.of("A", item("corn_stalk"),
                "B", Ingredient.of(Items.STRING)));
        shaped("sorghum_stalk_gate", 1, "misc", List.of("ABA", "ABA"), Map.of("A", item("sorghum_stalk_fence"),
                "B", item("corn_stalk")));
        shaped("sour_dough", 1, "misc", List.of("##", "##"), Map.of("#", item("sour_corn_kernels")));
        shaped("unfired_vat_blank", 1, "misc", List.of("# #", "# #", "###"),
                Map.of("#", Ingredient.of(Items.CLAY_BALL)));
        shaped("white_tiles", 4, "building", List.of("AA", "AA"), Map.of("A", Ingredient.of(Items.WHITE_TERRACOTTA)));
        shaped("wooden_mallet", 1, "equipment", List.of("BAB", "BAB", " C "), Map.of("A", tag("minecraft:planks"),
                "B", tag("minecraft:logs"), "C", Ingredient.of(Items.STICK)));
        shaped("wooden_mortar", 1, "misc", List.of("A A", "AAA", " A "), Map.of("A", tag("minecraft:planks")));
    }

    private void shapelessRecipes() {
        shapeless("bibimbap", 1, item("brass_bowl"), tag("forge:cooked_rice"), tag("forge:crops/carrot"),
                tag("forge:eggs"), Ingredient.of(Items.DRIED_KELP), tag("forge:foods/kimchi"),
                tag("forge:foods/seasonings/chili_sauce"));
        shapeless("blood_sausage", 1, item("pork_intestine"), item("pig_blood"));
        shapeless("buckwheat_noodles", 1, tag("forge:crops/buckwheat"), Ingredient.of(Items.WATER_BUCKET));
        shapeless("chili_sauce", 1, tag("forge:crops/chile_pepper"), tag("forge:crops/chile_pepper"),
                tag("forge:foods/seasonings/salt"), Ingredient.of(Items.BOWL));
        shapeless("corn_kernels", "corn_seeds", 2, "misc", tag("forge:crops/corn"));
        shapeless("dip_veggie_platter", 1, item("soy_paste"), tag("forge:crops/cucumber"),
                tag("forge:crops/napa_cabbage"), tag("forge:foods/dried_tofu"), tag("forge:crops/green_pepper"),
                tag("forge:crops/tomato"), tag("forge:crops/green_onion"), tag("forge:crops/carrot"));
        shapeless("dog_bao_pickles", 1, item("bellflower_root"), item("brass_bowl"), tag("forge:sugar"),
                tag("forge:foods/seasonings/salt"), tag("forge:foods/seasonings/chili_sauce"));
        shapeless("kang_wall_flower", 2, Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER),
                tag("minecraft:planks"), Ingredient.of(Items.CYAN_DYE), Ingredient.of(Items.RED_DYE));
        shapeless("kang_wall_fret", 2, Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER),
                tag("minecraft:planks"), Ingredient.of(Items.RED_DYE));
        shapeless("kang_wall_landscape", 2, Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER),
                tag("minecraft:planks"), Ingredient.of(Items.GREEN_DYE), Ingredient.of(Items.BROWN_DYE));
        shapeless("mung_bean_sheet_salad", 1, Ingredient.of(Items.BOWL), item("mung_bean_sheet"),
                tag("forge:foods/seasonings/peanut_butter"), tag("forge:crops/cucumber"), tag("forge:crops/tomato"));
        shapeless("northeast_rice_wrap", 1, tag("forge:crops/cabbage"), tag("forge:cooked_rice"),
                item("steamed_egg_soy_paste"), Ingredient.of(Items.BAKED_POTATO));
        shapeless("peanut_potato_salad", 1, tag("forge:crops/cucumber"), tag("forge:crops/potato"),
                tag("forge:foods/dried_tofu"), tag("forge:sugar"), tag("forge:foods/seasonings/salt"),
                tag("forge:crops/chile_pepper"), item("roasted_peanuts"), Ingredient.of(Items.BOWL));
        shapeless("pickled_veggie_salad", 1, tag("forge:foods/pickles"), tag("forge:foods/pickles"),
                tag("forge:foods/pickles"), Ingredient.of(Items.BOWL), tag("forge:foods/seasonings/white_vinegar"),
                tag("forge:foods/seasonings/chili_oil"));
        shapeless("pillow", 1, tag("minecraft:wool"), item("buckwheat"));
        shapeless("raw_sausage", 1, item("pork_intestine"), tag("forge:raw_pork"));
        shapeless("red_paper", 2, Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER),
                Ingredient.of(Items.RED_DYE));
        shapeless("rice_sausage", 1, item("pork_intestine"), item("pig_blood"), tag("forge:crops/rice"));
        shapeless("shredded_pollack", 1, item("farmersdelight:cod_slice"), item("farmersdelight:cod_slice"),
                tag("forge:foods/seasonings/salt"), tag("forge:sugar"), tag("forge:foods/seasonings/chili_sauce"),
                item("brass_bowl"), tag("forge:crops/green_pepper"));
        shapeless("smoked_meat_platter", 1, Ingredient.of(Items.BOWL), item("red_sausage"), item("smoked_pork_hock"),
                item("smoked_pig_liver"), item("braised_pork_bone_sauce"), item("braised_beef_sauce"));
        shapeless("stuffed_cucumber_pickle", 1, item("brass_bowl"), item("pickled_cucumber"),
                tag("forge:foods/kimchi"), tag("forge:crops/onion"), tag("forge:foods/seasonings/salt"));
    }

    private void processing() {
        heat("campfire_cooking", "baked_sweet_potato", "food", 600, 0.35, tag("forge:crops/sweet_potato"));
        heat("smelting", "baked_sweet_potato", "food", 200, 0.35, tag("forge:crops/sweet_potato"));
        heat("smoking", "baked_sweet_potato", "food", 100, 0.35, tag("forge:crops/sweet_potato"));
        stonecut("blue_brick_slab", 2, item("blue_bricks"));
        stonecut("blue_brick_stairs", 1, item("blue_bricks"));
        stonecut("blue_brick_wall", 1, item("blue_bricks"));
        stonecut("blue_tiles", 1, Ingredient.of(Items.BLUE_TERRACOTTA));
        heat("smoking", "red_sausage", "food", 100, 0.35, item("raw_sausage"));
        heat("smoking", "smoked_pig_liver", "food", 100, 0.35, item("pig_liver"));
        heat("smoking", "smoked_pork_hock", "food", 100, 0.35, item("pork_hock"));
        heat("smoking", "sweet_potato_starch", "food", 100, 0.1, item("wet_starch_dough"));
        heat("smelting", "vat", "misc", 200, 0.35, item("unfired_vat_blank"));
        stonecut("white_tiles", 1, Ingredient.of(Items.WHITE_TERRACOTTA));
    }

    private void cooking() {
        cook("animal_oil", "misc", 220, 0.45, "minecraft:glass_bottle", item("pork_fat"), item("pork_fat"));
        cook("borscht", "meals", 340, 1.65, "minecraft:bowl", tag("forge:raw_beef"), tag("forge:crops/cabbage"),
                tag("forge:crops/potato"), tag("forge:crops/tomato"), tag("forge:crops/onion"),
                item("farmersdelight:tomato_sauce"));
        cook("braised_beef_sauce", "meals", 320, 1.4, null, Ingredient.of(Items.BEEF),
                tag("forge:foods/seasonings/soy_sauce"), tag("forge:sugar"));
        cook("braised_eggplant_potato", "meals", 240, 0.85, "minecraft:bowl", tag("forge:crops/potato"),
                tag("forge:crops/eggplant"), tag("forge:crops/green_onion"), tag("forge:foods/soy_paste"));
        cook("braised_hairtail", "meals", 280, 1.15, "minecraft:bowl", item("hairtail"), item("hairtail"),
                tag("forge:foods/seasonings/soy_sauce"), tag("forge:sugar"));
        cook("braised_pork_bone_sauce", "meals", 300, 1.3, null, tag("forge:foods/seasonings/soy_sauce"),
                item("pork_ribs"));
        cook("braised_pork_hock", "meals", 320, 1.5, "minecraft:bowl", tag("forge:foods/seasonings/soy_sauce"),
                item("pork_hock"), tag("forge:crops/cabbage"));
        cook("braised_pork_ribs", "meals", 300, 1.4, "minecraft:bowl", item("pork_ribs"), item("pork_ribs"),
                tag("forge:crops/potato"), tag("forge:foods/seasonings/soy_sauce"), tag("forge:sugar"));
        cook("braised_pork_strips", "meals", 280, 1.1, "minecraft:bowl", tag("forge:foods/seasonings/soy_sauce"),
                tag("forge:raw_pork"));
        cook("braised_sea_cucumber_scallion", "meals", 320, 1.6, "minecraft:bowl", tag("forge:crops/green_onion"),
                tag("forge:foods/sea_cucumber"), tag("forge:foods/sea_cucumber"),
                tag("forge:foods/seasonings/soy_sauce"));
        cook("buckwheat_cold_noodles", "meals", 260, 1.2, "brass_bowl", item("buckwheat_noodles"),
                tag("forge:foods/seasonings/vinegar"), tag("forge:foods/kimchi"),
                item("farmersdelight:cooked_chicken_cuts"), tag("forge:sugar"), tag("forge:eggs"));
        cook("cabbage_tofu_vermicelli_stew", "meals", 260, 0.9, "minecraft:bowl", tag("forge:crops/napa_cabbage"),
                tag("forge:foods/tofu"), tag("forge:foods/vermicelli"));
        cook("candied_peanuts", "misc", 180, 0.45, null, tag("forge:sugar"), item("roasted_peanuts"),
                item("roasted_peanuts"));
        cook("candied_sweet_potato", "meals", 240, 0.85, "minecraft:bowl", tag("forge:sugar"), tag("forge:sugar"),
                tag("forge:foods/seasonings/cooking_oil"), tag("forge:crops/sweet_potato"),
                tag("forge:crops/sweet_potato"));
        cook("chili_oil", "misc", 180, 0.45, "minecraft:glass_bottle", tag("forge:foods/seasonings/cooking_oil"),
                tag("forge:crops/chile_pepper"), tag("forge:crops/chile_pepper"));
        cook("corn_fritter", "misc", 220, 0.8, null, tag("forge:seeds/corn"), tag("forge:seeds/corn"), tag("forge:sugar"),
                tag("forge:foods/seasonings/cooking_oil"), tag("forge:foods/starch"));
        cook("crispy_pork_strips", "meals", 260, 1.15, "minecraft:bowl", tag("forge:raw_pork"),
                tag("forge:crops/green_pepper"), tag("forge:foods/seasonings/cooking_oil"),
                tag("forge:foods/seasonings/salt"));
        cook("crushed_corn_porridge", "meals", 240, 0.75, "minecraft:bowl", tag("forge:seeds/corn"),
                Ingredient.of(Items.WATER_BUCKET), tag("forge:crops/red_bean"));
        cook("cured_pork_bean_stew", "meals", 280, 1.1, "minecraft:bowl", tag("forge:foods/salted_meat"),
                tag("forge:crops/green_bean"), tag("forge:crops/green_bean"));
        cook("dried_tofu", "meals", 200, 0.4, null, tag("forge:foods/soy_milk"));
        cook("dry_fried_hairtail", "meals", 260, 1.1, "minecraft:bowl", tag("forge:foods/seasonings/cooking_oil"),
                item("hairtail"), item("hairtail"), tag("forge:foods/starch"), tag("forge:foods/seasonings/salt"));
        cook("ginseng_chicken_soup", "meals", 340, 1.8, "brass_bowl", tag("forge:crops/ginseng"),
                Ingredient.of(Items.CHICKEN), tag("forge:crops/rice"), tag("forge:foods/seasonings/salt"),
                Ingredient.of(Items.WATER_BUCKET));
        cook("hazelnut_sugar_fire_bun", "misc", 220, 0.75, null, item("hazelnut"), item("hazelnut"), tag("forge:sugar"),
                tag("forge:dough/wheat"), tag("forge:foods/seasonings/cooking_oil"));
        cook("kimchi_fried_rice", "meals", 260, 1.25, "brass_bowl", tag("forge:foods/kimchi"), tag("forge:raw_pork"),
                tag("forge:cooked_rice"), tag("forge:eggs"));
        cook("kimchi_pancake", "misc", 240, 0.95, null, tag("forge:foods/kimchi"), tag("forge:crops/green_onion"),
                tag("forge:foods/starch"), tag("forge:foods/starch"), tag("forge:foods/seasonings/cooking_oil"));
        cook("kimchi_tofu_soup", "meals", 280, 1.2, "brass_bowl", tag("forge:foods/kimchi"), tag("forge:foods/tofu"),
                tag("forge:foods/bean_sprouts"), tag("forge:crops/green_pepper"), Ingredient.of(Items.WATER_BUCKET));
        cook("new_style_crispy_pork", "meals", 280, 1.2, "minecraft:bowl", Ingredient.of(Items.PORKCHOP),
                tag("forge:foods/seasonings/cooking_oil"), tag("forge:foods/starch"),
                item("farmersdelight:tomato_sauce"));
        cook("old_style_crispy_pork", "meals", 280, 1.25, "minecraft:bowl", Ingredient.of(Items.PORKCHOP),
                tag("forge:foods/seasonings/cooking_oil"), tag("forge:foods/starch"), tag("forge:sugar"),
                tag("forge:foods/seasonings/white_vinegar"));
        cook("peanut_songpyeon", "misc", 180, 0.45, null, tag("forge:crops/rice"), item("roasted_peanuts"),
                tag("forge:sugar"));
        cook("pepper_dried_tofu", "meals", 220, 0.75, "minecraft:bowl", tag("forge:crops/green_pepper"),
                tag("forge:foods/dried_tofu"), tag("forge:foods/dried_tofu"), tag("forge:foods/starch"));
        cook("pickled_cucumber_pork_stirfry", "meals", 220, 0.85, "minecraft:bowl",
                tag("northeast_china_delight:pickled_cucumbers"), tag("forge:raw_pork"),
                tag("forge:foods/seasonings/cooking_oil"));
        cook("potato_pancake", "misc", 220, 0.8, null, tag("forge:crops/potato"), tag("forge:crops/potato"),
                tag("forge:foods/starch"), tag("forge:foods/seasonings/cooking_oil"),
                tag("forge:foods/seasonings/chili_sauce"));
        cook("red_bean_songpyeon", "misc", 180, 0.45, null, tag("forge:crops/rice"), tag("forge:foods/red_bean_paste"));
        cook("roasted_peanuts", "misc", 160, 0.4, null, tag("forge:crops/peanut"), tag("forge:crops/peanut"));
        cookAs("salt_from_water_basin", "salt", 4, "misc", 200, 0.35, null, item("water_basin"));
        cook("salted_fish_flatbread", "meals", 260, 1.0, null, tag("forge:foods/salted_fish"),
                tag("forge:foods/salted_fish"), tag("forge:dough/wheat"), tag("forge:dough/wheat"));
        cook("sauerkraut_crackling_dumpling", "meals", 260, 1.2, null, tag("forge:foods/sauerkraut"),
                tag("forge:dough/wheat"), tag("forge:raw_pork"), tag("forge:foods/cracklings"));
        cook("sauerkraut_fried_vermicelli", "meals", 220, 0.7, "minecraft:bowl", tag("forge:foods/sauerkraut"),
                tag("forge:foods/vermicelli"), tag("forge:foods/seasonings/animal_oil"));
        cook("sea_cucumber_tofu_soup", "meals", 280, 1.25, "minecraft:bowl", tag("forge:foods/sea_cucumber"),
                tag("forge:foods/tofu"));
        cook("seafood_tofu_soup", "meals", 260, 1.1, "minecraft:bowl", tag("forge:foods/shrimp"), tag("forge:foods/tofu"),
                tag("forge:crops/green_pepper"), tag("forge:foods/seasonings/fish_sauce"));
        cook("shrimp_paste_scrambled_egg", "meals", 200, 0.75, "minecraft:bowl",
                tag("forge:foods/seasonings/shrimp_paste"), tag("forge:eggs"), tag("forge:crops/green_pepper"));
        cook("shrimp_paste_tofu_stew", "meals", 240, 0.85, "minecraft:bowl", tag("forge:foods/seasonings/shrimp_paste"),
                tag("forge:foods/tofu"), tag("forge:crops/napa_cabbage"));
        cook("shrimp_pork_dumpling", "misc", 280, 1.3, null, tag("forge:foods/shrimp"), tag("forge:raw_pork"),
                tag("forge:crops/napa_cabbage"), tag("forge:dough/wheat"));
        cook("snow_mustard_tofu_stew", "meals", 240, 0.95, "minecraft:bowl", item("pickled_snow_mustard"),
                tag("forge:foods/tofu"), tag("forge:foods/seasonings/salt"));
        cook("snowy_bean_paste", "misc", 240, 0.9, null, tag("forge:foods/red_bean_paste"), tag("forge:sugar"),
                tag("forge:eggs"), tag("forge:foods/starch"), tag("forge:foods/seasonings/animal_oil"));
        cook("sour_noodle_soup", "meals", 180, 0.55, "minecraft:bowl", item("sour_dough"),
                Ingredient.of(Items.WATER_BUCKET));
        cook("soy_paste_chunk", "meals", 240, 0.6, null, tag("forge:crops/soybean"), tag("forge:crops/soybean"),
                tag("forge:crops/soybean"), tag("forge:crops/soybean"), tag("forge:crops/soybean"),
                tag("forge:crops/soybean"));
        cook("soy_paste_soup", "meals", 200, 0.65, "brass_bowl", item("soy_paste"), Ingredient.of(Items.WATER_BUCKET),
                tag("forge:foods/tofu"));
        cook("spicy_beef_soup", "meals", 320, 1.5, "brass_bowl", tag("forge:foods/kimchi"),
                Ingredient.of(Items.WATER_BUCKET), tag("forge:raw_beef"), tag("forge:foods/bean_sprouts"));
        cookAs("steamed_steamed_egg_soy_paste", "steamed_egg_soy_paste", 1, "meals", 200, 0.65, "minecraft:bowl",
                tag("forge:crops/green_pepper"), tag("forge:eggs"), item("soy_paste"));
        cook("sticky_bean_bun", "misc", 240, 0.8, null, tag("forge:flours/corn"), tag("forge:flours/corn"),
                tag("forge:foods/red_bean_paste"));
        cook("sweet_potato_porridge", "meals", 240, 0.8, "minecraft:bowl", tag("forge:crops/sweet_potato"),
                Ingredient.of(Items.WATER_BUCKET), tag("forge:crops/rice"));
        cook("three_delicacy_dumpling", "misc", 280, 1.35, null, tag("forge:crops/cucumber"), tag("forge:eggs"),
                tag("forge:foods/shrimp"), item("wood_ear"), tag("forge:dough/wheat"));
        cook("three_fresh_veggies", "meals", 260, 1.0, "minecraft:bowl", tag("forge:crops/potato"),
                tag("forge:crops/eggplant"), tag("forge:crops/green_pepper"));
        cook("tiger_salad", "misc", 160, 0.5, null, tag("forge:crops/green_pepper"), tag("forge:crops/green_onion"),
                tag("forge:foods/seasonings/soy_sauce"), tag("forge:crops/cucumber"),
                tag("forge:foods/seasonings/vinegar"));
        cookAs("tofu_from_soy_milk", "tofu", 1, "meals", 180, 0.4, null, tag("forge:foods/soy_milk"),
                tag("forge:foods/seasonings/white_vinegar"));
        cook("vermicelli", "misc", 220, 0.5, null, tag("forge:foods/starch"), tag("forge:foods/starch"),
                tag("forge:foods/starch"), tag("forge:foods/starch"), tag("forge:foods/seasonings/salt"),
                Ingredient.of(Items.WATER_BUCKET));
    }

    private void shaped(String id, int count, String category, List<String> pattern, Map<String, Ingredient> key) {
        shaped(id, id, count, category, pattern, key);
    }

    private void shaped(String id, String result, int count, String category, List<String> pattern,
            Map<String, Ingredient> key) {
        var data = crafting(category, result, count);
        var rows = new JsonArray();
        pattern.forEach(rows::add);
        data.add("pattern", rows);
        var keys = new JsonObject();
        key.forEach((symbol, ingredient) -> keys.add(symbol, ingredient.toJson()));
        data.add("key", keys);
        save(id, "crafting_shaped", data);
    }

    private void shapeless(String result, int count, Ingredient... inputs) {
        shapeless(result, result, count, "misc", inputs);
    }

    private void shapeless(String id, String result, int count, @Nullable String category, Ingredient... inputs) {
        var data = crafting(category, result, count);
        data.add("ingredients", ingredients(inputs));
        save(id, "crafting_shapeless", data);
    }

    private JsonObject crafting(@Nullable String category, String result, int count) {
        var data = new JsonObject();
        if (category != null) {
            data.addProperty("category", category);
        }
        data.add("result", stack(result, count));
        return data;
    }

    private void heat(String type, String result, String category, int ticks, double xp, Ingredient input) {
        var data = crafting(category, result, 1);
        data.addProperty("cookingtime", ticks);
        data.addProperty("experience", xp);
        data.add("ingredient", input.toJson());
        save(result + "_from_" + type, type, data);
    }

    private void stonecut(String result, int count, Ingredient input) {
        var data = new JsonObject();
        data.addProperty("result", itemId(result).toString());
        data.addProperty("count", count);
        data.add("ingredient", input.toJson());
        save(result + "_from_stonecutting", "stonecutting", data);
    }

    private void cook(String result, String tab, int cookingTime, double xp, @Nullable String container,
            Ingredient... inputs) {
        cookAs(result, result, 1, tab, cookingTime, xp, container, inputs);
    }

    private void cookAs(String id, String result, int count, String tab, int cookingTime, double xp,
            @Nullable String container, Ingredient... inputs) {
        var data = new JsonObject();
        data.addProperty("recipe_book_tab", tab);
        data.addProperty("cookingtime", cookingTime);
        data.addProperty("experience", xp);
        data.add("ingredients", ingredients(inputs));
        if (container != null) {
            data.add("container", stack(container, 1));
        }
        data.add("result", stack(result, count));
        save("cooking/" + id, "farmersdelight:cooking", data);
    }
}
