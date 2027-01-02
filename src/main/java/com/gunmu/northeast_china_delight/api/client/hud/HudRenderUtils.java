package com.gunmu.northeast_china_delight.api.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 工作站准星 HUD 通用绘制工具（仅客户端）。
 */
public final class HudRenderUtils {
    private HudRenderUtils() {
    }

    /**
     * 标准 9-slice 九宫格贴图绘制。
     */
    public static void drawNineSlice(GuiGraphics graphics, ResourceLocation texture,
            int x, int y, int width, int height,
            int texWidth, int texHeight, int border) {
        int b = Math.min(border, Math.min(width / 2, height / 2));
        int centerW = width - b * 2;
        int centerH = height - b * 2;
        int texCenterW = texWidth - border * 2;
        int texCenterH = texHeight - border * 2;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // 四角
        graphics.blit(texture, x, y, b, b, 0, 0, border, border, texWidth, texHeight);
        graphics.blit(texture, x + width - b, y, b, b, texWidth - border, 0, border, border, texWidth, texHeight);
        graphics.blit(texture, x, y + height - b, b, b, 0, texHeight - border, border, border, texWidth, texHeight);
        graphics.blit(texture, x + width - b, y + height - b, b, b,
                texWidth - border, texHeight - border, border, border, texWidth, texHeight);

        // 四边
        if (centerW > 0) {
            graphics.blit(texture, x + b, y, centerW, b, border, 0, texCenterW, border, texWidth, texHeight);
            graphics.blit(texture, x + b, y + height - b, centerW, b,
                    border, texHeight - border, texCenterW, border, texWidth, texHeight);
        }
        if (centerH > 0) {
            graphics.blit(texture, x, y + b, b, centerH, 0, border, border, texCenterH, texWidth, texHeight);
            graphics.blit(texture, x + width - b, y + b, b, centerH,
                    texWidth - border, border, border, texCenterH, texWidth, texHeight);
        }

        // 中央
        if (centerW > 0 && centerH > 0) {
            graphics.blit(texture, x + b, y + b, centerW, centerH,
                    border, border, texCenterW, texCenterH, texWidth, texHeight);
        }
    }

    /**
     * 绘制 2px（或指定高度）的平滑迷你进度条。
     */
    public static void drawProgressBar(GuiGraphics graphics, int x, int y, int width, int height,
            float progress, int fillArgb, int bgArgb) {
        if (width <= 0 || height <= 0) {
            return;
        }
        float clamped = Mth.clamp(progress, 0.0F, 1.0F);
        graphics.fill(x, y, x + width, y + height, bgArgb);
        int fillW = Mth.ceil(width * clamped);
        if (fillW > 0) {
            graphics.fill(x, y, x + Math.min(width, fillW), y + height, fillArgb);
        }
    }

    /**
     * 按目标尺寸缩放渲染物品图标（默认原版物品为 16×16）。
     */
    public static void renderScaledItem(GuiGraphics graphics, ItemStack stack, int x, int y, float size) {
        if (stack.isEmpty() || size <= 0.0F) {
            return;
        }
        float scale = size / 16.0F;
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(scale, scale, 1.0F);
        graphics.renderItem(stack, 0, 0);
        pose.popPose();
    }

    public static int lerpRgb(int c0, int c1, float t) {
        float c = Mth.clamp(t, 0.0F, 1.0F);
        int r0 = (c0 >> 16) & 0xFF;
        int g0 = (c0 >> 8) & 0xFF;
        int b0 = c0 & 0xFF;
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;
        int r = Mth.clamp((int) Mth.lerp(c, r0, r1), 0, 255);
        int g = Mth.clamp((int) Mth.lerp(c, g0, g1), 0, 255);
        int b = Mth.clamp((int) Mth.lerp(c, b0, b1), 0, 255);
        return (r << 16) | (g << 8) | b;
    }

    public static int lerpRgb3(int c0, int c1, int c2, float t) {
        float c = Mth.clamp(t, 0.0F, 1.0F);
        return c <= 0.5F
                ? lerpRgb(c0, c1, c * 2.0F)
                : lerpRgb(c1, c2, (c - 0.5F) * 2.0F);
    }

    public static ItemStack pickCyclingStack(List<ItemStack> candidates, long gameTime) {
        if (candidates == null || candidates.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        int idx = (int) (Math.floorDiv(gameTime, 20L) % candidates.size());
        return candidates.get(idx);
    }
}
