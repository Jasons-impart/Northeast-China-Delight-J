package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.menu.BigPotMenu;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 大铁锅 GUI，参考 Farmer's Delight 厨锅布局，包含流体槽、受热火苗、锅盖状态、JEI 进度点击区与配方书。 */
public final class BigPotScreen extends AbstractContainerScreen<BigPotMenu> implements RecipeUpdateListener {
    private static final ResourceLocation TEXTURE =
            DdIds.of(NortheastChinaDelight.MODID, "textures/gui/big_pot.png");
    private static final ResourceLocation RECIPE_BUTTON_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/recipe_button.png");

    private static final int FLUID_X = 31;
    private static final int FLUID_Y = 22;
    private static final int FLUID_W = 14;
    private static final int FLUID_H = 48;

    public static final int ARROW_X = 103;
    public static final int ARROW_Y = 33;
    public static final int ARROW_W = 24;
    public static final int ARROW_H = 17;
    private static final int ARROW_UV_X = 176;
    private static final int ARROW_UV_Y = 15;

    private static final int STATUS_X = 57;
    private static final int STATUS_Y = 11;
    private static final int STATUS_W = 36;
    private static final int STATUS_H = 11;
    private static final int STATUS_UV_X = 176;
    private static final int STATUS_UV_Y = 40;

    private static final int HEATED_X = 62;
    private static final int HEATED_Y = 61;
    private static final int HEATED_W = 26;
    private static final int HEATED_H = 16;

    private static final int RECIPE_BUTTON_OFFSET_X = 7;
    private static final int RECIPE_BUTTON_OFFSET_Y = 34;

    private final BigPotRecipeBookComponent recipeBookComponent = new BigPotRecipeBookComponent();
    private boolean widthTooNarrow;
    private FluidStack lastObservedFluid = FluidStack.EMPTY;

