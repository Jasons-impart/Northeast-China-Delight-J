package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class DryingRecipeCategory extends AbstractModRecipeCategory<DryingJeiRecipe> {
    private static final int SLOT = 16;
    private static final int INPUT_X = 21, INPUT_Y = 48;
    private static final int OUTPUT_X = 141, OUTPUT_Y = 48;
    private static final int ARROW_X = 54, ARROW_Y = 51;

    private static final int FAN_VCX = 88;
    private static final int FAN_X = FAN_VCX - 14;
    private static final int FAN_Y = 30;
    private static final int FAN_SCALE = 24;

    private static final int OUTPUT2_X = OUTPUT_X + SLOT + 2;
    private static final int OUTPUT2_Y = OUTPUT_Y;

    private static final int WIDTH = 177;
    private static final int HEIGHT = 80;

    private static final ResourceLocation WIDGETS = DdIds.of(
            NortheastChinaDelight.MODID, "textures/gui/jei_widgets.png");
    private static final int LARROW_U = 19, LARROW_V = 0, LARROW_W = 71, LARROW_H = 10;
    private static final int SHADOW_U = 0, SHADOW_V = 56, SHADOW_W = 52, SHADOW_H = 11;

    public DryingRecipeCategory(IGuiHelper gui) {
        super(gui, NortheastJeiPlugin.DRYING_TYPE, new ItemStack(AllBlocks.ENCASED_FAN.get()),
                Component.translatable("jei.northeast_china_delight.drying"));
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public ResourceLocation getRegistryName(DryingJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, DryingJeiRecipe recipe, IFocusGroup focuses) {
        input(builder, INPUT_X, INPUT_Y)
                .addItemStacks(recipe.ingredient());
        var results = recipe.results();
        if (!results.isEmpty()) {
            output(builder, OUTPUT_X, OUTPUT_Y)
                    .addItemStack(results.get(0));
        }
        if (results.size() > 1) {
            output(builder, OUTPUT2_X, OUTPUT2_Y)
                    .addItemStack(results.get(1));
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, DryingJeiRecipe recipe, IFocusGroup focuses) {
        builder.addWidget(new DryingWidget());
    }

    private static void blitWidget(GuiGraphics g, int u, int v, int w, int h, int x, int y) {
        g.blit(WIDGETS, x, y, u, v, w, h, 256, 256);
    }

    private static final class DryingWidget implements IRecipeWidget {
        @Override
        public ScreenPosition getPosition() {
            return new ScreenPosition(0, 0);
        }

        @Override
        public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {

            blitWidget(graphics, LARROW_U, LARROW_V, LARROW_W, LARROW_H, ARROW_X, ARROW_Y);
            // 阴影顶边比风扇起点高 4 像素，与 Create 的风扇控件对齐。
            blitWidget(graphics, SHADOW_U, SHADOW_V, SHADOW_W, SHADOW_H,
                    FAN_VCX - SHADOW_W / 2, FAN_Y - 4);

            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(FAN_X, FAN_Y, 100.0F);
            pose.mulPose(Axis.XP.rotationDegrees(-12.5F));
            pose.mulPose(Axis.YP.rotationDegrees(22.5F));

            float angle = (Util.getMillis() % 360_000L) / 50.0F * 4.0F;
            GuiGameElement.of(AllPartialModels.ENCASED_FAN_INNER)
                    .rotateBlock(0, 180, angle * 16.0F)
                    .scale(FAN_SCALE)
                    .render(graphics);
            GuiGameElement.of(AllBlocks.ENCASED_FAN.getDefaultState())
                    .rotateBlock(0, 180, 0)
                    .scale(FAN_SCALE)
                    .render(graphics);

            pose.popPose();
        }
    }
}
