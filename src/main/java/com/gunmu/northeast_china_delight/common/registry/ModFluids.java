package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.item.DdDrinkItem;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Fluid families and their physical properties. */
public final class ModFluids {
    public static final FluidRegistryHelper.Family SOY_SAUCE = FluidRegistryHelper.register(
            "soy_sauce", "soy_sauce", type("soy_sauce", 1100, 1200, 0.006D,
                    "block/soy_sauce_still", "block/soy_sauce_flow", 0xFFFFFFFF), 4, 1, 6);

    public static final FluidRegistryHelper.Family SOY_PASTE = FluidRegistryHelper.register(
            "soy_paste", "soy_paste_bottle", type("soy_paste", 1250, 3200, 0.004D,
                    "block/soy_paste_still", "block/soy_paste_still", 0xFFFFFFFF), 2, 2, 20);

    public static final FluidRegistryHelper.Family SOY_MILK = FluidRegistryHelper.register(
            "soy_milk", "soy_milk_bottle", type("soy_milk", 1030, 1100, 0.008D,
                    "block/soy_milk_still", "block/soy_milk_flow", 0xFFFFFFFF), 4, 1, 6);

    public static final FluidRegistryHelper.Family VINEGAR = FluidRegistryHelper.register(
            "vinegar", "vinegar", type("vinegar", 1010, 900, 0.008D,
                    "block/vinegar_still", "block/vinegar_flow", 0xFFFFFFFF), 4, 1, 6);

    public static final FluidRegistryHelper.Family SOUR_WATER = FluidRegistryHelper.register(
            "sour_water", "sour_water", type("sour_water", 1020, 1000, 0.008D,
                    "block/sour_water_still", "block/sour_water_flow", 0xFFFFFFFF), 4, 1, 6);

    public static final FluidRegistryHelper.Family WHITE_VINEGAR = FluidRegistryHelper.register(
            "white_vinegar", "white_vinegar", type("white_vinegar", 1005, 850, 0.008D,
                    "block/white_vinegar_still", "block/white_vinegar_flow", 0xFFFFFFFF), 4, 1, 6);

    public static final FluidRegistryHelper.Family FISH_SAUCE = FluidRegistryHelper.register(
            "fish_sauce", "fish_sauce", type("fish_sauce", 1150, 1000, 0.006D,
                    "block/fish_sauce_still", "block/fish_sauce_flow", 0xFFFFFFFF), 4, 1, 6);

    public static final FluidRegistryHelper.Family SHRIMP_PASTE = FluidRegistryHelper.register(
            "shrimp_paste", "shrimp_paste", type("shrimp_paste", 1300, 3000, 0.005D,
                    "block/shrimp_paste_still", "block/shrimp_paste_still", 0xFFFFFFFF), 2, 2, 20);

    public static final FluidRegistryHelper.Family VEGETABLE_OIL = FluidRegistryHelper.register(
            "vegetable_oil", "cooking_oil", type("vegetable_oil", 920, 1400, 0.006D,
                    "block/vegetable_oil_still", "block/vegetable_oil_flow", 0xFFFFFFFF), 4, 1, 6);

    public static final FluidRegistryHelper.Family ANIMAL_OIL = FluidRegistryHelper.register(
            "animal_oil", "animal_oil", type("animal_oil", 900, 1800, 0.005D,
                    "block/animal_oil_still", "block/animal_oil_flow", 0xFFFFFFFF), 3, 1, 8);

    public static final FluidRegistryHelper.Family PEANUT_BUTTER = FluidRegistryHelper.register(
            "peanut_butter", "peanut_butter", type("peanut_butter", 1400, 6000, 0.004D,
                    "block/peanut_butter_still", "block/peanut_butter_still", 0xFFFFFFFF), 2, 2, 12);

    public static final FluidRegistryHelper.Family CHILI_OIL = FluidRegistryHelper.register(
            "chili_oil", "chili_oil", type("chili_oil", 920, 1600, 0.006D,
                    "block/chili_oil_still", "block/chili_oil_flow", 0xFFFFFFFF), 3, 1, 7);

    public static final FluidRegistryHelper.Family CHILI_SAUCE = FluidRegistryHelper.register(
            "chili_sauce", "chili_sauce_bottle", type("chili_sauce", 1350, 4000, 0.005D,
                    "block/chili_sauce_still", "block/chili_sauce_still", 0xFFFFFFFF), 2, 2, 18);

    public static final FluidRegistryHelper.Family KVASS = FluidRegistryHelper.register(
            "kvass", "kvass", type("kvass", 1050, 1100, 0.007D,
                    "block/kvass_still", "block/kvass_flow", 0xFFFFFFFF), 4, 1, 5,
            p -> new DdDrinkItem(p.food(new FoodProperties.Builder().nutrition(2).saturationMod(0.25F)
                    .alwaysEat().build())));

    private ModFluids() {
    }

    public static Fluid soySauceSource() {
        return SOY_SAUCE.source().get();
    }

    public static Fluid soyPasteSource() {
        return SOY_PASTE.source().get();
    }

    public static Fluid soyMilkSource() {
        return SOY_MILK.source().get();
    }

    public static Fluid vinegarSource() {
        return VINEGAR.source().get();
    }

    public static Fluid sourWaterSource() {
        return SOUR_WATER.source().get();
    }

    public static Fluid whiteVinegarSource() {
        return WHITE_VINEGAR.source().get();
    }

    public static Fluid fishSauceSource() {
        return FISH_SAUCE.source().get();
    }

    public static Fluid shrimpPasteSource() {
        return SHRIMP_PASTE.source().get();
    }

    public static Fluid vegetableOilSource() {
        return VEGETABLE_OIL.source().get();
    }

    public static Fluid animalOilSource() {
        return ANIMAL_OIL.source().get();
    }

    public static Fluid peanutButterSource() {
        return PEANUT_BUTTER.source().get();
    }

    public static Fluid chiliOilSource() {
        return CHILI_OIL.source().get();
    }

    public static Fluid chiliSauceSource() {
        return CHILI_SAUCE.source().get();
    }

    public static Fluid kvassSource() {
        return KVASS.source().get();
    }

    public static void register(IEventBus eventBus) {
        FluidRegistryHelper.bind(eventBus);
    }

    private static Supplier<FluidType> type(String id, int density, int viscosity, double motion,
            String still, String flowing, int color) {
        return () -> new DdFluidType(FluidType.Properties.create()
                .descriptionId("fluid_type.northeast_china_delight." + id)
                .density(density).viscosity(viscosity).motionScale(motion), still, flowing, color);
    }

    private static class DdFluidType extends FluidType {
        private final String stillTexture;
        private final String flowingTexture;
        private final int tintColor;

        DdFluidType(Properties properties, String stillTexture, String flowingTexture, int tintColor) {
            super(properties);
            this.stillTexture = stillTexture;
            this.flowingTexture = flowingTexture;
            this.tintColor = tintColor;
        }

        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return DdIds.of(NortheastChinaDelight.MODID, DdFluidType.this.stillTexture);
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return DdIds.of(NortheastChinaDelight.MODID, DdFluidType.this.flowingTexture);
                }

                @Override
                public int getTintColor() {
                    return DdFluidType.this.tintColor;
                }
            });
        }
    }
}
