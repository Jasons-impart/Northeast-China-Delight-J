package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.api.loot.IModLootInfoProvider;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** 仅替换鱼类掉落，宝藏和杂物沿用原结果。 */
public class NortheastFishingLootModifier extends LootModifier implements IModLootInfoProvider {
    public static final int HAIRTAIL_HORIZONTAL_RANGE = 150;
    public static final int HAIRTAIL_VERTICAL_RANGE = 20;
    public static final int OYSTER_BIOME_RANGE = 30;

    private static final Entry[] GENERAL = {
            new Entry(() -> Items.COD, 45), new Entry(() -> Items.SALMON, 25),
            new Entry(() -> Items.PUFFERFISH, 13), new Entry(() -> Items.TROPICAL_FISH, 2),
            new Entry(ModItems.SHRIMP, 15)
    };

    private static final Entry[] OYSTER = {
            new Entry(() -> Items.COD, 30), new Entry(() -> Items.SALMON, 25),
            new Entry(() -> Items.PUFFERFISH, 13), new Entry(() -> Items.TROPICAL_FISH, 2),
            new Entry(ModItems.SHRIMP, 15), new Entry(ModItems.OYSTER, 15)
    };

    private static final Entry[] HAIRTAIL = {
            new Entry(() -> Items.COD, 25), new Entry(() -> Items.SALMON, 25),
            new Entry(ModItems.HAIRTAIL, 25), new Entry(ModItems.SEA_CUCUMBER, 25)
    };

    public static final Codec<NortheastFishingLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, NortheastFishingLootModifier::new));

    public NortheastFishingLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    public static boolean isColdDeepOcean(ServerLevel level, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        return biome.is(Biomes.DEEP_COLD_OCEAN) || biome.is(Biomes.DEEP_FROZEN_OCEAN);
    }

    public static boolean isOpenWater(ServerLevel level, BlockPos surface) {
        return isOpenWater(surface, level.getChunkSource()::getChunkNow);
    }

    /** 每次越过区块边界才重新查询，未加载的区块不能算作连续水域。 */
    public static boolean isOpenWater(BlockPos surface, LoadedChunks chunks) {
        int originX = surface.getX() >> 4, originZ = surface.getZ() >> 4;
        var center = chunks.get(originX, originZ);
        if (center == null) {
            return false;
        }
        var cursor = surface.mutable();
        for (int i = 0; i < HAIRTAIL_VERTICAL_RANGE; i++) {
            if (!isWater(center.getBlockState(cursor.move(Direction.DOWN)))) {
                return false;
            }
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            cursor.set(surface);
            var chunk = center;
            int chunkX = originX, chunkZ = originZ;
            for (int i = 0; i < HAIRTAIL_HORIZONTAL_RANGE; i++) {
                cursor.move(direction);
                int cx = cursor.getX() >> 4, cz = cursor.getZ() >> 4;
                if (cx != chunkX || cz != chunkZ) {
                    chunkX = cx;
                    chunkZ = cz;
                    chunk = chunks.get(cx, cz);
                    if (chunk == null) {
                        return false;
                    }
                }
                if (!isWaterOrIce(chunk.getBlockState(cursor))) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        int fishIndex = indexOfFish(generatedLoot);
        if (fishIndex < 0) {
            return generatedLoot;
        }
        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
        if (origin == null) {
            return generatedLoot;
        }
        ServerLevel level = context.getLevel();
        BlockPos bobber = BlockPos.containing(origin.x, origin.y, origin.z);
        BlockPos surface = waterSurface(level, bobber);
        if (surface == null) {
            return generatedLoot;
        }

        Entry[] table;
        if (isColdDeepOcean(level, surface) && isOpenWater(level, surface)) {
            table = HAIRTAIL;
        } else if (isRiverNearOcean(level, surface)) {
            table = OYSTER;
        } else {
            table = GENERAL;
        }
        generatedLoot.set(fishIndex, roll(context, table));
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    public List<LootItemCondition> conditions() {
        return List.of(conditions);
    }

    @Override
    public List<IModLootInfoProvider.Table> tables() {
        return List.of(
                table("GENERAL", GENERAL),
                table("OYSTER", OYSTER),
                table("HAIRTAIL", HAIRTAIL));
    }

    private static ItemStack roll(LootContext context, Entry[] table) {
        int total = 0;
        for (Entry entry : table) {
            total += entry.weight;
        }
        int roll = context.getRandom().nextInt(total);
        for (Entry entry : table) {
            roll -= entry.weight;
            if (roll < 0) {
                return new ItemStack(entry.item.get());
            }
        }
        return new ItemStack(Items.COD);
    }

    private static boolean isRiverNearOcean(ServerLevel level, BlockPos surface) {
        boolean river = false;
        boolean ocean = false;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -OYSTER_BIOME_RANGE; dx <= OYSTER_BIOME_RANGE; dx += 5) {
            for (int dz = -OYSTER_BIOME_RANGE; dz <= OYSTER_BIOME_RANGE; dz += 5) {
                if (dx * dx + dz * dz > OYSTER_BIOME_RANGE * OYSTER_BIOME_RANGE) {
                    continue;
                }
                cursor.set(surface.getX() + dx, surface.getY(), surface.getZ() + dz);
                if (!level.isLoaded(cursor)) {
                    continue;
                }
                Holder<Biome> biome = level.getBiome(cursor);
                river |= biome.is(BiomeTags.IS_RIVER);
                ocean |= biome.is(BiomeTags.IS_OCEAN);
                if (river && ocean) {
                    return true;
                }
            }
        }
        return false;
    }

    private static BlockPos waterSurface(ServerLevel level, BlockPos bobber) {
        if (isWater(level, bobber)) {
            return bobber;
        }
        BlockPos below = bobber.below();
        return isWater(level, below) ? below : null;
    }

    private static boolean isWaterOrIce(BlockState state) {
        return isWater(state) || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.FROSTED_ICE);
    }

    private static boolean isWater(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && isWater(level.getBlockState(pos));
    }

    private static boolean isWater(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER)
                || (state.hasProperty(BlockStateProperties.WATERLOGGED)
                        && state.getValue(BlockStateProperties.WATERLOGGED));
    }

    private static int indexOfFish(ObjectArrayList<ItemStack> loot) {
        for (int i = 0; i < loot.size(); i++) {
            if (isFish(loot.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isFish(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON)
                || stack.is(Items.TROPICAL_FISH) || stack.is(Items.PUFFERFISH);
    }

    private static IModLootInfoProvider.Table table(String name, Entry[] entries) {
        return new IModLootInfoProvider.Table(name, Arrays.stream(entries)
                .map(e -> new IModLootInfoProvider.Entry(e.item().get().asItem(), e.weight())).toList(),
                List.of(1.0F), Mode.REPLACE_FISH, 0, 1, Map.of());
    }

    @FunctionalInterface
    public interface LoadedChunks {
        @Nullable BlockGetter get(int x, int z);
    }

    /** 延迟获取物品，避免注册完成前读取实例。 */
    private record Entry(Supplier<? extends ItemLike> item, int weight) {
    }
}
