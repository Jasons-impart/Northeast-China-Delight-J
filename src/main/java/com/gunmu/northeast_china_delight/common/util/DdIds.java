package com.gunmu.northeast_china_delight.common.util;

import net.minecraft.resources.ResourceLocation;

public final class DdIds {
    private DdIds() {
    }

    public static ResourceLocation of(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static ResourceLocation parse(String id) {
        return new ResourceLocation(id);
    }
}
