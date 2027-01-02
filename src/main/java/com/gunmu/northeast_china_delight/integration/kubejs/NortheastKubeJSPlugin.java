package com.gunmu.northeast_china_delight.integration.kubejs;

import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.api.event.BigPotCookEvent;
import com.gunmu.northeast_china_delight.api.event.DishEffectApplyEvent;
import com.gunmu.northeast_china_delight.api.event.GrillCookEvent;
import com.gunmu.northeast_china_delight.api.event.MortarPoundEvent;
import com.gunmu.northeast_china_delight.api.event.StationEvent;
import com.gunmu.northeast_china_delight.api.event.VatFermentEvent;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry;
import com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry;
import com.gunmu.northeast_china_delight.api.mechanic.VatSealRegistry;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.script.BindingsEvent;

public final class NortheastKubeJSPlugin extends KubeJSPlugin {
    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        var positive = NumberComponent.intRange(1, Integer.MAX_VALUE);
        var nonNegativeFloat = NumberComponent.floatRange(0.0F, Float.MAX_VALUE);
        // RecipeFields expects {fluid|tag, amount}, including for tagged inputs.
        var input = RecipeComponent.builder(positive.key("amount"),
                StringComponent.ID.key("fluid").defaultOptional(), StringComponent.ID.key("tag").defaultOptional());
        var output = RecipeComponent.builder(StringComponent.ID.key("fluid"), positive.key("amount"));

        event.register(StationRecipes.VAT_SERIALIZER.getId(), new RecipeSchema(
                ItemComponents.INPUT_ARRAY.key("ingredients"), positive.key("ferment_time"),
                ItemComponents.OUTPUT.key("result_item").defaultOptional(),
                output.key("result_fluid").defaultOptional(),
                input.key("input_fluid").defaultOptional(), StringComponent.NON_EMPTY.key("seal").optional("any")));

        event.register(StationRecipes.BIG_POT_SERIALIZER.getId(), new RecipeSchema(
                ItemComponents.OUTPUT.key("result"), ItemComponents.INPUT_ARRAY.key("ingredients"),
                positive.key("cook_time"), input.key("input_fluid").defaultOptional(),
                ItemComponents.OUTPUT.key("container").defaultOptional(),
                nonNegativeFloat.key("experience").optional(0.0F)));

        event.register(StationRecipes.GRILL_SERIALIZER.getId(), new RecipeSchema(
                ItemComponents.OUTPUT.key("result"), ItemComponents.INPUT.key("base"), positive.key("cook_time"),
                ItemComponents.INPUT_ARRAY.key("seasonings").defaultOptional().allowEmpty(),
                BooleanComponent.BOOLEAN.key("ordered").optional(false),
                StringComponent.NON_EMPTY.key("mount").optional("clamp"),
                BooleanComponent.BOOLEAN.key("allow_seasoning").optional(true),
                StringComponent.NON_EMPTY.key("cook_visual").defaultOptional()));

        event.register(StationRecipes.POUND_SERIALIZER.getId(), new RecipeSchema(
                ItemComponents.INPUT.key("ingredient"), positive.key("hits"),
                ItemComponents.OUTPUT.key("result_item").defaultOptional(),
                output.key("result_fluid").defaultOptional(), input.key("input_fluid").defaultOptional()));
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("NcdTags", NcdTags.class);
        event.add("VatSealRegistry", VatSealRegistry.class);
        event.add("FluidItemResolverRegistry", FluidItemResolverRegistry.class);
        event.add("SeasoningFluidRegistry", SeasoningFluidRegistry.class);
        event.add("NcdStationEvent", StationEvent.class);
        event.add("NcdVatFermentEvent", VatFermentEvent.class);
        event.add("NcdBigPotCookEvent", BigPotCookEvent.class);
        event.add("NcdGrillCookEvent", GrillCookEvent.class);
        event.add("NcdMortarPoundEvent", MortarPoundEvent.class);
        event.add("NcdDishEffectApplyEvent", DishEffectApplyEvent.class);
    }
}
