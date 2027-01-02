package com.gunmu.northeast_china_delight.data;

import com.google.gson.JsonParser;
import com.gunmu.northeast_china_delight.common.effect.DishEffectSettings;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

/** Source translations live outside the runtime resource sets. Only generated JSON ships. */
final class ModLanguageProvider extends LanguageProvider {
    private final String locale;

    ModLanguageProvider(PackOutput output, String locale) {
        super(output, MODID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        boolean zh = locale.equals("zh_cn");
        try (var reader = Files.newBufferedReader(ModDataGenerators.input("lang/" + locale + ".json"))) {
            var base = JsonParser.parseReader(reader).getAsJsonObject();
            base.entrySet().forEach(entry -> add(entry.getKey(), entry.getValue().getAsString()));
            add(FluidRegistryHelper.EMPTY_JAR.get(), zh ? "空调料罐" : "Empty Seasoning Jar");
            for (var f : FluidRegistryHelper.families()) {
                String name = base.get("fluid_type." + MODID + "." + f.source().getId().getPath()).getAsString();
                if (!base.has(f.block().get().getDescriptionId())) {
                    add(f.block().get(), name);
                }
                add(f.bucket().get(), name + (zh ? "桶" : " Bucket"));
                add(f.jar().get(), zh ? "小罐" + name : "Small Jar of " + name);
                if (!base.has(f.bottle().get().getDescriptionId())) {
                    add(f.bottle().get(), zh ? "瓶装" + name : "Bottle of " + name);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        for (var effect : DishEffectSettings.ALL) {
            label("effect.", effect.id(), effect.zh(), effect.en());
        }
        label("tag.item.", "dishes.greasy", "油腻菜肴", "Greasy Dishes");
        label("tag.item.", "dishes.refreshing", "爽口菜肴", "Refreshing Dishes");
        label("tag.item.", "dishes.balanced", "均衡菜肴", "Balanced Dishes");
        label("tag.item.", "dishes.feast", "碗装大盆菜", "Feast Servings");
        label("tag.item.", "dishes.warmth", "温暖菜肴", "Warming Dishes");
        label("tag.item.", "dishes.brief_warmth", "短效温暖菜肴", "Brief Warmth Dishes");
        label("tag.item.", "dishes.slowing", "缓慢菜肴", "Slowing Dishes");
        label("tag.item.", "dishes.nourishing", "养生菜肴", "Nourishing Dishes");
        label("tag.item.", "dishes.regeneration", "再生菜肴", "Regeneration Dishes");
        label("tag.item.", "dishes.long_regeneration", "长效再生菜肴", "Extended Regeneration Dishes");
        for (int seconds = 10; seconds <= 80; seconds += 10) {
            label("tag.item.", "dishes.duration_" + seconds,
                    "菜肴效果 " + seconds + " 秒", "Dish Effects (" + seconds + "s)");
        }
        label("jei.", "info.floral_double_bed", "每侧可睡一人。用染料右键任意一格，可为整张床换色。",
                "Each side sleeps one player. Use dye on any corner to recolor the whole bed.");
        label("block.", "floral_double_bed", "东北花被双人床", "Northeast Floral Double Bed");
        label("block.", "grill_stove", "烧烤炉", "Grill Stove");
        label("item.", "cumin", "孜然", "Cumin");
        label("item.", "chili_powder", "辣椒面", "Chili Powder");
        label("item.", "pepper_powder", "花椒面", "Sichuan Pepper Powder");
        label("item.", "pepper_salt", "椒盐", "Pepper Salt");
        label("item.", "grill_clamp", "烤网夹", "Grill Clamp");
        label("tooltip.", "grill_clamp", "放在烧烤炉上占两个烤位，用来烤鱼、蔬菜、鸡架等无签食材",
                "Occupies 2 grill slots to hold fish, veggies, chicken frame and skewerless food");
        label("item.", "grill_master_bandana", "烧烤师头巾", "Grill Master Bandana");
        label("tooltip.", "grill_master_bandana", "戴在头盔栏或饰品栏，瞄准烧烤炉时在准星旁显示当前烤位状态",
                "Wear in head or Curios slot to show grill slot status beside the crosshair");
        label("message.", "grill.need_clamp", "这种食材需要先放置烤网夹", "Place a grill clamp first for this ingredient");
        label("hud.", "grill.empty_clamp", "空烤网夹", "Empty Grill Clamp");
        label("hud.", "grill.put_clamp_food", "右键放入食材", "Right-click with food");
        label("hud.", "grill.done", "已烤熟", "Cooked");
        label("hud.", "grill.wait_flip", "待翻面", "Ready to flip");
        label("hud.", "grill.flip_in", "翻面还需 %s 秒", "Flip in %ss");
        label("hud.", "grill.finish_in", "烤熟还需 %s 秒", "Ready in %ss");
        label("hud.", "grill.need_step", "待加料", "Needs ingredient");
        label("hud.", "grill.next_icon", "下一步", "Next");
        label("tooltip.", "seasoned_with", "已调味：%s", "Seasoned with: %s");
        label("item.", "raw_oil_edge_skewer", "生油边串", "Raw Oil Edge Skewer");
        label("item.", "raw_lamb_skewer", "生羊肉串", "Raw Lamb Skewer");
        label("item.", "grilled_lamb_skewer", "烤羊肉串", "Grilled Lamb Skewer");
        label("item.", "raw_beef_skewer", "生牛肉串", "Raw Beef Skewer");
        label("item.", "grilled_beef_skewer", "烤牛肉串", "Grilled Beef Skewer");
        label("item.", "raw_pork_skewer", "生五花肉串", "Raw Pork Belly Skewer");
        label("item.", "grilled_pork_skewer", "烤五花肉串", "Grilled Pork Belly Skewer");
        label("item.", "raw_chicken_skewer", "生鸡肉串", "Raw Chicken Skewer");
        label("item.", "grilled_chicken_skewer", "烤鸡肉串", "Grilled Chicken Skewer");
        label("item.", "grilled_hairtail", "烤带鱼", "Grilled Hairtail");
        label("item.", "grilled_shrimp", "烤大虾", "Grilled Shrimp");
        label("item.", "grilled_eggplant", "烤茄子", "Grilled Eggplant");
        label("item.", "grilled_green_pepper", "烤青椒", "Grilled Green Pepper");
        label("item.", "grilled_green_onion", "烤大葱", "Grilled Scallion");
        label("seasoning.", "salt", "盐", "Salt");
        label("seasoning.", "cumin", "孜然", "Cumin");
        label("seasoning.", "chili_powder", "辣椒面", "Chili Powder");
        label("seasoning.", "pepper_powder", "花椒面", "Sichuan Pepper Powder");
        label("seasoning.", "pepper_salt", "椒盐", "Pepper Salt");
        label("seasoning.", "sugar", "糖", "Sugar");
        label("seasoning.", "vinegar", "醋", "Vinegar");
        label("seasoning.", "cooking_oil", "食用油", "Cooking Oil");
        label("seasoning.", "chili_oil", "辣椒油", "Chili Oil");
        label("seasoning.", "soy_sauce", "酱油", "Soy Sauce");
        label("jei.", "grill.mount.skewer", "直接架炉（占 1 位）", "Direct on grill (1 slot)");
        label("jei.", "grill.mount.clamp", "需烤网夹（占 2 位）", "Needs grill clamp (2 slots)");
        label("jei.", "grill.mount.any", "直架或烤网夹均可", "Direct or grill clamp");
        label("jei.", "grill.seasonable", "可自由撒料", "Seasonable");
        label("jei.", "grill.time", "%s秒（每面%s秒）", "%ss (%ss per side)");
        label("jei.", "grill.experience", "%s点经验", "%s XP");
        label("tag.block.", "vat_seals", "大缸封口方块", "Vat Covers");
        label("tag.block.", "cloth_seals", "布盖", "Cloth Covers");
        label("message.", "seal.stone", "压缸石", "Stone cover");
        label("message.", "seal.cloth", "布盖", "Cloth cover");
        label("message.", "seal.any", "任意封口", "Any cover");
        label("message.", "seal.none", "敞口", "Uncovered");
        label("message.", "vat.idle", "待投料或封口", "Waiting for ingredients or cover");
        label("message.", "vat.fermenting", "发酵中", "Fermenting");
        label("message.", "vat.done", "发酵完成", "Ready to collect");
        label("message.", "grill.rejected", "当前烤位不能添加这种调料", "This seasoning does not fit the current recipe");
        label("jei.", "grill.step", "第 %s 步", "Step %s");
        label("message.", "grill.none", "无需调料", "No seasoning");
        add("container." + MODID + ".big_pot", zh ? "铁锅" : "Iron Pot");
        add("gui." + MODID + ".big_pot.fluid_empty", zh ? "空" : "Empty");
        add("gui." + MODID + ".big_pot.fluid_needed", zh ? "需要：%s (%s mB)" : "Needs: %s (%s mB)");
        add("gui." + MODID + ".big_pot.fluid_interact", zh ? "手持容器点击倒入/取出" : "Click with container to fill/drain");
        add("gui." + MODID + ".big_pot.fluid_clear", zh ? "Shift+空手点击清空" : "Shift-click empty-handed to clear");
        add("gui." + MODID + ".big_pot.served_on", zh ? "需盛装于：%s" : "Served on: %s");
        add("gui." + MODID + ".big_pot.covered", zh ? "已盖锅盖" : "Covered");
        add("gui." + MODID + ".big_pot.uncovered", zh ? "未盖锅盖" : "Uncovered");
        add("gui." + MODID + ".big_pot.heated", zh ? "已受热" : "Heated");
        add("gui." + MODID + ".big_pot.recipe_book.filter", zh ? "显示可炖煮" : "Showing Cookable");
        label("message.", "grill.ordered", "依次添加调料", "Add seasonings in order");
        label("message.", "grill.unordered", "调料顺序不限", "Season in any order");
        label("message.", "mortar.hits", "木槌右键敲击 %s 次", "Right-click with the mallet %s times");
        label("tag.item.", "vat_seals", "大缸封口物", "Vat Seals");
        label("tag.item.", "grill_seasonings", "烧烤调料", "Grill Seasonings");
        label("tag.item.", "dry_seasonings", "干调料", "Dry Seasonings");
        label("tag.item.", "fluid_bottles", "瓶装调料", "Seasoning Bottles");
        label("tag.item.", "fluid_jars", "小罐调料", "Seasoning Jars");
        label("tag.fluid.", "seasoning_fluids", "调料流体", "Seasoning Fluids");
        label("tooltip.", "cold_biomes", "%s（寒冷群系）", "%s (in cold biomes)");
        label("tooltip.", "container_capacity", "容量为 %s mB", "Capacity of %s mB");
        label("gametest.", "container_round_trip", "调料容器灌装和倒空", "Seasoning container filling and emptying");
    }

    private void label(String prefix, String key, String zh, String en) {
        add(prefix + MODID + "." + key, locale.equals("zh_cn") ? zh : en);
    }
}
