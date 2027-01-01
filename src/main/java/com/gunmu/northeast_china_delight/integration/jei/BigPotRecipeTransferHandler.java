package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.menu.BigPotMenu;
import com.gunmu.northeast_china_delight.common.registry.ModMenus;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 大铁锅 JEI 一键填入处理器：复用原版 handlePlaceRecipe 包触发服务端 BigPotMenu.handlePlacement 自动倒流体与填固体原料。 */
final class BigPotRecipeTransferHandler implements IRecipeTransferHandler<BigPotMenu, BigPotJeiRecipe> {
    private final IRecipeTransferHandlerHelper helper;

    BigPotRecipeTransferHandler(IRecipeTransferHandlerHelper helper) {
        this.helper = helper;
    }

    @Override
    public @NotNull Class<? extends BigPotMenu> getContainerClass() {
        return BigPotMenu.class;
    }

    @Override
    public @NotNull Optional<MenuType<BigPotMenu>> getMenuType() {
        return Optional.of(ModMenus.BIG_POT.get());
    }

    @Override
    public @NotNull RecipeType<BigPotJeiRecipe> getRecipeType() {
        return NortheastJeiPlugin.BIG_POT_TYPE;
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(@NotNull BigPotMenu container,
            @NotNull BigPotJeiRecipe recipe, @NotNull IRecipeSlotsView recipeSlots,
            @NotNull Player player, boolean maxTransfer, boolean doTransfer) {
        boolean fluidOk = container.canSatisfyFluidForRecipe(player, recipe.rawRecipe());
        boolean solidsOk = container.hasAllSolidIngredients(player, recipe.solidIngredients());
        if (!fluidOk || !solidsOk) {
            List<IRecipeSlotView> missing = collectMissingSlots(container, recipeSlots, player, fluidOk, solidsOk);
            Component message = Component.translatable("jei.tooltip.error.recipe.transfer.missing");
            return missing.isEmpty()
                    ? helper.createUserErrorWithTooltip(message)
                    : helper.createUserErrorForMissingSlots(message, missing);
        }
        if (doTransfer) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gameMode != null) {
                mc.gameMode.handlePlaceRecipe(container.containerId, recipe.rawRecipe(), maxTransfer);
            }
        }
        return null;
    }

    private static List<IRecipeSlotView> collectMissingSlots(BigPotMenu container, IRecipeSlotsView recipeSlots,
            Player player, boolean fluidOk, boolean solidsOk) {
        List<IRecipeSlotView> missing = new ArrayList<>();
        List<ItemStack> pool = new ArrayList<>();
        if (!solidsOk) {
            for (int i = BigPotBlockEntity.INPUT_START; i < BigPotBlockEntity.INPUT_COUNT; i++) {
                ItemStack s = container.getBlockEntity().getInventory().getStackInSlot(i);
                if (!s.isEmpty()) {
                    pool.add(s.copy());
                }
            }
            for (ItemStack s : player.getInventory().items) {
                if (!s.isEmpty()) {
                    pool.add(s.copy());
                }
            }
        }
        for (IRecipeSlotView view : recipeSlots.getSlotViews(RecipeIngredientRole.INPUT)) {
            if (view.getDisplayedIngredient(ForgeTypes.FLUID_STACK).isPresent()) {
                if (!fluidOk) {
                    missing.add(view);
                }
                continue;
            }
            if (!solidsOk) {
                ItemStack[] options = view.getItemStacks().toArray(ItemStack[]::new);
                boolean matched = false;
                for (ItemStack candidate : pool) {
                    if (candidate.isEmpty()) {
                        continue;
                    }
                    for (ItemStack opt : options) {
                        if (ItemStack.isSameItemSameTags(candidate, opt)) {
                            candidate.shrink(1);
                            matched = true;
                            break;
                        }
                    }
                    if (matched) {
                        break;
                    }
                }
                if (!matched) {
                    missing.add(view);
                }
            }
        }
        return missing;
    }
}
