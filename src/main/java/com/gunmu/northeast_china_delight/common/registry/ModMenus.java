package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.menu.BigPotMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 模组容器菜单类型延迟注册。 */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, NortheastChinaDelight.MODID);

    public static final RegistryObject<MenuType<BigPotMenu>> BIG_POT =
            MENUS.register("big_pot", () -> IForgeMenuType.create(BigPotMenu::new));

    public static final RecipeBookType BIG_POT_RECIPE_BOOK =
            RecipeBookType.create("NORTHEAST_CHINA_DELIGHT_BIG_POT");

    private ModMenus() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
