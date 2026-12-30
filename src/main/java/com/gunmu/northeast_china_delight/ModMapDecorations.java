package com.gunmu.northeast_china_delight;

import com.gunmu.northeast_china_delight.util.DdIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.core.Holder;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class ModMapDecorations
{
    public static final DeferredRegister<MapDecorationType> DECORATION_TYPES =
            DeferredRegister.create(Registries.MAP_DECORATION_TYPE, NortheastChinaDelight.MODID);

    public static final Supplier<MapDecorationType> DONGBEI_YARD =
            DECORATION_TYPES.register("northeast_yard", () -> new MapDecorationType(
                    DdIds.of(NortheastChinaDelight.MODID, "northeast_yard"),
                    false, -1, true, true));

    private ModMapDecorations()
    {
    }

    /**
     * 小院图标的 Holder（1.21 的 {@code addTargetDecoration} 要 Holder）。
     *
     * <p>字段本身声明成 Supplier 是为了 <1.20.2 也能共用（Forge 的 RegistryObject 只是 Supplier），
     * 而 NeoForge 的 DeferredHolder 两种身份都有，所以这里直接转一下即可。</p>
     */
    @SuppressWarnings("unchecked")
    public static Holder<MapDecorationType> dongbeiYardHolder()
    {
        return (Holder<MapDecorationType>) DONGBEI_YARD;
    }

    public static void register(IEventBus eventBus)
    {
        DECORATION_TYPES.register(eventBus);
    }
}
