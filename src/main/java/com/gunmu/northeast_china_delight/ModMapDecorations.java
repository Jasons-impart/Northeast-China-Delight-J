package com.gunmu.northeast_china_delight;

import com.gunmu.northeast_china_delight.util.DdIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class ModMapDecorations
{
    // 1.20.1：MapDecoration.Type 为封闭枚举，借用 TARGET_X 承载边界钳制与网络同步，
    // 渲染时由 MapItemSavedDataMixin + MapRendererMixin 替换为 northeast_yard.png 专属小屋图标
    public static final MapDecoration.Type DONGBEI_YARD = MapDecoration.Type.TARGET_X;

    private ModMapDecorations()
    {
    }

    /**
     * 小院图标的 Holder（1.21 的 {@code addTargetDecoration} 要 Holder）。
     *
     * <p>字段本身声明成 Supplier 是为了 <1.20.2 也能共用（Forge 的 RegistryObject 只是 Supplier），
     * 而 NeoForge 的 DeferredHolder 两种身份都有，所以这里直接转一下即可。</p>
     */

    public static void register(IEventBus eventBus)
    {
    }
}
