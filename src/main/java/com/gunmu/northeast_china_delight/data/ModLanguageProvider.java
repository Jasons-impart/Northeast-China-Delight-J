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
        add("config.jade.plugin_" + MODID + ".grill_stove", zh ? "烧烤炉" : "Grill Stove");
        label("jade.", "grill.slot", "烤位 %s · %s", "Slot %s · %s");
        label("jade.", "grill.steps", "已加料 %s/%s · %s", "Seasoned %s/%s · %s");
        label("jade.", "grill.next", "下一步：%s", "Next: %s");
        label("jade.", "grill.done", "烤制完成", "Ready to collect");
        label("jade.", "grill.plain", "直接烤制", "No seasoning needed");
        label("jade.", "grill.invalid", "没有匹配的配方", "No matching recipe");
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
