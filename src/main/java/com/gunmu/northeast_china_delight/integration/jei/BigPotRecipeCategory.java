package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** 大铁锅 JEI 分类：1:1 复用游戏内 big_pot.png 界面与 FD 秒表/经验球图标，仅在箭头区域显示耗时与经验提示。 */
final class BigPotRecipeCategory implements IRecipeCategory<BigPotJeiRecipe> {
    private static final ResourceLocation TEXTURE =
            DdIds.of(NortheastChinaDelight.MODID, "textures/gui/big_pot.png");

    private static final int BG_U = 27;
    private static final int BG_V = 8;
    private static final int WIDTH = 144;
    private static final int HEIGHT = 71;

    private static final int FLUID_X = 4;
    private static final int FLUID_Y = 14;
    private static final int FLUID_W = 14;
    private static final int FLUID_H = 48;

    private static final int LID_X = 30;
    private static final int LID_Y = 3;
    private static final int LID_W = 36;
    private static final int LID_H = 11;

    private static final int ARROW_X = 76;
    private static final int ARROW_Y = 25;
    private static final int ARROW_W = 24;
    private static final int ARROW_H = 17;

    private static final int TIME_ICON_X = 80;
    private static final int TIME_ICON_Y = 18;
    private static final int EXP_ICON_X = 79;
    private static final int EXP_ICON_Y = 36;

    private final IDrawable background;
    private final IDrawable icon;
    private final Component title;
    private final IDrawable lid;
    private final IDrawableAnimated arrow;
    private final IDrawable timeIcon;
    private final IDrawable expIcon;

    BigPotRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(TEXTURE, BG_U, BG_V, WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.BIG_IRON_POT.get()));
        this.title = Component.translatable("jei.northeast_china_delight.big_pot_cooking");
        this.lid = guiHelper.createDrawable(TEXTURE, 176, 40, LID_W, LID_H);
        this.arrow = guiHelper.createAnimatedDrawable(
                guiHelper.createDrawable(TEXTURE, 176, 15, ARROW_W, ARROW_H),
                200, IDrawableAnimated.StartDirection.LEFT, false);
        this.timeIcon = guiHelper.createDrawable(TEXTURE, 176, 56, 8, 11);
        this.expIcon = guiHelper.createDrawable(TEXTURE, 186, 56, 9, 9);
    }

    @Override
    public @NotNull RecipeType<BigPotJeiRecipe> getRecipeType() {
        return NortheastJeiPlugin.BIG_POT_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return title;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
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
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull BigPotJeiRecipe recipe,
            @NotNull IFocusGroup focuses) {
        if (!recipe.inputFluids().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, FLUID_X, FLUID_Y)
                    .setFluidRenderer(BigPotBlockEntity.TANK_CAPACITY, false, FLUID_W, FLUID_H)
                    .addIngredients(ForgeTypes.FLUID_STACK, recipe.inputFluids());
        }
        List<Ingredient> solids = recipe.solidIngredients();
        int limit = Math.min(BigPotBlockEntity.INPUT_COUNT, solids.size());
        for (int i = 0; i < limit; i++) {
            int col = i % 3;
            int row = i / 3;
            builder.addSlot(RecipeIngredientRole.INPUT, 22 + col * 18, 16 + row * 18)
                    .addIngredients(solids.get(i));
        }
        if (!recipe.result().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 114, 21)
                    .addItemStack(recipe.result());
            builder.addSlot(RecipeIngredientRole.OUTPUT, 114, 48)
                    .addItemStack(recipe.result());
        }
        if (!recipe.container().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 81, 48)
                    .addItemStack(recipe.container())
                    .addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable("jei.northeast_china_delight.big_pot.container")
                                    .withStyle(ChatFormatting.GRAY)));
        }
    }

    @Override
    public void draw(@NotNull BigPotJeiRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView,
            @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics, 0, 0);
        lid.draw(graphics, LID_X, LID_Y);
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        timeIcon.draw(graphics, TIME_ICON_X, TIME_ICON_Y);
        if (recipe.experience() > 0.0F) {
            expIcon.draw(graphics, EXP_ICON_X, EXP_ICON_Y);
        }
        // 左侧流体槽 3 条刻度线（每 1000 mB 一格）
        for (int i = 1; i < 4; i++) {
            int tickY = FLUID_Y + FLUID_H * i / 4;
            graphics.fill(FLUID_X, tickY, FLUID_X + 4, tickY + 1, 0x66000000);
        }
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull BigPotJeiRecipe recipe,
            @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= 76 && mouseX < 100 && mouseY >= 18 && mouseY < 46) {
            tooltip.add(Component.translatable("jei.northeast_china_delight.big_pot.time",
                    formatSeconds(recipe.cookTicks())));
            if (recipe.experience() > 0.0F) {
                tooltip.add(Component.translatable("jei.northeast_china_delight.big_pot.experience",
                        formatNumber(recipe.experience())).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private static String formatSeconds(int ticks) {
        if (ticks % 20 == 0) {
            return String.valueOf(ticks / 20);
        }
        return String.format(java.util.Locale.ROOT, "%.1f", ticks / 20.0F);
    }

    private static String formatNumber(float value) {
        if (value == Math.floor(value)) {
            return String.valueOf((int) value);
        }
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
