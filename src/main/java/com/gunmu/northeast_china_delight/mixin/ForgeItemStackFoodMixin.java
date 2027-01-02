package com.gunmu.northeast_china_delight.mixin;

import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningNbt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class ForgeItemStackFoodMixin implements IForgeItemStack {
    @Override
    @Nullable
    public FoodProperties getFoodProperties(@Nullable LivingEntity entity) {
        ItemStack self = (ItemStack) (Object) this;
        FoodProperties base = self.getItem().getFoodProperties(self, entity);
        if (base == null) {
            return null;
        }
        return GrillSeasoningNbt.mergeFoodProperties(self, base);
    }
}
