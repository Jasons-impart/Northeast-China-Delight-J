package com.gunmu.northeast_china_delight.common.advancement;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** 原版没有对应触发器的进度使用 {@code minecraft:impossible}，由玩法代码授予。 */
public final class ModAdvancements {
    public static final ResourceLocation POUND = id("pound");
    public static final ResourceLocation STARE = id("stare");
    public static final ResourceLocation VISIT_ALL_YARDS = id("visit_all_yards");
    public static final ResourceLocation STOKE_STOVE = id("stoke_stove");
    public static final ResourceLocation PUMP_WATER = id("pump_water");
    public static final ResourceLocation WASH_FACE = id("wash_face");
    public static final ResourceLocation BRUSH = id("brush");
    public static final ResourceLocation VAT_FLUID = id("vat_fluid");

    private ModAdvancements() {
    }

    /** 数据包可能移除进度或判据，缺失时跳过。 */
    public static void award(ServerPlayer player, ResourceLocation advancementId, String criterion) {
        if (player.getServer() == null) {
            return;
        }
        Advancement advancement = player.getServer().getAdvancements().getAdvancement(advancementId);
        if (advancement != null && advancement.getCriteria().containsKey(criterion)) {
            player.getAdvancements().award(advancement, criterion);
        }
    }

    /** 判据名须与 {@code visit_all_yards.json} 中的模板短名一致。 */
    public static String yardCriterion(String templateId) {
        int colon = templateId.indexOf(':');
        String path = colon < 0 ? templateId : templateId.substring(colon + 1);
        String prefix = "northeast_yard_";
        return path.startsWith(prefix) ? path.substring(prefix.length()) : path;
    }

    private static ResourceLocation id(String path) {
        return DdIds.of(NortheastChinaDelight.MODID, path);
    }
}
