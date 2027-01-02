package com.gunmu.northeast_china_delight.api.client.hud;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 通用工作站准星 HUD 提供器注册中心（按注册顺序命中首个返回 {@code true} 的提供器）。
 */
public final class StationHudRegistry {
    private static final List<IStationHudProvider> PROVIDERS = new CopyOnWriteArrayList<>();

    private StationHudRegistry() {
    }

    public static void register(IStationHudProvider provider) {
        if (provider != null && !PROVIDERS.contains(provider)) {
            PROVIDERS.add(provider);
        }
    }

    public static List<IStationHudProvider> providers() {
        return Collections.unmodifiableList(PROVIDERS);
    }
}
