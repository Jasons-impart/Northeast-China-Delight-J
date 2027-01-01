package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.event.GrillCookEvent;
import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.blockentity.base.AbstractStationBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.items.IItemHandler;

import java.util.List;

public final class GrillStoveBlockEntity extends AbstractStationBlockEntity {
    private int displayRevision;
    private final GrillSlot[] slots = {new GrillSlot(), new GrillSlot(), new GrillSlot(), new GrillSlot()};

    public GrillStoveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRILL_STOVE.get(), pos, state, 4, 0);
    }

    /** Local invalidation token for tooltip caches. Never saved or sent. */
    public int getDisplayRevision() {
        return displayRevision;
    }

    public boolean isFinished(int index) {
        return slots[index].isFinished();
    }

    public List<ItemStack> getAppliedSeasonings(int index) {
        return slots[index].getAppliedSeasonings();
    }

    public boolean use(Player player, InteractionHand hand, int index) {
        ItemStack held = player.getItemInHand(hand);
        GrillSlot slot = slots[index];
        ItemStack base = inventory.getStackInSlot(index);
        if (base.isEmpty()) {
            if (held.isEmpty() || !slot.resolve(level, held.copyWithCount(1))) {
                return false;
            }
            inventory.setStackInSlot(index, StationUse.take(player, hand));
        } else if (slot.isFinished() || held.isEmpty() && player.isShiftKeyDown()) {
            slot.reset(false);
            StationUse.give(player, inventory.extractItem(index, 64, false));
        } else {
            if (held.isEmpty()) {
                return false;
            }
            if (!slot.season(level, base, held)) {
                player.displayClientMessage(Component.translatable(
                        "message.northeast_china_delight.grill.rejected"), true);
                return false;
            }
            StationUse.consume(player, hand);
            StationUse.award(player, ModAdvancements.BRUSH, "brush");
            markDirtyAndSync();
            ((ServerLevel) level).sendParticles(ParticleTypes.POOF,
                    worldPosition.getX() + 0.25 + (index % 2) * 0.5, worldPosition.getY() + 1.1,
                    worldPosition.getZ() + 0.25 + (index / 2) * 0.5, 5, 0.08, 0.04, 0.08, 0.01);
            level.playSound(null, worldPosition, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.35F, 1.6F);
        }
        return true;
    }

    public void tick() {
        boolean active = false;
        boolean changed = false;
        for (int i = 0; i < slots.length; i++) {
            GrillSlot slot = slots[i];
            ItemStack base = inventory.getStackInSlot(i);
            if (slot.isFinished() || base.isEmpty()) {
                continue;
            }
            active = true;
            var recipe = slot.tick(level, base);
            if (recipe == null) {
                continue;
            }
            var event = new GrillCookEvent(level, worldPosition, recipe.getId(), i,
                    recipe.getResultItem(level.registryAccess()));
            if (MinecraftForge.EVENT_BUS.post(event)) {
                continue;
            }
            slot.reset(true);
            inventory.setStackInSlot(i, event.getOutput());
            changed = true;
        }
        if (changed) {
            setChanged();
        } else if (active && level != null && level.getGameTime() % 20 == 0) {
            markChunkDirtyOnly();
        }
    }

    // Automation can place one base per free slot and take finished portions only.
    // Seasoning requires an explicit interaction, as it can return a container.
    @Override
    protected IItemHandler getItemHandler(Direction side) {
        return new GrillItemHandler();
    }

    @Override
    protected void writeStation(CompoundTag tag, boolean update) {
        for (int i = 0; i < slots.length; i++) {
            tag.put("Grill" + i, slots[i].save(update));
        }
    }

    @Override
    protected void readStation(CompoundTag tag, boolean update) {
        displayRevision++;
        for (int i = 0; i < slots.length; i++) {
            slots[i].load(tag.getCompound("Grill" + i));
        }
    }

    private final class GrillItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return slots.length;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return level != null && !stack.isEmpty() && GrillSlot.canAcceptBase(level, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!getStackInSlot(slot).isEmpty() || !isItemValid(slot, stack)) {
                return stack;
            }
            if (!simulate) {
                slots[slot].reset(false);
                inventory.setStackInSlot(slot, stack.copyWithCount(1));
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || !slots[slot].isFinished()) {
                return ItemStack.EMPTY;
            }
            var stack = getStackInSlot(slot);
            if (!simulate && Math.min(amount, stack.getMaxStackSize()) >= stack.getCount()) {
                slots[slot].reset(false);
            }
            return inventory.extractItem(slot, amount, simulate);
        }
    }
}
