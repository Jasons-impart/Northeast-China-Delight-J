package com.gunmu.northeast_china_delight.integration.jei;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe.MountType;
import com.gunmu.northeast_china_delight.client.GrillStoveRenderer;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Locale;

/** 烧烤炉 JEI 分类：紧凑无常驻文字，渲染朝前 3D 烤炉、抛起翻面动画与 FD 厨锅同款耗时/经验图标排布。 */
final class GrillRecipeCategory extends AbstractModRecipeCategory<IGrillRecipe> {
    private static final int WIDTH = 144;
    private static final int HEIGHT = 71;

    private static final int INPUT_X = 4;
    private static final int INPUT_Y = 24;
    private static final int CLAMP_X = 4;
    private static final int CLAMP_Y = 46;
    private static final int OUTPUT_X = 121;
    private static final int OUTPUT_Y = 36;

    private static final int STEP_Y = 2;
    private static final int MAX_INLINE_STEPS = 5;
    private static final int SLOT_SIZE = 18;
    private static final int ORDERED_STEP_GAP = 6;
    private static final int UNORDERED_STEP_GAP = 2;

    private static final int STOVE_CX = 55;
    private static final int STOVE_CY = 46;
    private static final float STOVE_SCALE = 36.0F;
    private static final int SHADOW_U = 0;
    private static final int SHADOW_V = 56;
    private static final int SHADOW_W = 52;
    private static final int SHADOW_H = 11;
    private static final int SHADOW_Y = 58;

    // 与 BigPotRecipeCategory / FD 厨锅完全一致的箭头、秒表、经验球相对偏移
    private static final int ARROW_X = 89;
    private static final int ARROW_Y = 36;
    private static final int TIME_ICON_DX = 4;
    private static final int TIME_ICON_DY = -7;
    private static final int EXP_ICON_DX = 3;
    private static final int EXP_ICON_DY = 11;

    private static final long PHASE_MS = 4500L;
    private static final long FLIP_MS = 400L;

    private static final ResourceLocation BIG_POT_TEX =
            DdIds.of(NortheastChinaDelight.MODID, "textures/gui/big_pot.png");
    private static final ResourceLocation WIDGETS_TEX =
            DdIds.of(NortheastChinaDelight.MODID, "textures/gui/jei_widgets.png");

    private final IDrawable timeIcon;
    private final IDrawable expIcon;

