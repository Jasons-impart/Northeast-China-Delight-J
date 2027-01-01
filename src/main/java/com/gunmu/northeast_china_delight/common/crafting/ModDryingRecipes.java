package com.gunmu.northeast_china_delight.common.crafting;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModDryingRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, NortheastChinaDelight.MODID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, NortheastChinaDelight.MODID);

    public static final Supplier<RecipeSerializer<DryingDataRecipe>> SERIALIZER =
            SERIALIZERS.register("drying", DryingDataRecipe.Serializer::new);
    public static final Supplier<RecipeType<DryingDataRecipe>> TYPE =
            TYPES.register("drying", () -> RecipeType.simple(DdIds.of(NortheastChinaDelight.MODID, "drying")));

    private ModDryingRecipes() {
    }

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
