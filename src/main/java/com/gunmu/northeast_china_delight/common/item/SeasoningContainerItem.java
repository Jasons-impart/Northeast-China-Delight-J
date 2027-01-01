package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry;
import com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry.Entry;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.Nullable;

import static com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry.BOTTLE_MB;
import static com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry.JAR_MB;
import static com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry.findByFluid;
import static com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry.findByItem;

/** Stackable, indivisible containers. The returned stack replaces the single input on execution. */
public class SeasoningContainerItem extends Item {
    public SeasoningContainerItem(Properties properties) {
        super(properties);
    }

    public static boolean isFilled(ItemStack stack) {
        return SeasoningFluidRegistry.findByItem(stack.getItem()).isPresent();
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new Handler(stack);
    }

    public static final class Handler implements IFluidHandlerItem, ICapabilityProvider {
        private final LazyOptional<IFluidHandlerItem> capability = LazyOptional.of(() -> this);
        private ItemStack container;

        public Handler(ItemStack stack) {
            container = stack;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
            return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(cap, capability);
        }

        @Override
        public ItemStack getContainer() {
            return container;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public int getTankCapacity(int tank) {
            if (tank != 0 || container.isEmpty()) {
                return 0;
            }
            if (container.is(Items.GLASS_BOTTLE)) {
                return BOTTLE_MB;
            }
            if (container.is(FluidRegistryHelper.EMPTY_JAR.get())) {
                return JAR_MB;
            }
            return findByItem(container.getItem()).map(e -> e.getCapacity(container.getItem())).orElse(0);
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            if (tank != 0 || container.isEmpty()) {
                return FluidStack.EMPTY;
            }
            return findByItem(container.getItem())
                    .map(e -> new FluidStack(e.fluid(), e.getCapacity(container.getItem())))
                    .orElse(FluidStack.EMPTY);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && !stack.isEmpty() && !stack.hasTag() && findByFluid(stack.getFluid()).isPresent();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!isFluidValid(0, resource) || isFilled(container)) {
                return 0;
            }
            int amount = getTankCapacity(0);
            if (amount == 0 || resource.getAmount() < amount) {
                return 0;
            }
            // Create probes a stack, then executes against a single copy. Never replace a whole stack.
            if (action.execute()) {
                if (container.getCount() != 1) {
                    return 0;
                }
                Entry entry = findByFluid(resource.getFluid()).orElseThrow();
                container = new ItemStack(amount == BOTTLE_MB ? entry.bottle() : entry.jar());
            }
            return amount;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return getFluidInTank(0).isFluidEqual(resource) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack contents = getFluidInTank(0);
            if (contents.isEmpty() || contents.getAmount() > maxDrain) {
                return FluidStack.EMPTY;
            }
            if (action.execute()) {
                if (container.getCount() != 1) {
                    return FluidStack.EMPTY;
                }
                container = container.getCraftingRemainingItem();
            }
            return contents;
        }
    }
}
