package com.gunmu.northeast_china_delight.api.client.hud;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 通用工作站准星 HUD 内容提供器（仅客户端）。
 */
@FunctionalInterface
public interface IStationHudProvider {
    /**
     * 若当前命中方块需要显示准星 HUD，向 {@code out} 填入条目并返回 {@code true}。
     */
    boolean collect(Player player, Level level, BlockHitResult hit, float partialTick, StationHudBuilder out);
}
