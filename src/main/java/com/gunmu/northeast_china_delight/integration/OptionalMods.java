package com.gunmu.northeast_china_delight.integration;

import net.minecraftforge.fml.ModList;

public final class OptionalMods {
    private OptionalMods() {
    }

    public static boolean create() {
        return isLoaded("create");
    }

    public static boolean curios() {
        return isLoaded("curios");
    }

    public static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
