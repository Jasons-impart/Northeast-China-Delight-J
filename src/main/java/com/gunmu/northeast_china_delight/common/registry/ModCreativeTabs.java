package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ModCreativeTabs {
    private static final String DEFAULT_BLOCKS_ICON_KEY = "napa_cabbage_crate";

    public static final ResourceKey<CreativeModeTab> INGREDIENTS_TAB_KEY =
            tabKey("ingredients");
    public static final ResourceKey<CreativeModeTab> DISHES_TAB_KEY =
            tabKey("dishes");
    public static final ResourceKey<CreativeModeTab> BLOCKS_TAB_KEY =
            tabKey("blocks");

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NortheastChinaDelight.MODID);

    public static final Supplier<CreativeModeTab> INGREDIENTS_TAB =
            CREATIVE_MODE_TABS.register(INGREDIENTS_TAB_KEY.location().getPath(),
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(ModItems.SOYBEAN.get()))
                            .title(Component.translatable("itemGroup.northeast_china_delight.ingredients"))
                            .build());

    public static final Supplier<CreativeModeTab> DISHES_TAB =
            CREATIVE_MODE_TABS.register(DISHES_TAB_KEY.location().getPath(),
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(ModItems.NEW_STYLE_GUO_BAO_ROU.get()))
                            .title(Component.translatable("itemGroup.northeast_china_delight.dishes"))
                            .build());

    public static final Supplier<CreativeModeTab> BLOCKS_TAB =
            CREATIVE_MODE_TABS.register(BLOCKS_TAB_KEY.location().getPath(),
                    () -> CreativeModeTab.builder()
                            .icon(() -> {
                                var crate = ModItems.STORAGE_BLOCK_ITEMS.get(DEFAULT_BLOCKS_ICON_KEY);
                                return new ItemStack(crate != null ? crate.get() : ModItems.BIG_IRON_POT.get());
                            })
                            .title(Component.translatable("itemGroup.northeast_china_delight.blocks"))
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
        eventBus.addListener(ModCreativeTabs::buildContents);
    }

    private static void buildContents(@NotNull BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(INGREDIENTS_TAB_KEY)) {
            ModItems.INGREDIENT_TAB_ITEMS.forEach(item -> event.accept(item.get()));
            event.accept(FluidRegistryHelper.EMPTY_JAR.get());
            for (var family : FluidRegistryHelper.families()) {
                event.accept(family.jar().get());
                event.accept(family.bucket().get());
                if (!ModItems.INGREDIENT_TAB_ITEMS.contains(family.bottle())
                        && !ModItems.DISH_TAB_ITEMS.contains(family.bottle())) {
                    event.accept(family.bottle().get());
                }
            }
        } else if (event.getTabKey().equals(DISHES_TAB_KEY)) {
            ModItems.DISH_TAB_ITEMS.forEach(item -> event.accept(item.get()));
        } else if (event.getTabKey().equals(BLOCKS_TAB_KEY)) {
            ModItems.BLOCK_TAB_ITEMS.forEach(item -> event.accept(item.get()));
        }
    }

    private static ResourceKey<CreativeModeTab> tabKey(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                DdIds.of(NortheastChinaDelight.MODID, path));
    }
}
