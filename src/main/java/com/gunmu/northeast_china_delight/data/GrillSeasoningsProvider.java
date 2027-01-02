package com.gunmu.northeast_china_delight.data;

import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoning;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoning.EffectEntry;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class GrillSeasoningsProvider implements DataProvider {
    private final PackOutput.PathProvider paths;

    GrillSeasoningsProvider(PackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, GrillSeasoningManager.DIRECTORY);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        List<GrillSeasoning> entries = List.of(
                seasoning("salt", tag("forge:foods/seasonings/salt"), 0xF0F0EC, 1, 0.2F, List.of()),
                seasoning("cumin", Ingredient.of(ModItems.CUMIN.get()), 0xC89648, 1, 0.3F, List.of()),
                seasoning("chili_powder", Ingredient.of(ModItems.CHILI_POWDER.get()), 0xC83C28, 1, 0.2F,
                        List.of(effect(new ResourceLocation(MODID, "warmth"), 200, 0, 1.0F))),
                seasoning("pepper_powder", Ingredient.of(ModItems.PEPPER_POWDER.get()), 0x7A4B3A, 1, 0.2F, List.of()),
                seasoning("pepper_salt", Ingredient.of(ModItems.PEPPER_SALT.get()), 0xB8A682, 2, 0.3F, List.of()),
                seasoning("sugar", Ingredient.of(Items.SUGAR), 0xFFF8F0, 1, 0.2F, List.of()),
                seasoning("vinegar",
                        CompoundIngredient.of(tag("forge:foods/seasonings/vinegar"),
                                Ingredient.of(ModItems.VINEGAR.get())),
                        0x5B3525, 1, 0.2F,
                        List.of(effect(new ResourceLocation(MODID, "refreshing"), 200, 0, 1.0F))),
                seasoning("cooking_oil",
                        CompoundIngredient.of(tag("forge:foods/seasonings/vegetable_oil"),
                                Ingredient.of(ForgeRegistries.ITEMS.getValue(new ResourceLocation(MODID, "cooking_oil")))),
                        0xE8B93C, 1, 0.4F, List.of()),
                seasoning("chili_oil",
                        CompoundIngredient.of(tag("forge:foods/seasonings/chili_oil"),
                                Ingredient.of(ForgeRegistries.ITEMS.getValue(new ResourceLocation(MODID, "chili_oil")))),
                        0xD1421E, 2, 0.4F,
                        List.of(effect(new ResourceLocation(MODID, "warmth"), 300, 0, 1.0F))),
                seasoning("soy_sauce",
                        CompoundIngredient.of(tag("forge:foods/seasonings/soy_sauce"),
                                Ingredient.of(ModItems.SOY_SAUCE.get())),
                        0x4A291C, 1, 0.3F, List.of())
        );

        List<CompletableFuture<?>> futures = new ArrayList<>(entries.size());
        for (GrillSeasoning entry : entries) {
            Path target = paths.json(entry.id());
            futures.add(DataProvider.saveStable(output, entry.toJson(), target));
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Northeast China Delight Grill Seasonings";
    }

    private static GrillSeasoning seasoning(String name, Ingredient ingredient, int color,
            int nutrition, float saturation, List<EffectEntry> effects) {
        ResourceLocation id = new ResourceLocation(MODID, name);
        return new GrillSeasoning(id, ingredient, color, nutrition, saturation, effects,
                "seasoning." + MODID + "." + name);
    }

    private static EffectEntry effect(ResourceLocation id, int duration, int amplifier, float chance) {
        return new EffectEntry(id, duration, amplifier, chance);
    }

    private static Ingredient tag(String name) {
        return Ingredient.of(TagKey.create(Registries.ITEM, new ResourceLocation(name)));
    }
}
