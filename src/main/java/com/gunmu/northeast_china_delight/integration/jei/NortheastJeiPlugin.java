package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.api.recipe.IPoundRecipe;
import com.gunmu.northeast_china_delight.api.recipe.IVatRecipe;
import com.gunmu.northeast_china_delight.client.BigPotScreen;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.effect.DishEffects;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.gunmu.northeast_china_delight.integration.OptionalMods;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class NortheastJeiPlugin implements IModPlugin {
    public static final RecipeType<IVatRecipe> VAT_TYPE =
            RecipeType.create(NortheastChinaDelight.MODID, "vat", IVatRecipe.class);

    public static final RecipeType<IGrillRecipe> GRILL_TYPE =
            RecipeType.create(NortheastChinaDelight.MODID, "grill", IGrillRecipe.class);

    public static final RecipeType<IPoundRecipe> POUND_TYPE =
            RecipeType.create(NortheastChinaDelight.MODID, "pounding", IPoundRecipe.class);

    public static final RecipeType<BigPotJeiRecipe> BIG_POT_TYPE =
            RecipeType.create(NortheastChinaDelight.MODID, "big_pot_cooking", BigPotJeiRecipe.class);

    public static final RecipeType<DryingJeiRecipe> DRYING_TYPE =
            RecipeType.create(NortheastChinaDelight.MODID, "drying", DryingJeiRecipe.class);

    private static final ResourceLocation PLUGIN_UID =
            DdIds.of(NortheastChinaDelight.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new StationCategory<>(guiHelper, VAT_TYPE, ModItems.VAT.get()));
        registration.addRecipeCategories(new GrillRecipeCategory(guiHelper));
        registration.addRecipeCategories(new StationCategory<>(guiHelper, POUND_TYPE, ModItems.WOODEN_MORTAR.get()));
        registration.addRecipeCategories(new BigPotRecipeCategory(guiHelper));
        if (OptionalMods.create()) {
            registration.addRecipeCategories(new DryingRecipeCategory(guiHelper));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            var manager = connection.getRecipeManager();
            // JEI 在配方与标签同步完成后重新注册，避免在旧运行时重复添加页面。
            registration.addRecipes(VAT_TYPE, List.copyOf(manager.getAllRecipesFor(StationRecipes.VAT.get())));
            registration.addRecipes(POUND_TYPE, List.copyOf(manager.getAllRecipesFor(StationRecipes.POUND.get())));
            registration.addRecipes(GRILL_TYPE, List.copyOf(manager.getAllRecipesFor(StationRecipes.GRILL.get())));
            registration.addRecipes(BIG_POT_TYPE, BigPotJeiRecipe.all(manager, Minecraft.getInstance().level));
            if (OptionalMods.create()) {
                registration.addRecipes(DRYING_TYPE, DryingJeiRecipes.all(manager));
            }
        }
        Component ginsengInfo = Component.translatable("jei.northeast_china_delight.info.ginseng");
        registration.addItemStackInfo(new ItemStack(ModItems.GINSENG.get()), ginsengInfo);
        registration.addItemStackInfo(new ItemStack(ModItems.GINSENG_SEEDS.get()), ginsengInfo);
        registration.addItemStackInfo(new ItemStack(ModItems.WOOD_EAR.get()),
                Component.translatable("jei.northeast_china_delight.info.wood_ear"));
        registration.addItemStackInfo(new ItemStack(ModItems.HAZEL_MUSHROOM.get()),
                Component.translatable("jei.northeast_china_delight.info.hazel_mushroom"));
        registration.addItemStackInfo(new ItemStack(ModItems.HAZELNUT.get()),
                Component.translatable("jei.northeast_china_delight.info.hazelnut"));
        registration.addItemStackInfo(new ItemStack(ModItems.HAIRTAIL.get()),
                Component.translatable("jei.northeast_china_delight.info.hairtail"));
        registration.addItemStackInfo(new ItemStack(ModItems.OYSTER.get()),
                Component.translatable("jei.northeast_china_delight.info.oyster"));
        registration.addItemStackInfo(new ItemStack(ModItems.SEA_CUCUMBER.get()),
                Component.translatable("jei.northeast_china_delight.info.sea_cucumber"));
        registration.addItemStackInfo(List.of(new ItemStack(ModBlocks.PLAIN_DOOR_CURTAIN.get()),
                        new ItemStack(ModBlocks.COTTON_DOOR_CURTAIN.get()),
                                new ItemStack(ModBlocks.FLORAL_DOOR_CURTAIN.get()),
                        new ItemStack(ModBlocks.ARMY_GREEN_DOOR_CURTAIN.get())),
                Component.translatable("jei.northeast_china_delight.info.door_curtains"));
        registration.addItemStackInfo(new ItemStack(ModItems.PAPER_CUT.get()),
                Component.translatable("jei.northeast_china_delight.info.paper_cut"));
        registration.addItemStackInfo(List.of(new ItemStack(ModItems.BIG_IRON_POT.get()),
                        new ItemStack(ModItems.BIG_STOVE.get()),
                        new ItemStack(ModItems.BIG_POT_LID.get())),
                Component.translatable("jei.northeast_china_delight.info.big_stove"));
        registration.addItemStackInfo(new ItemStack(ModItems.BIG_POT_LID.get()),
                Component.translatable("jei.northeast_china_delight.info.big_pot_lid"));
        registration.addItemStackInfo(List.of(new ItemStack(ModItems.LARGE_BASIN.get()),
                        new ItemStack(ModItems.FLORAL_JACKET.get()), new ItemStack(ModItems.WOODEN_MALLET.get()),
                        new ItemStack(ModItems.BIG_POT_LID.get())),
                Component.translatable("jei.northeast_china_delight.info.northeast_outfit"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.FLORAL_DOUBLE_BED.get()),
                Component.translatable("jei.northeast_china_delight.info.floral_double_bed"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.HAND_PUMP.get()),
                Component.translatable("jei.northeast_china_delight.info.hand_pump"));
        registration.addItemStackInfo(new ItemStack(ModItems.SALT.get()),
                Component.translatable("jei.northeast_china_delight.info.salt"));
        registration.addItemStackInfo(List.of(
                        new ItemStack(ModItems.PORK_RIBS.get()), new ItemStack(ModItems.PORK_INTESTINE.get()),
                        new ItemStack(ModItems.PORK_HOCK.get()), new ItemStack(ModItems.PIG_BLOOD.get()),
                        new ItemStack(ModItems.PIG_LIVER.get()), new ItemStack(ModItems.PORK_FAT.get()),
                        new ItemStack(ModItems.OIL_EDGE.get()),
                        new ItemStack(ModItems.SMOKED_PORK_HOCK.get()), new ItemStack(ModItems.SMOKED_PIG_LIVER.get())),
                Component.translatable("jei.northeast_china_delight.info.pig_offal"));
        // 未安装果园乐事时也展示说明，方便玩家了解可选配方。
        registration.addItemStackInfo(List.of(new ItemStack(ModItems.FROZEN_PEAR.get()),
                        new ItemStack(ModItems.CANNED_YELLOW_PEACH.get())),
                Component.translatable("jei.northeast_china_delight.info.frozen_pear_canned_peach"),
                Component.translatable("jei.northeast_china_delight.info.frozen_pear_canned_peach.fruitsdelight"));
        registration.addItemStackInfo(List.of(
                        new ItemStack(ModItems.BELLFLOWER_ROOT.get()), new ItemStack(ModItems.BELLFLOWER_SEEDS.get())),
                Component.translatable("jei.northeast_china_delight.info.bellflower"));
        addStacksInfo(registration, DishEffects.tagged(NcdTags.Items.GREASY),
                "jei.northeast_china_delight.info.effect_greasy");
        addStacksInfo(registration, DishEffects.tagged(NcdTags.Items.REFRESHING),
                "jei.northeast_china_delight.info.effect_refreshing");
        addStacksInfo(registration, DishEffects.tagged(NcdTags.Items.WARMTH),
                "jei.northeast_china_delight.info.effect_warmth");
        addStacksInfo(registration, DishEffects.tagged(NcdTags.Items.NOURISHING),
                "jei.northeast_china_delight.info.effect_nourishing");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
                BigPotScreen.class,
                BigPotScreen.ARROW_X,
                BigPotScreen.ARROW_Y,
                BigPotScreen.ARROW_W,
                BigPotScreen.ARROW_H,
                BIG_POT_TYPE);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(
                new BigPotRecipeTransferHandler(registration.getTransferHelper()),
                BIG_POT_TYPE);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAT.get()), VAT_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.GRILL_STOVE.get()), GRILL_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.WOODEN_MORTAR.get()), POUND_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.BIG_IRON_POT.get()), BIG_POT_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.BIG_STOVE.get()), BIG_POT_TYPE);
        if (OptionalMods.create()) {
            registration.addRecipeCatalyst(new ItemStack(
                    BuiltInRegistries.BLOCK.get(
                            DdIds.of("create", "encased_fan"))), DRYING_TYPE);
        }
    }

    private static void addStacksInfo(IRecipeRegistration registration,
            List<Item> items, String langKey) {
        List<ItemStack> stacks = new ArrayList<>(items.size());
        for (var item : items) {
            ItemStack stack = new ItemStack(item);
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        if (!stacks.isEmpty()) {
            registration.addItemStackInfo(stacks, Component.translatable(langKey));
        }
    }
}
