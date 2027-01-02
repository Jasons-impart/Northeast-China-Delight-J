package com.gunmu.northeast_china_delight.mixin.client;

import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoning;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningNbt;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 零注册表污染的调料色点角标：仅对携带 {@code ncd_seasonings} NBT 的物品绘制最多 3 个 2×2 色点。
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At("TAIL"))
    private void northeast_china_delight$renderGrillSeasoningDots(
            Font font, ItemStack stack, int x, int y, String countText, CallbackInfo ci) {
        if (stack.isEmpty() || !GrillSeasoningNbt.hasSeasonings(stack)) {
            return;
        }
        List<ResourceLocation> ids = GrillSeasoningNbt.read(stack);
        if (ids.isEmpty()) {
            return;
        }
        GuiGraphics self = (GuiGraphics) (Object) this;
        self.pose().pushPose();
        self.pose().translate(0.0F, 0.0F, 200.0F);
        for (int i = 0; i < ids.size() && i < GrillSeasoningNbt.MAX_SEASONINGS; i++) {
            GrillSeasoning seasoning = GrillSeasoningManager.get(ids.get(i));
            int argb = seasoning != null ? (0xFF000000 | seasoning.color()) : 0xFFCCCCCC;
            int px = x + 1 + i * 3;
            int py = y + 1;
            self.fill(RenderType.guiOverlay(), px, py, px + 2, py + 2, argb);
        }
        self.pose().popPose();
    }
}
