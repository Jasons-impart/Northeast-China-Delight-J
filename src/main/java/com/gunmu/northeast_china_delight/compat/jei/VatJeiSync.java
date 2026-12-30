package com.gunmu.northeast_china_delight.compat.jei;

import com.gunmu.northeast_china_delight.crafting.VatRecipeValidator;
import com.gunmu.northeast_china_delight.crafting.VatRecipes;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.bus.api.SubscribeEvent;

public final class VatJeiSync {

    private static final Logger LOGGER = LogUtils.getLogger();

    private VatJeiSync() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.register(VatJeiSync.class);
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        NortheastJeiPlugin.refreshRecipes(event.getRecipeManager());
        for (String problem : VatRecipeValidator.check(VatRecipes.all(event.getRecipeManager()), true)) {
            LOGGER.warn("[大缸配方] {}", problem);
        }
    }
}
