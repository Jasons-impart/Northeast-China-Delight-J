package com.gunmu.northeast_china_delight.integration.create;

import net.minecraftforge.eventbus.api.IEventBus;

/** Create 联动装配门面，仅在安装 Create 时由主入口调用。 */
public final class CreateIntegration {
    private CreateIntegration() {
    }

    public static void register(IEventBus modEventBus) {
        ModFanProcessingTypes.register(modEventBus);
        CreateArmCompat.register(modEventBus);
        CreateFluidItemCompat.register();
        modEventBus.addListener(CreateVillageShops::onAddPackFinders);
    }
}