    public BigPotScreen(BigPotMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void init() {
        super.init();
        this.widthTooNarrow = this.width < 379;
        this.recipeBookComponent.init(this.width, this.height, this.minecraft, this.widthTooNarrow, this.menu);
        this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
        addRenderableWidget(new ImageButton(
                this.leftPos + RECIPE_BUTTON_OFFSET_X,
                this.topPos + RECIPE_BUTTON_OFFSET_Y,
                20, 18, 0, 0, 19, RECIPE_BUTTON_TEXTURE,
                button -> {
                    this.recipeBookComponent.toggleVisibility();
                    this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
                    button.setPosition(this.leftPos + RECIPE_BUTTON_OFFSET_X, this.topPos + RECIPE_BUTTON_OFFSET_Y);
                }));
        addWidget(this.recipeBookComponent);
        setInitialFocus(this.recipeBookComponent);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        FluidStack current = this.menu.getBlockEntity().getFluid();
        if (!current.isFluidStackIdentical(this.lastObservedFluid)) {
            this.lastObservedFluid = current.copy();
            this.recipeBookComponent.recipesUpdated();
        }
        this.recipeBookComponent.tick();
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        if (this.recipeBookComponent.isVisible() && this.widthTooNarrow) {
            renderBg(graphics, partialTick, mouseX, mouseY);
            this.recipeBookComponent.render(graphics, mouseX, mouseY, partialTick);
        } else {
            this.recipeBookComponent.render(graphics, mouseX, mouseY, partialTick);
            super.render(graphics, mouseX, mouseY, partialTick);
            this.recipeBookComponent.renderGhostRecipe(graphics, this.leftPos, this.topPos, false, partialTick);
        }
        renderTooltip(graphics, mouseX, mouseY);
        this.recipeBookComponent.renderTooltip(graphics, this.leftPos, this.topPos, mouseX, mouseY);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // 盖盖烹饪状态指示图标（位于 3x2 食材槽正上方居中：盖盖亮起彩色木锅盖、开盖显示灰色底纹）
        if (this.menu.isCovered()) {
            graphics.blit(TEXTURE, x + STATUS_X, y + STATUS_Y, STATUS_UV_X, STATUS_UV_Y, STATUS_W, STATUS_H);
        }

        // 烹饪进度箭头（对齐 FD 厨锅 24x17 进度条与 l + 1 绘制规则）
        int progress = this.menu.getCookProgressionScaled(ARROW_W);
        if (progress > 0) {
            graphics.blit(TEXTURE, x + ARROW_X, y + ARROW_Y, ARROW_UV_X, ARROW_UV_Y,
                    Math.min(ARROW_W, progress + 1), ARROW_H);
        }

        // 左侧流体槽液位
        renderFluidTank(graphics, x + FLUID_X, y + FLUID_Y);
    }

    @Override
    protected void renderTooltip(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        if (isHovering(STATUS_X, STATUS_Y, STATUS_W, STATUS_H, mouseX, mouseY)) {
            String key = this.menu.isCovered()
                    ? "gui.northeast_china_delight.big_pot.covered"
                    : "gui.northeast_china_delight.big_pot.uncovered";
            graphics.renderTooltip(this.font, Component.translatable(key), mouseX, mouseY);
            return;
        }
        if (isHovering(HEATED_X, HEATED_Y, HEATED_W, HEATED_H, mouseX, mouseY)) {
            graphics.renderTooltip(this.font,
                    Component.translatable("gui.northeast_china_delight.big_pot.heated"), mouseX, mouseY);
            return;
        }
        if (isHoveringFluid(mouseX, mouseY)) {
            FluidStack fluid = this.menu.getBlockEntity().getFluid();
            int capacity = this.menu.getBlockEntity().getTankCapacity();
            FluidStack ghostFluid = this.recipeBookComponent.getGhostFluid();
            List<Component> lines = new ArrayList<>();
            if (fluid.isEmpty()) {
                lines.add(Component.translatable("gui.northeast_china_delight.big_pot.fluid_empty"));
                lines.add(Component.literal("0 / " + capacity + " mB").withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(fluid.getDisplayName());
                lines.add(Component.literal(fluid.getAmount() + " / " + capacity + " mB")
                        .withStyle(ChatFormatting.GRAY));
            }
            if (!ghostFluid.isEmpty()) {
                lines.add(Component.translatable("gui.northeast_china_delight.big_pot.fluid_needed",
                        ghostFluid.getDisplayName(), ghostFluid.getAmount())
                        .withStyle(this.recipeBookComponent.isGhostFluidMissing()
                                ? ChatFormatting.RED : ChatFormatting.GREEN));
            }
            lines.add(Component.translatable("gui.northeast_china_delight.big_pot.fluid_interact")
                    .withStyle(ChatFormatting.DARK_GRAY));
            if (!fluid.isEmpty()) {
                lines.add(Component.translatable("gui.northeast_china_delight.big_pot.fluid_clear")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
            return;
        }
        if (this.menu.getCarried().isEmpty()
                && this.hoveredSlot != null
                && this.hoveredSlot.index == BigPotBlockEntity.MEAL_DISPLAY_SLOT
                && this.hoveredSlot.hasItem()) {
            ItemStack mealStack = this.hoveredSlot.getItem();
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(mealStack.getItem().getDescription().copy()
                    .withStyle(mealStack.getRarity().getStyleModifier()));
            ItemStack required = this.menu.getBlockEntity().getServingContainer();
            if (!required.isEmpty()) {
                tooltip.add(Component.translatable("gui.northeast_china_delight.big_pot.served_on",
                        required.getHoverName()).withStyle(ChatFormatting.GRAY));
            }
            graphics.renderComponentTooltip(this.font, tooltip, mouseX, mouseY);
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return (!this.widthTooNarrow || !this.recipeBookComponent.isVisible())
                && super.isHovering(x, y, width, height, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.recipeBookComponent.mouseClicked(mouseX, mouseY, button)) {
            setFocused(this.recipeBookComponent);
            return true;
        }
        if (button == 0 && isHoveringFluid((int) mouseX, (int) mouseY)
                && this.minecraft != null && this.minecraft.gameMode != null) {
            if (this.menu.getCarried().isEmpty() && hasShiftDown()
                    && !this.menu.getBlockEntity().getFluid().isEmpty()) {
                this.minecraft.gameMode.handleInventoryButtonClick(
                        this.menu.containerId, BigPotMenu.BUTTON_FLUID_CLEAR);
                return true;
            }
            if (!this.menu.getCarried().isEmpty()) {
                this.minecraft.gameMode.handleInventoryButtonClick(
                        this.menu.containerId, BigPotMenu.BUTTON_FLUID_INTERACT);
                return true;
            }
        }
        return this.widthTooNarrow && this.recipeBookComponent.isVisible()
                || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        boolean outside = mouseX < left || mouseY < top
                || mouseX >= left + this.imageWidth || mouseY >= top + this.imageHeight;
        return this.recipeBookComponent.hasClickedOutside(
                mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, button) && outside;
    }

    @Override
    protected void slotClicked(@NotNull Slot slot, int slotId, int mouseButton, @NotNull ClickType type) {
        super.slotClicked(slot, slotId, mouseButton, type);
        this.recipeBookComponent.slotClicked(slot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBookComponent.recipesUpdated();
    }

    @Override
    public @NotNull RecipeBookComponent getRecipeBookComponent() {
        return this.recipeBookComponent;
    }

    private void renderFluidTank(GuiGraphics graphics, int x, int y) {
        int capacity = Math.max(1, this.menu.getBlockEntity().getTankCapacity());
        FluidStack fluid = this.menu.getBlockEntity().getFluid();
        if (!fluid.isEmpty()) {
            drawFluidColumn(graphics, x, y, fluid, capacity, 1.0F);
        }
        // 配方书缺流体幽灵液位预览（半透明流体 + 淡红遮罩）
        FluidStack ghostFluid = this.recipeBookComponent.getGhostFluid();
        if (!ghostFluid.isEmpty() && this.recipeBookComponent.isGhostFluidMissing()) {
            int ghostHeight = Math.max(2, Math.min(FLUID_H, ghostFluid.getAmount() * FLUID_H / capacity));
            int ghostTop = y + FLUID_H - ghostHeight;
            RenderSystem.enableBlend();
            drawFluidColumn(graphics, x, y, ghostFluid, capacity, 0.45F);
            graphics.fill(x, ghostTop, x + FLUID_W, y + FLUID_H, 0x44FF0000);
            RenderSystem.disableBlend();
        }
        // 3 条简洁刻度线（每 1000 mB 一格）
        for (int i = 1; i < 4; i++) {
            int tickY = y + FLUID_H * i / 4;
            graphics.fill(x, tickY, x + 4, tickY + 1, 0x66000000);
        }
    }

    private void drawFluidColumn(GuiGraphics graphics, int x, int y, FluidStack fluid, int capacity, float alphaScale) {
        int height = Math.max(2, Math.min(FLUID_H, fluid.getAmount() * FLUID_H / capacity));
        int top = y + FLUID_H - height;
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation still = ext.getStillTexture(fluid);
        if (still == null) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
        int tint = ext.getTintColor(fluid);
        float a = ((tint >>> 24) & 0xFF) / 255.0F;
        if (a == 0.0F) {
            a = 1.0F;
        }
        float r = ((tint >>> 16) & 0xFF) / 255.0F;
        float g = ((tint >>> 8) & 0xFF) / 255.0F;
        float b = (tint & 0xFF) / 255.0F;
        RenderSystem.setShaderColor(r, g, b, a * alphaScale);
        graphics.enableScissor(x, top, x + FLUID_W, y + FLUID_H);
        for (int drawY = y + FLUID_H - 16; drawY + 16 > top; drawY -= 16) {
            graphics.blit(x, drawY, 0, 16, 16, sprite);
        }
        graphics.disableScissor();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private boolean isHoveringFluid(int mouseX, int mouseY) {
        return isHovering(FLUID_X, FLUID_Y, FLUID_W, FLUID_H, mouseX, mouseY);
    }
}
