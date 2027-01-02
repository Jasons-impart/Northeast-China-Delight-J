package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.client.hud.HudRenderUtils;
import com.gunmu.northeast_china_delight.api.client.hud.IStationHudProvider;
import com.gunmu.northeast_china_delight.api.client.hud.StationHudBuilder;
import com.gunmu.northeast_china_delight.api.client.hud.StationHudBuilder.Entry;
import com.gunmu.northeast_china_delight.api.client.hud.StationHudRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.List;

/**
 * 通用工作站准星 HUD 渲染引擎，驱动 {@link StationHudRegistry} 中的所有提供器。
 */
final class StationHudOverlay implements IGuiOverlay {
    static final StationHudOverlay INSTANCE = new StationHudOverlay();

    private static final ResourceLocation PANEL_TEXTURE =
            new ResourceLocation(NortheastChinaDelight.MODID, "textures/gui/station_hud_panel.png");
    private static final int TEX_SIZE = 24;
    private static final int BORDER = 6;
    private static final int PAD_X = 8;
    private static final int PAD_Y = 7;
    private static final int BAR_HEIGHT = 2;
    private static final int BAR_BG = 0x90281B12;
    private static final int SMALL_ICON = 12;
    private static final int ICON_GAP = 2;
    private static final int MIN_WIDTH = 72;

    private final StationHudBuilder builder = new StationHudBuilder();

    private StationHudOverlay() {
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.level == null) {
            return;
        }
        HitResult hitResult = mc.hitResult;
        if (!(hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        builder.reset();
        boolean matched = false;
        for (IStationHudProvider provider : StationHudRegistry.providers()) {
            if (provider.collect(mc.player, mc.level, hit, partialTick, builder) && !builder.isEmpty()) {
                matched = true;
                break;
            }
            builder.reset();
        }
        if (!matched) {
            return;
        }

        Font font = mc.font;
        long gameTime = mc.level.getGameTime();
        int contentW = MIN_WIDTH - PAD_X * 2;
        int contentH = 0;

        for (int i = 0; i < builder.size(); i++) {
            Entry e = builder.get(i);
            switch (e.type) {
                case HEADER -> {
                    int w = (e.icon.isEmpty() ? 0 : 18) + (e.text != null ? font.width(e.text) : 0);
                    contentW = Math.max(contentW, w);
                    contentH += 16;
                }
                case STATUS_LINE -> {
                    if (e.text != null) {
                        contentW = Math.max(contentW, font.width(e.text));
                    }
                    contentH += 10;
                }
                case PROGRESS_BAR -> contentH += BAR_HEIGHT + 3;
                case CYCLING_ICON_ROW -> {
                    int w = (e.text != null ? font.width(e.text) + 4 : 0) + SMALL_ICON;
                    contentW = Math.max(contentW, w);
                    contentH += SMALL_ICON + 2;
                }
                case ICON_STRIP -> {
                    int iconsW = e.iconGroups.size() * SMALL_ICON
                            + Math.max(0, e.iconGroups.size() - 1) * ICON_GAP;
                    int w = (e.text != null ? font.width(e.text) + 4 : 0) + iconsW;
                    contentW = Math.max(contentW, w);
                    contentH += SMALL_ICON + 2;
                }
            }
            if (i < builder.size() - 1) {
                contentH += 2;
            }
        }

        int panelW = contentW + PAD_X * 2;
        int panelH = contentH + PAD_Y * 2;
        int x = screenWidth / 2 + 14;
        int y = screenHeight / 2 - panelH / 2;

        HudRenderUtils.drawNineSlice(graphics, PANEL_TEXTURE, x, y, panelW, panelH, TEX_SIZE, TEX_SIZE, BORDER);

        int drawX = x + PAD_X;
        int drawY = y + PAD_Y;
        for (int i = 0; i < builder.size(); i++) {
            Entry e = builder.get(i);
            switch (e.type) {
                case HEADER -> {
                    int textX = drawX;
                    if (!e.icon.isEmpty()) {
                        graphics.renderItem(e.icon, drawX, drawY);
                        textX += 18;
                    }
                    if (e.text != null) {
                        graphics.drawString(font, e.text, textX, drawY + 4, e.color, true);
                    }
                    drawY += 16;
                }
                case STATUS_LINE -> {
                    if (e.text != null) {
                        graphics.drawString(font, e.text, drawX, drawY, e.color, true);
                    }
                    drawY += 10;
                }
                case PROGRESS_BAR -> {
                    HudRenderUtils.drawProgressBar(graphics, drawX, drawY + 1, contentW, BAR_HEIGHT,
                            e.progress, e.color, BAR_BG);
                    drawY += BAR_HEIGHT + 3;
                }
                case CYCLING_ICON_ROW -> {
                    int iconX = drawX;
                    if (e.text != null) {
                        graphics.drawString(font, e.text, drawX, drawY + 2, e.color, true);
                        iconX += font.width(e.text) + 4;
                    }
                    ItemStack stack = HudRenderUtils.pickCyclingStack(e.cyclingIcons, gameTime);
                    HudRenderUtils.renderScaledItem(graphics, stack, iconX, drawY, SMALL_ICON);
                    drawY += SMALL_ICON + 2;
                }
                case ICON_STRIP -> {
                    int iconX = drawX;
                    if (e.text != null) {
                        graphics.drawString(font, e.text, drawX, drawY + 2, e.color, true);
                        iconX += font.width(e.text) + 4;
                    }
                    for (List<ItemStack> group : e.iconGroups) {
                        ItemStack stack = HudRenderUtils.pickCyclingStack(group, gameTime);
                        HudRenderUtils.renderScaledItem(graphics, stack, iconX, drawY, SMALL_ICON);
                        iconX += SMALL_ICON + ICON_GAP;
                    }
                    drawY += SMALL_ICON + 2;
                }
            }
            if (i < builder.size() - 1) {
                drawY += 2;
            }
        }
    }
}
