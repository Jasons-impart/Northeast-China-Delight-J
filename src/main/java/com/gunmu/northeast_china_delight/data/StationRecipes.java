package com.gunmu.northeast_china_delight.data;

import com.google.gson.JsonObject;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class StationRecipes extends RecipeWriter {
    StationRecipes(Consumer<FinishedRecipe> output) {
        super(output);
    }

    void generate() {
        bigPotRecipes();
        poundingRecipes();
        vatRecipes();
        grillRecipes();
    }

    private void bigPotRecipes() {
        bigPot("chicken_mushroom_stew", 440, 2.5, Ingredient.of(Items.CHICKEN), item("hazel_mushroom"),
                item("hazel_mushroom"), tag("forge:foods/vermicelli"), tag("forge:crops/napa_cabbage"),
                tag("forge:crops/potato"));
        bigPot("demoli_fish_stew", 520, 3.5, tag("forge:raw_fishes"), tag("forge:foods/tofu"),
                tag("forge:foods/vermicelli"), tag("forge:crops/napa_cabbage"), tag("forge:mushrooms"),
                tag("forge:raw_pork"));
        bigPot("ground_pot_chicken", 460, 3.0, Ingredient.of(Items.CHICKEN), tag("forge:crops/potato"),
                tag("forge:dough/wheat"), tag("forge:dough/wheat"), tag("forge:crops/green_bean"),
                CompoundIngredient.of(item("soy_sauce_jar"), item("soy_sauce")));
        bigPot("ground_pot_ribs", 480, 3.0, item("pork_ribs"), tag("forge:crops/green_bean"), tag("forge:crops/potato"),
                tag("forge:dough/wheat"), tag("forge:dough/wheat"), tag("forge:crops/green_onion"));
        bigPot("harvest_stew", 580, 4.0, item("pork_ribs"), tag("forge:crops/green_bean"), tag("forge:crops/corn"),
                tag("forge:crops/potato"), tag("forge:crops/eggplant"), tag("forge:crops/green_pepper"));
        bigPot("pork_vermicelli_stew", 440, 2.5, tag("forge:raw_pork"), tag("forge:crops/napa_cabbage"),
                tag("forge:foods/vermicelli"), tag("forge:foods/tofu"), tag("forge:crops/potato"),
                tag("forge:crops/green_onion"));
        bigPot("sauerkraut_bone_stew", 480, 3.0, tag("forge:foods/sauerkraut"), tag("forge:foods/vermicelli"),
                item("pork_ribs"), item("pork_ribs"), item("frozen_tofu"), tag("forge:crops/napa_cabbage"));
        bigPot("sauerkraut_seafood_stew", 540, 3.5, tag("forge:foods/sauerkraut"), tag("forge:foods/oyster"),
                tag("forge:foods/shrimp"), item("frozen_tofu"), tag("forge:raw_mutton"), tag("forge:raw_beef"));
        bigPot("slaughter_feast", 600, 4.0, tag("forge:foods/sauerkraut"), item("frozen_tofu"), item("blood_sausage"),
                item("pork_ribs"), tag("forge:raw_pork"), item("pork_intestine"));
        bigPot("steamed_rice", 300, 1.5, tag("forge:crops/rice"), tag("forge:crops/rice"), tag("forge:crops/rice"),
                tag("forge:crops/rice"));
    }

    private void bigPot(String dish, int cookTime, double experience, Ingredient... inputs) {
        var data = new JsonObject();
        data.add("ingredients", ingredients(inputs));
        data.add("input_fluid", fluid("minecraft:water", 1000));
        data.addProperty("cook_time", cookTime);
        data.addProperty("experience", experience);
        data.add("result", stack(dish, 1));
        data.add("container", single("large_basin"));
        station("big_pot_cooking", dish, data);
    }

    private void poundingRecipes() {
        pound("chili_powder", item("red_chili"), 3, false, single("chili_powder"));
        pound("pepper_powder", item("green_pepper"), 3, false, single("pepper_powder"));
        pound("cumin", Ingredient.of(Items.BEETROOT_SEEDS), 3, false, single("cumin"));
        pound("red_bean_paste", tag("forge:crops/red_bean"), 4, false, stack("red_bean_paste", 2));
        pound("rice_cake", item("steamed_rice"), 4, false, stack("pounded_rice_cake", 4));
        pound("wet_starch_dough", tag("forge:crops/sweet_potato"), 3, true, stack("wet_starch_dough", 2));
        pound("peanut_cake", item("roasted_peanuts"), 4, true, stack("peanut_cake", 2));
        pound("peanut_butter", item("roasted_peanuts"), 3, false, fluid("peanut_butter", 50));
        pound("corn_oil", tag("forge:seeds/corn"), 3, false, fluid("vegetable_oil", 50));
        pound("soybean_oil", tag("forge:crops/soybean"), 3, false, fluid("vegetable_oil", 50));
        pound("soy_milk", tag("forge:crops/soybean"), 4, true, fluid("soy_milk", 250));
    }

    private void pound(String id, Ingredient input, int hits, boolean wet, JsonObject result) {
        var data = new JsonObject();
        data.add("ingredient", input.toJson());
        data.addProperty("hits", hits);
        if (wet) {
            var water = new JsonObject();
            water.addProperty("tag", "minecraft:water");
            water.addProperty("amount", 1000);
            data.add("input_fluid", water);
        }
        data.add(result.has("fluid") ? "result_fluid" : "result_item", result);
        station("pounding", id, data);
    }

    private void vatRecipes() {
        var salt = tag("forge:foods/seasonings/salt");
        var fish = CompoundIngredient.of(tag("forge:raw_fishes"), item("hairtail"));
        var grain = CompoundIngredient.of(tag("forge:seeds/corn"), tag("forge:crops/buckwheat"));
        var bread = Ingredient.of(Items.BREAD);
        pickle("pickle", item("napa_cabbage"), "sour_cabbage");
        pickle("pickle_carrot", Ingredient.of(Items.CARROT), "pickled_carrot");
        pickle("pickle_cucumber", item("cucumber"), "pickled_cucumber");
        pickle("pickle_green_radish", item("green_radish"), "pickled_green_radish");
        pickle("pickle_snow_mustard", item("snow_mustard"), "pickled_snow_mustard");

        vat("frozen_pear", "stone", 600, tag("forge:fruits/pear")).itemResult("frozen_pear").save();
        vat("frozen_tofu", "stone", 600, tag("forge:foods/tofu")).itemResult("frozen_tofu").save();
        vat("salted_pork", "stone", 2400, tag("forge:raw_pork"), salt).itemResult("salted_pork").save();
        vat("salted_fish", "stone", 2400, fish, salt).itemResult("salted_fish").save();
        vat("spicy_pickle", "stone", 1200, item("napa_cabbage"), salt, item("chili_sauce"))
                .itemResult("spicy_cabbage").save();
        vat("fish_sauce", "stone", 4800, fish, salt, salt).fluidResult("fish_sauce", 250).save();
        vat("shrimp_paste", "stone", 4800, item("shrimp"), item("shrimp"), salt)
                .fluidResult("shrimp_paste", 250).save();
        vat("bean_sprouts", "cloth", 600, tag("forge:crops/soybean"))
                .input("minecraft:water", 1000).itemResult("bean_sprouts").save();
        vat("sour_corn", "cloth", 1200, tag("forge:seeds/corn"))
                .input("minecraft:water", 1000).itemResult("sour_corn_kernels").save();
        vat("kvass", "cloth", 1200, bread, bread, bread)
                .input("minecraft:water", 3000).fluidResult("kvass", 1500).save();
        vat("soy_paste", "cloth", 6000, item("soy_paste_chunk"), salt)
                .input("minecraft:water", 3000).fluidResult("soy_paste", 2500).itemResult("soy_residue").save();
        vat("soy_sauce", "cloth", 6000, item("soy_paste_chunk"), salt, Ingredient.of(Items.WHEAT))
                .input("minecraft:water", 3000).fluidResult("soy_sauce", 2500).itemResult("soy_residue").save();
        vat("vinegar", "cloth", 4800, item("soy_residue"), grain)
                .input("minecraft:water", 3000).fluidResult("vinegar", 2500).save();
        vat("white_vinegar", "cloth", 3600, grain, grain, grain)
                .input("sour_water", 3000).fluidResult("white_vinegar", 2500).save();
    }

    private void pickle(String id, Ingredient crop, String result) {
        vat(id, "stone", 1200, crop, tag("forge:foods/seasonings/salt"))
                .input("minecraft:water", 1000).fluidResult("sour_water", 1000).itemResult(result).save();
        vat("sour_water_" + id, "stone", 720, crop)
                .input("sour_water", 1000).fluidResult("sour_water", 1000).itemResult(result).save();
    }

    private Vat vat(String id, String seal, int ticks, Ingredient... inputs) {
        var data = new JsonObject();
        data.add("ingredients", ingredients(inputs));
        data.addProperty("seal", seal);
        data.addProperty("ferment_time", ticks);
        return new Vat(id, data);
    }

    private final class Vat {
        private final String id;
        private final JsonObject data;

        Vat(String id, JsonObject data) {
            this.id = id;
            this.data = data;
        }

        Vat input(String name, int amount) {
            data.add("input_fluid", fluid(name, amount));
            return this;
        }

        Vat fluidResult(String name, int amount) {
            data.add("result_fluid", fluid(name, amount));
            return this;
        }

        Vat itemResult(String name) {
            data.add("result_item", single(name));
            return this;
        }

        void save() {
            station("vat", id, data);
        }
    }

    private void grillRecipes() {
        var chili = CompoundIngredient.of(tag("forge:foods/seasonings/chili_sauce"),
                item("farmersdelight:tomato_sauce"), item("chili_sauce_jar"), item("chili_sauce_bottle"));
        var vinegar = CompoundIngredient.of(tag("forge:foods/seasonings/vinegar"), item("vinegar_jar"));
        var sugar = tag("forge:sugar");

        // 直架烤串（mount: skewer，占 1 位，原味直烤 + 自由调味，crossfade 过渡）
        grill("grilled_oil_edge", item("raw_oil_edge_skewer"), "skewer", "crossfade", 400, 0.35, false, true,
                stack("grilled_oil_edge", 1));
        grill("grilled_lamb_skewer", item("raw_lamb_skewer"), "skewer", "crossfade", 400, 0.35, false, true,
                stack("grilled_lamb_skewer", 1));
        grill("grilled_beef_skewer", item("raw_beef_skewer"), "skewer", "crossfade", 400, 0.35, false, true,
                stack("grilled_beef_skewer", 1));
        grill("grilled_pork_skewer", item("raw_pork_skewer"), "skewer", "crossfade", 400, 0.35, false, true,
                stack("grilled_pork_skewer", 1));
        grill("grilled_chicken_skewer", item("raw_chicken_skewer"), "skewer", "crossfade", 400, 0.35, false, true,
                stack("grilled_chicken_skewer", 1));

        // 直架/烤夹皆可（mount: any）
        grill("grilled_corn", tag("forge:crops/corn"), "any", "crossfade", 400, 0.35, false, true,
                stack("grilled_corn", 1));

        // 烤网夹菜品（mount: clamp，占 2 位，原味直烤 + 自由调味）
        grill("grilled_chicken_frame", item("chicken_frame"), "clamp", "crossfade", 400, 0.35, false, true,
                stack("grilled_chicken_frame", 1));
        grill("grilled_hairtail", item("hairtail"), "clamp", "crossfade", 400, 0.35, false, true,
                stack("grilled_hairtail", 1));
        grill("grilled_shrimp", item("shrimp"), "clamp", "crossfade", 360, 0.35, false, true,
                stack("grilled_shrimp", 1));
        grill("grilled_eggplant", item("eggplant"), "clamp", "crossfade", 400, 0.35, false, true,
                stack("grilled_eggplant", 1));
        grill("grilled_green_pepper", item("green_pepper"), "clamp", "crossfade", 360, 0.35, false, true,
                stack("grilled_green_pepper", 1));
        grill("grilled_green_onion", item("green_onion"), "clamp", "crossfade", 360, 0.35, false, true,
                stack("grilled_green_onion", 1));

        // 烤网夹特色有序配方（ordered: true：1.鸡蛋 → 2.酱 → 3.糖 → 4.醋；tint 避免片状→卷状双轮廓重影）
        grill("grilled_cold_noodles", item("cold_noodle_sheet"), "clamp", "tint", 600, 1.0, true, true,
                stack("grilled_cold_noodles", 1),
                tag("forge:eggs"), chili, sugar, vinegar);
    }

    private void grill(String id, Ingredient base, String mount, String cookVisual, int ticks, double experience,
            boolean ordered, boolean allowSeasoning, JsonObject result, Ingredient... seasonings) {
        var data = new JsonObject();
        data.add("base", base.toJson());
        data.addProperty("mount", mount);
        data.addProperty("cook_visual", cookVisual);
        data.add("seasonings", ingredients(seasonings));
        data.addProperty("ordered", ordered);
        data.addProperty("allow_seasoning", allowSeasoning);
        data.addProperty("cook_time", ticks);
        data.addProperty("experience", experience);
        data.add("result", result);
        station("grill", id, data);
    }

    private JsonObject fluid(String name, int amount) {
        var id = name.contains(":") ? new ResourceLocation(name) : new ResourceLocation(MODID, name);
        if (!ForgeRegistries.FLUIDS.containsKey(id)) {
            throw new IllegalArgumentException("Unknown recipe fluid " + id);
        }
        var fluid = new JsonObject();
        fluid.addProperty("fluid", id.toString());
        fluid.addProperty("amount", amount);
        return fluid;
    }

    private void station(String type, String name, JsonObject data) {
        save(type + "/" + name, MODID + ":" + type, data);
    }
}
