package com.gunmu.northeast_china_delight.mixin.client;

import com.gunmu.northeast_china_delight.client.BigPotRecipeBookComponent;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 仅在大铁锅配方书界面回调流体过滤，确保缺水盛宴与有水干烧配方均准确标红并在过滤模式下隐藏。 */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin {
    @Shadow
    private ClientRecipeBook book;

    @Shadow
    private RecipeBookTabButton selectedTab;

    @Inject(
            method = "updateCollections",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void ncd$filterBigPotFluidCraftable(boolean resetPageNumber, CallbackInfo ci) {
        if ((Object) this instanceof BigPotRecipeBookComponent bigPotBook
                && this.book != null && this.selectedTab != null) {
            bigPotBook.filterFluidCraftable(this.book.getCollection(this.selectedTab.getCategory()));
        }
    }
}
