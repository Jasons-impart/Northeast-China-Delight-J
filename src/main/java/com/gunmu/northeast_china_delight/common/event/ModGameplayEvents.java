package com.gunmu.northeast_china_delight.common.event;

import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.block.crop.GinsengCropBlock;
import com.gunmu.northeast_china_delight.common.item.NortheastOutfit;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModFluids;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ModGameplayEvents {
    private ModGameplayEvents() {
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof EnderMan)) {
            return;
        }
        LivingEntity target = event.getNewTarget();
        if (!(target instanceof ServerPlayer player)) {
            return;
        }
        if (!NortheastOutfit.isComplete(player)) {
            return;
        }
        ModAdvancements.award(player, ModAdvancements.STARE, "stare");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGinsengSoilBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Player player = event.getPlayer();
        if (player == null) {
            return;
        }
        BlockPos abovePos = event.getPos().above();
        BlockPos plantPos = abovePos;
        BlockState plant = level.getBlockState(plantPos);
        boolean snowBetween = plant.is(Blocks.SNOW);
        if (snowBetween) {
            plantPos = plantPos.above();
            plant = level.getBlockState(plantPos);
        }
        if (!plant.is(ModBlocks.GINSENG_CROP.get())) {
            return;
        }
        boolean creative = player.isCreative();
        if (!creative && (!player.getMainHandItem().isEmpty()
                || plant.getValue(GinsengCropBlock.AGE) < GinsengCropBlock.MAX_AGE)) {
            return;
        }
        // BreakEvent 在真正破坏前发出，后续监听器仍可取消。tell 总是排队，execute 在主线程会立即执行。
        BlockPos cropPos = plantPos.immutable();
        BlockState expected = plant;
        level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
            if (event.isCanceled() || !level.hasChunkAt(cropPos)
                    || level.getBlockState(event.getPos()).is(event.getState().getBlock())
                    || level.getBlockState(cropPos) != expected || expected.canSurvive(level, cropPos)) {
                return;
            }
            if (level.removeBlock(cropPos, false) && !creative) {
                Block.popResource(level, cropPos, new ItemStack(ModItems.GINSENG.get()));
                Block.popResource(level, cropPos,
                        new ItemStack(ModItems.GINSENG_SEEDS.get(), 1 + level.random.nextInt(2)));
            }
        }));
    }

    @SubscribeEvent
    public static void onFurnaceFuel(FurnaceFuelBurnTimeEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(ModItems.CORN_STALK.get())) {
            event.setBurnTime(200);
        } else if (stack.is(ModItems.ANIMAL_OIL.get())) {
            event.setBurnTime(800);
        } else if (stack.is(ModFluids.ANIMAL_OIL.jar().get())) {
            event.setBurnTime(160);
        } else if (stack.is(ModItems.ANIMAL_OIL_BLOCK_ITEM.get())) {
            event.setBurnTime(3200);
        }
    }
}