    GrillRecipeCategory(IGuiHelper gui) {
        super(gui, NortheastJeiPlugin.GRILL_TYPE, new ItemStack(ModItems.GRILL_STOVE.get()),
                ModItems.GRILL_STOVE.get().getDescription());
        this.timeIcon = gui.createDrawable(BIG_POT_TEX, 176, 56, 8, 11);
        this.expIcon = gui.createDrawable(BIG_POT_TEX, 186, 56, 9, 9);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    private static int mainYOffset(IGrillRecipe recipe) {
        return recipe.getSteps().isEmpty() ? -9 : 0;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder layout, @NotNull IGrillRecipe recipe,
            @NotNull IFocusGroup focuses) {
        int yOff = mainYOffset(recipe);
        input(layout, INPUT_X, INPUT_Y + yOff).addIngredients(recipe.getInput());

        MountType mount = recipe.getMount();
        if (mount != MountType.SKEWER) {
            String mountKey = "jei.northeast_china_delight.grill.mount." + mount.getSerializedName();
            layout.addSlot(RecipeIngredientRole.CATALYST, CLAMP_X, CLAMP_Y + yOff)
                    .setStandardSlotBackground()
                    .addItemStack(new ItemStack(ModItems.GRILL_CLAMP.get()))
                    .addRichTooltipCallback((view, tooltip) ->
                            tooltip.add(Component.translatable(mountKey).withStyle(ChatFormatting.GRAY)));
        }

        var level = Minecraft.getInstance().level;
        if (level != null) {
            output(layout, OUTPUT_X, OUTPUT_Y + yOff).addItemStack(recipe.getResultItem(level.registryAccess()));
        }

        List<Ingredient> steps = recipe.getSteps();
        if (steps.isEmpty()) {
            return;
        }
        boolean inline = steps.size() <= MAX_INLINE_STEPS;
        int startX = inline ? stepStartX(steps.size(), recipe.isOrdered()) : 0;
        int stride = recipe.isOrdered() ? SLOT_SIZE + ORDERED_STEP_GAP : SLOT_SIZE + UNORDERED_STEP_GAP;

        for (int i = 0; i < steps.size(); i++) {
            int stepNumber = i + 1;
            var slot = inline
                    ? input(layout, startX + i * stride, STEP_Y)
                    : layout.addInputSlot();
            slot.addIngredients(steps.get(i));
            if (recipe.isOrdered()) {
                slot.addRichTooltipCallback((view, tooltip) ->
                        tooltip.add(Component.translatable("jei.northeast_china_delight.grill.step", stepNumber)
                                .withStyle(ChatFormatting.GRAY)));
            } else {
                slot.addRichTooltipCallback((view, tooltip) ->
                        tooltip.add(Component.translatable("message.northeast_china_delight.grill.unordered")
                                .withStyle(ChatFormatting.GRAY)));
            }
        }
    }

    @Override
    public void createRecipeExtras(@NotNull IRecipeExtrasBuilder extras, @NotNull IGrillRecipe recipe,
            @NotNull IFocusGroup focuses) {
        int yOff = mainYOffset(recipe);
        extras.addAnimatedRecipeArrow(recipe.getCookingTicks()).setPosition(ARROW_X, ARROW_Y + yOff);

        List<Ingredient> steps = recipe.getSteps();
        if (steps.size() > MAX_INLINE_STEPS) {
            var inputs = extras.getRecipeSlots().getSlots(RecipeIngredientRole.INPUT);
            if (inputs.size() > 1) {
                extras.addScrollGridWidget(inputs.subList(1, inputs.size()), 6, 1).setPosition(18, STEP_Y);
            }
        }

        // 前景角标与序号放在 IRecipeWidget 中绘制，确保位于槽位物品之上。
        extras.addWidget(new GrillForegroundWidget(recipe));
    }

    @Override
    public void draw(@NotNull IGrillRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView,
            @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        int yOff = mainYOffset(recipe);

        // 底部柔和阴影
        graphics.blit(WIDGETS_TEX, STOVE_CX - SHADOW_W / 2, SHADOW_Y + yOff,
                SHADOW_U, SHADOW_V, SHADOW_W, SHADOW_H, 256, 256);

        // 真实 3D 烤炉 + 炉上食材 / 烤网夹（带抛起翻面动画）
        renderGrillPreview(graphics, recipe, yOff);

        // 右侧秒表与经验球图标（与 FD 厨锅相对箭头位置一致）
        int arrowY = ARROW_Y + yOff;
        timeIcon.draw(graphics, ARROW_X + TIME_ICON_DX, arrowY + TIME_ICON_DY);
        if (recipe.getExperience() > 0.0F) {
            expIcon.draw(graphics, ARROW_X + EXP_ICON_DX, arrowY + EXP_ICON_DY);
        }

        // 有序加料步骤之间的小箭头
        List<Ingredient> steps = recipe.getSteps();
        if (recipe.isOrdered() && !steps.isEmpty() && steps.size() <= MAX_INLINE_STEPS) {
            Font font = Minecraft.getInstance().font;
            int startX = stepStartX(steps.size(), true);
            int stride = SLOT_SIZE + ORDERED_STEP_GAP;
            for (int i = 0; i < steps.size() - 1; i++) {
                int arrowX = startX + i * stride + 18;
                graphics.drawString(font, ">", arrowX, STEP_Y + 4, 0xFF606060, false);
            }
        }
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull IGrillRecipe recipe,
            @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        int yOff = mainYOffset(recipe);
        int arrowY = ARROW_Y + yOff;

        // 秒表 / 箭头 / 经验球区域（对齐 BigPotRecipeCategory 热区偏移）
        if (mouseX >= ARROW_X && mouseX < ARROW_X + 24 && mouseY >= arrowY - 7 && mouseY < arrowY + 21) {
            int totalTicks = recipe.getCookingTicks();
            int halfTicks = Math.max(1, (totalTicks + 1) / 2);
            tooltip.add(Component.translatable("jei.northeast_china_delight.grill.time",
                    formatSeconds(totalTicks), formatSeconds(halfTicks)));
            if (recipe.getExperience() > 0.0F) {
                tooltip.add(Component.translatable("jei.northeast_china_delight.grill.experience",
                        formatNumber(recipe.getExperience())).withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        // 3D 烤炉区域
        if (mouseX >= 28 && mouseX < 82 && mouseY >= 20 + yOff && mouseY < 70 + yOff) {
            tooltip.add(Component.translatable(
                    "jei.northeast_china_delight.grill.mount." + recipe.getMount().getSerializedName()));
            if (!recipe.getSteps().isEmpty()) {
                String mode = recipe.isOrdered() ? "ordered" : "unordered";
                tooltip.add(Component.translatable("message.northeast_china_delight.grill." + mode)
                        .withStyle(ChatFormatting.GRAY));
            }
            if (recipe.allowsSeasoning()) {
                tooltip.add(Component.translatable("jei.northeast_china_delight.grill.seasonable")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private static int stepStartX(int count, boolean ordered) {
        int gap = ordered ? ORDERED_STEP_GAP : UNORDERED_STEP_GAP;
        int totalWidth = count * SLOT_SIZE + (count - 1) * gap;
        return (WIDTH - totalWidth) / 2;
    }

    private static void renderGrillPreview(GuiGraphics graphics, IGrillRecipe recipe, int yOff) {
        Minecraft mc = Minecraft.getInstance();
        BlockRenderDispatcher blockRenderer = mc.getBlockRenderer();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        var modelManager = mc.getModelManager();
        var missing = modelManager.getMissingModel();

        BlockState stoveState = ModBlocks.GRILL_STOVE.get().defaultBlockState();
        BakedModel stoveModel = blockRenderer.getBlockModel(stoveState);

        long now = Util.getMillis();
        long phase = now / PHASE_MS;
        long inPhase = now % PHASE_MS;
        boolean oddPhase = (phase & 1L) != 0L;

        float liftY = 0.0F;
        float flipDeg = oddPhase ? 180.0F : 0.0F;
        boolean showCooked = oddPhase;
        if (inPhase >= PHASE_MS - FLIP_MS) {
            float rawT = (inPhase - (PHASE_MS - FLIP_MS)) / (float) FLIP_MS;
            float smoothT = rawT * rawT * (3.0F - 2.0F * rawT);
            liftY = Mth.sin(rawT * Mth.PI) * 0.28F;
            flipDeg = (oddPhase ? 180.0F : 0.0F) + smoothT * 180.0F;
            showCooked = oddPhase ^ (rawT >= 0.5F);
        }

        ItemStack[] candidates = recipe.getInput().getItems();
        ItemStack rawFood = candidates.length > 0
                ? candidates[(int) ((now / 1000L) % candidates.length)]
                : ItemStack.EMPTY;
        ItemStack previewFood = rawFood;
        if (showCooked && mc.level != null) {
            ItemStack cooked = recipe.getResultItem(mc.level.registryAccess());
            if (!cooked.isEmpty()) {
                previewFood = cooked;
            }
        }

        MountType mount = recipe.getMount();
        boolean showClamp = switch (mount) {
            case CLAMP -> true;
            case SKEWER -> false;
            // ANY 每完整生熟循环（9 秒）切换一次直架与烤网夹，避免半空闪变。
            case ANY -> ((phase / 2L) & 1L) != 0L;
        };

        graphics.flush();
        Lighting.setupFor3DItems();

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(STOVE_CX, STOVE_CY + yOff, 100.0F);
        pose.mulPoseMatrix(new Matrix4f().scaling(1.0F, -1.0F, 1.0F));
        pose.scale(STOVE_SCALE, STOVE_SCALE, STOVE_SCALE);
        pose.mulPose(Axis.XP.rotationDegrees(25.0F));
        // 旋转到 +145°，使烤网夹把手与烤串签柄面向观察者前侧。
        pose.mulPose(Axis.YP.rotationDegrees(145.0F));
        pose.translate(-0.5F, -0.5F, -0.5F);

        var buffers = graphics.bufferSource();
        var cutout = buffers.getBuffer(RenderType.cutout());

        // 烤炉本体
        blockRenderer.getModelRenderer().renderModel(pose.last(), cutout, stoveState, stoveModel,
                1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY, RenderType.cutout());

        // 炉上实景食材 / 烤网夹（对齐 GrillStoveRenderer 局部坐标并叠加翻面动画）
        pose.translate(0.5F, 0.0F, 0.5F);
        if (showClamp) {
            pose.pushPose();
            pose.translate(0.0F, GrillStoveRenderer.CLAMP_CENTER_Y + liftY, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(flipDeg));

            BakedModel baseModel = modelManager.getModel(GrillStoveRenderer.CLAMP_BASE_MODEL);
            if (baseModel != missing) {
                pose.pushPose();
                pose.translate(-0.5F, -GrillStoveRenderer.CLAMP_CENTER_Y, -0.5F);
                blockRenderer.getModelRenderer().renderModel(pose.last(), cutout, null, baseModel,
                        1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        ModelData.EMPTY, RenderType.cutout());
                pose.popPose();
            }

            BakedModel lidModel = modelManager.getModel(GrillStoveRenderer.CLAMP_LID_MODEL);
            if (lidModel != missing) {
                pose.pushPose();
                pose.translate(-0.5F, -GrillStoveRenderer.CLAMP_CENTER_Y, -0.5F);
                blockRenderer.getModelRenderer().renderModel(pose.last(), cutout, null, lidModel,
                        1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        ModelData.EMPTY, RenderType.cutout());
                pose.popPose();
            }

            if (!previewFood.isEmpty()) {
                graphics.flush();
                Lighting.setupForFlatItems();
                pose.pushPose();
                // 使用 -90° 让物品正面法线朝上迎向光源，再绕 Z 轴 180° 对正头尾，配合 FlatItems 照明防止翻面发黑。
                pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
                pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
                float scale = GrillStoveRenderer.CLAMP_FOOD_SCALE;
                pose.scale(scale, scale, scale);
                itemRenderer.renderStatic(previewFood, ItemDisplayContext.FIXED,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, mc.level, 0);
                pose.popPose();
                graphics.flush();
                Lighting.setupFor3DItems();
            }
            pose.popPose();
        } else if (!previewFood.isEmpty()) {
            graphics.flush();
            Lighting.setupForFlatItems();
            pose.pushPose();
            pose.translate(0.0F, GrillStoveRenderer.RIM_Y + liftY, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(flipDeg));
            pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(135.0F));
            float scale = GrillStoveRenderer.SKEWER_SCALE;
            pose.scale(scale, scale, scale);
            itemRenderer.renderStatic(previewFood, ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, mc.level, 0);
            pose.popPose();
            graphics.flush();
            Lighting.setupFor3DItems();
        }

        pose.popPose();
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    private static String formatSeconds(int ticks) {
        if (ticks % 20 == 0) {
            return String.valueOf(ticks / 20);
        }
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0F);
    }

    private static String formatNumber(float value) {
        String formatted = String.format(Locale.ROOT, "%.2f", value);
        int end = formatted.length();
        while (end > 0 && formatted.charAt(end - 1) == '0') {
            end--;
        }
        if (end > 0 && formatted.charAt(end - 1) == '.') {
            end--;
        }
        return end == 0 ? "0" : formatted.substring(0, end);
    }

    /** 前景叠加层：在槽位物品之上绘制 ANY 烤夹槽的 ? 角标与有序加料步骤序号。 */
    private static final class GrillForegroundWidget implements IRecipeWidget {
        private final IGrillRecipe recipe;

        private GrillForegroundWidget(IGrillRecipe recipe) {
            this.recipe = recipe;
        }

        @Override
        public @NotNull ScreenPosition getPosition() {
            return new ScreenPosition(0, 0);
        }

        @Override
        public void drawWidget(@NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            Font font = Minecraft.getInstance().font;
            PoseStack pose = graphics.pose();
            int yOff = mainYOffset(recipe);

            // ANY 模式在烤夹槽右下角标注“?”角标
            if (recipe.getMount() == MountType.ANY) {
                pose.pushPose();
                pose.translate(0.0F, 0.0F, 300.0F);
                graphics.drawString(font, "?", CLAMP_X + 11, CLAMP_Y + yOff + 9, 0xFFFFE066, true);
                pose.popPose();
            }

            // 有序加料在每个槽位左上角绘制缩小序号
            List<Ingredient> steps = recipe.getSteps();
            if (recipe.isOrdered() && !steps.isEmpty() && steps.size() <= MAX_INLINE_STEPS) {
                int startX = stepStartX(steps.size(), true);
                int stride = SLOT_SIZE + ORDERED_STEP_GAP;
                for (int i = 0; i < steps.size(); i++) {
                    String num = String.valueOf(i + 1);
                    pose.pushPose();
                    pose.translate(startX + i * stride, STEP_Y, 300.0F);
                    pose.scale(0.75F, 0.75F, 1.0F);
                    graphics.drawString(font, num, 0, 0, 0xFFFFFFFF, true);
                    pose.popPose();
                }
            }
        }
    }
}
