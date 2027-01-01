package com.gunmu.northeast_china_delight.integration.create;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.crafting.DryingRecipes;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public class ModFanProcessingTypes {
    public static final DeferredRegister<FanProcessingType> FAN_PROCESSING_TYPES =
            DeferredRegister.create(CreateRegistries.FAN_PROCESSING_TYPE, NortheastChinaDelight.MODID);

    public static final Supplier<FanProcessingType> DRYING =
            FAN_PROCESSING_TYPES.register("drying", DryingType::new);

    public static void register(IEventBus bus) {
        FAN_PROCESSING_TYPES.register(bus);
    }

    private static class DryingType implements FanProcessingType {
        // 只在风扇出口提供兜底类型。透风标签和碰撞形状由 Create 判断，后续气流仍可遇到催化剂。
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            if (!level.getFluidState(pos).isEmpty()) {
                return false;
            }
            for (Direction direction : Direction.values()) {
                BlockPos fanPos = pos.relative(direction);
                if (!level.hasChunkAt(fanPos)) {
                    continue;
                }
                BlockState fanState = level.getBlockState(fanPos);
                if (fanState.getBlock() instanceof EncasedFanBlock
                        && fanState.getValue(EncasedFanBlock.FACING) == direction.getOpposite()
                        && level.getBlockEntity(fanPos) instanceof EncasedFanBlockEntity fan
                        && fan.getSpeed() != 0.0F
                        && AirCurrent.getFlowLimit(level, fanPos, 1.0F, direction.getOpposite()) >= 1.0F) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public int getPriority() {
            return 0;
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            return DryingRecipes.byInput(level.getRecipeManager(), stack) != null;
        }

        @Override
        public List<ItemStack> process(ItemStack stack, Level level) {
            DryingRecipes.Recipe recipe = DryingRecipes.byInput(level.getRecipeManager(), stack);
            return recipe == null ? null : recipe.process(stack);
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            if (level.random.nextInt(6) != 0) {
                return;
            }
            RandomSource rand = level.random;
            level.addParticle(
                    ParticleTypes.CLOUD,
                    pos.x + (rand.nextFloat() - 0.5) * 0.5,
                    pos.y + 0.4,
                    pos.z + (rand.nextFloat() - 0.5) * 0.5,
                    0, 0.02, 0
            );
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess access, RandomSource rand) {
            float t = rand.nextFloat() * 0.4F;
            int r = (int) (0xFF + (0xE8 - 0xFF) * t);
            int g = (int) (0xFF + (0xDC - 0xFF) * t);
            int b = (int) (0xFF + (0xC8 - 0xFF) * t);
            access.setColor((r << 16) | (g << 8) | b);
            access.setAlpha(1.0F);
            if (rand.nextFloat() < 1F / 32F) {
                access.spawnExtraParticle(ParticleTypes.CLOUD, 0.12F);
            }
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
        }
    }
}
