package com.gunmu.northeast_china_delight.common.crafting;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

public final class StationRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MODID);

    public static final RegistryObject<RecipeType<VatRecipe>> VAT =
            TYPES.register("vat", () -> RecipeType.simple(new ResourceLocation(MODID, "vat")));
    public static final RegistryObject<RecipeSerializer<VatRecipe>> VAT_SERIALIZER =
            SERIALIZERS.register("vat", VatRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<BigPotRecipe>> BIG_POT =
            TYPES.register("big_pot_cooking", () -> RecipeType.simple(new ResourceLocation(MODID, "big_pot_cooking")));
    public static final RegistryObject<RecipeSerializer<BigPotRecipe>> BIG_POT_SERIALIZER =
            SERIALIZERS.register("big_pot_cooking", BigPotRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<PoundRecipe>> POUND =
            TYPES.register("pounding", () -> RecipeType.simple(new ResourceLocation(MODID, "pounding")));
    public static final RegistryObject<RecipeSerializer<PoundRecipe>> POUND_SERIALIZER =
            SERIALIZERS.register("pounding", PoundRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<GrillRecipe>> GRILL =
            TYPES.register("grill", () -> RecipeType.simple(new ResourceLocation(MODID, "grill")));
    public static final RegistryObject<RecipeSerializer<GrillRecipe>> GRILL_SERIALIZER =
            SERIALIZERS.register("grill", GrillRecipe.Serializer::new);

    private StationRecipes() {
    }

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        TYPES.register(bus);
    }
}
