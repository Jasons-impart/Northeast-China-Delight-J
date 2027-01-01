package com.gunmu.northeast_china_delight.integration.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

abstract class AbstractModRecipeCategory<T> implements IRecipeCategory<T> {
    private final RecipeType<T> type;
    private final IDrawable icon;
    private final Component title;

    AbstractModRecipeCategory(IGuiHelper gui, RecipeType<T> type, ItemStack station, Component title) {
        this.type = type;
        this.icon = gui.createDrawableItemStack(station);
        this.title = title;
    }

    protected static IRecipeSlotBuilder input(IRecipeLayoutBuilder layout, int x, int y) {
        return layout.addInputSlot(x, y).setStandardSlotBackground();
    }

    protected static IRecipeSlotBuilder output(IRecipeLayoutBuilder layout, int x, int y) {
        return layout.addOutputSlot(x, y).setStandardSlotBackground();
    }

    protected static void label(IRecipeExtrasBuilder extras, Component text, int x, int y, int width, int height) {
        extras.addText(text, width, height).setColor(0xFF404040).setPosition(x, y);
    }

    @Override
    public final RecipeType<T> getRecipeType() {
        return type;
    }

    @Override
    public final Component getTitle() {
        return title;
    }

    @Override
    public final IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 166;
    }

    @Override
    public int getHeight() {
        return 80;
    }

    @Override
    public abstract void createRecipeExtras(IRecipeExtrasBuilder extras, T recipe, IFocusGroup focuses);
}
