package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.api.client.hud.HudRenderUtils;
import com.gunmu.northeast_china_delight.api.client.hud.IStationHudProvider;
import com.gunmu.northeast_china_delight.api.client.hud.StationHudBuilder;
import com.gunmu.northeast_china_delight.common.block.station.GrillStoveBlock;
import com.gunmu.northeast_china_delight.common.blockentity.GrillSlot.SlotRole;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.item.GrillMasterBandanaItem;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 烧烤炉准星 HUD 业务提供器（需佩戴烧烤师头巾）。
 */
final class GrillHudProvider implements IStationHudProvider {
    static final GrillHudProvider INSTANCE = new GrillHudProvider();

    private static final int COLOR_DONE = 0xFF7CE87C;
    private static final int COLOR_WAIT_FLIP = 0xFFFFBD4A;
    private static final int COLOR_NEED_STEP = 0xFF7CE0FF;
    private static final int COLOR_TEXT_WARM = 0xFFF3E6D3;

    private static final int BAR_WAIT_FLIP = 0xFFFFC247;
    private static final int SIDE1_C0 = 0xF2C96B;
    private static final int SIDE1_C1 = 0xF28C28;
    private static final int SIDE1_C2 = 0xFFAA2B;
    private static final int SIDE2_C0 = 0xF28C28;
    private static final int SIDE2_C1 = 0xE5C545;
    private static final int SIDE2_C2 = 0x7CE87C;

    private GrillHudProvider() {
    }

    @Override
    public boolean collect(Player player, Level level, BlockHitResult hit, float partialTick, StationHudBuilder out) {
        if (!GrillMasterBandanaItem.isWearing(player)) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof GrillStoveBlock)) {
            return false;
        }
        if (!(level.getBlockEntity(pos) instanceof GrillStoveBlockEntity grill)) {
            return false;
        }

        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        int rawIndex = GrillStoveBlock.slotIndex(state.getValue(GrillStoveBlock.FACING), local);
        int slot = grill.resolvePrimaryIndexPublic(rawIndex);
        SlotRole role = grill.getSlotRole(slot);
        if (role == SlotRole.EMPTY || role == SlotRole.CLAMP_SECONDARY) {
            return false;
        }

        ItemStack display = grill.getDisplayItem(slot);
        if (display.isEmpty()) {
            if (role == SlotRole.CLAMP_PRIMARY) {
                out.header(new ItemStack(ModItems.GRILL_CLAMP.get()),
                        Component.translatable("hud.northeast_china_delight.grill.empty_clamp"));
                out.statusLine(Component.translatable("hud.northeast_china_delight.grill.put_clamp_food"),
                        COLOR_TEXT_WARM);
                return true;
            }
            return false;
        }

        out.header(display, display.getHoverName());

        long gameTime = level.getGameTime();
        List<ItemStack> nextIcons = grill.getNextStepIcons(slot);
        boolean hasPendingStep = !nextIcons.isEmpty();

        if (grill.isFinished(slot)) {
            out.statusLine(Component.translatable("hud.northeast_china_delight.grill.done"), COLOR_DONE);
            out.progressBar(1.0F, COLOR_DONE);
        } else if (grill.isWaitingFlip(slot)) {
            out.statusLine(Component.translatable("hud.northeast_china_delight.grill.wait_flip"), COLOR_WAIT_FLIP);
            out.progressBar(1.0F, BAR_WAIT_FLIP);
        } else {
            boolean otherDone = grill.isOtherSideCooked(slot);
            float rem = grill.getCurrentSideRemainingSeconds(slot, gameTime, partialTick);
            float progress = grill.getCurrentSideProgress(slot, gameTime, partialTick);
            if (rem <= 0.01F && otherDone && hasPendingStep) {
                out.statusLine(Component.translatable("hud.northeast_china_delight.grill.need_step"), COLOR_NEED_STEP);
                out.progressBar(1.0F, COLOR_NEED_STEP);
            } else {
                int seconds = Math.max(1, Mth.ceil(rem));
                String key = otherDone
                        ? "hud.northeast_china_delight.grill.finish_in"
                        : "hud.northeast_china_delight.grill.flip_in";
                int rgb = otherDone
                        ? HudRenderUtils.lerpRgb3(SIDE2_C0, SIDE2_C1, SIDE2_C2, progress)
                        : HudRenderUtils.lerpRgb3(SIDE1_C0, SIDE1_C1, SIDE1_C2, progress);
                int barArgb = 0xFF000000 | rgb;
                out.statusLine(Component.translatable(key, seconds), COLOR_TEXT_WARM);
                out.progressBar(progress, barArgb);
            }
        }

        if (hasPendingStep && !grill.isFinished(slot)) {
            out.cyclingIconRow(Component.translatable("hud.northeast_china_delight.grill.next_icon"), nextIcons);
        }

        List<List<ItemStack>> bonusGroups = grill.getBonusIconGroups(slot);
        if (!bonusGroups.isEmpty()) {
            out.iconStrip(null, bonusGroups);
        }

        return true;
    }
}
