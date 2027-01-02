package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.VatBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.gunmu.northeast_china_delight.integration.create.ModFanProcessingTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@PrefixGameTestTemplate(false)
public final class CreateDryingGameTests {
    private CreateDryingGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = NortheastChinaDelight.MODID)
    public static void armPointsUseRegisteredTypesAndSimulateVatInsert(GameTestHelper helper) {
        var level = helper.getLevel();
        var relative = new BlockPos(1, 1, 1);
        var pos = helper.absolutePos(relative);
        helper.setBlock(relative, ModBlocks.VAT.get());
        var registry = CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE;
        var vatType = registry.get(DdIds.of(NortheastChinaDelight.MODID, "vat"));
        var potType = registry.get(DdIds.of(NortheastChinaDelight.MODID, "big_pot"));
        var point = ArmInteractionPoint.create(level, pos, level.getBlockState(pos));
        helper.assertTrue(vatType != null && point != null && point.getType() == vatType,
                "动力臂应选中已注册的大缸交互点");
        var vat = (VatBlockEntity) level.getBlockEntity(pos);
        var cabbage = new ItemStack(ModItems.NAPA_CABBAGE.get());
        helper.assertTrue(point.insert(cabbage.copy(), true).isEmpty() && vat.getDisplayItem(0).isEmpty(),
                "模拟投料不应改变缸内物品");
        helper.assertTrue(point.insert(cabbage.copy(), false).isEmpty()
                && ItemStack.matches(vat.getDisplayItem(0), cabbage),
                "动力臂应通过物品能力投入一棵白菜");
        var stove = ModBlocks.BIG_STOVE.get().defaultBlockState();
        helper.assertTrue(potType != null && !potType.canCreatePoint(level, pos, stove)
                        && ArmInteractionPointType.getPrimaryType(level, pos,
                        stove.setValue(BigStoveBlock.POT, BigStoveBlock.Pot.POT)) == potType,
                "只有放上铁锅的大灶才能选中大锅交互点");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = NortheastChinaDelight.MODID)
    public static void armRoutesAllPotCornersAndGrill(GameTestHelper helper) {
        var level = helper.getLevel();
        var root = helper.absolutePos(new BlockPos(1, 1, 1));
        var stove = ModBlocks.BIG_STOVE.get();
        var state = stove.defaultBlockState().setValue(BigStoveBlock.POT, BigStoveBlock.Pot.POT);
        level.setBlockAndUpdate(root, state);
        stove.setPlacedBy(level, root, state, null, ItemStack.EMPTY);
        var pot = (BigPotBlockEntity) level.getBlockEntity(root);
        var inputs = new net.minecraft.world.item.Item[]{Items.CARROT, Items.POTATO, Items.BEETROOT, Items.APPLE};
        int slot = 0;
        for (var part : BigStoveBlock.Part.values()) {
            var cell = root.offset(part.getOffset(state.getValue(BigStoveBlock.FACING)));
            var arm = ArmInteractionPoint.create(level, cell, level.getBlockState(cell));
            var stack = new ItemStack(inputs[slot]);
            helper.assertTrue(arm != null && arm.insert(stack.copy(), true).isEmpty()
                    && pot.getDisplayItem(slot).isEmpty()
                    && arm.insert(stack, false).isEmpty()
                    && pot.getDisplayItem(slot).is(inputs[slot]), "Arm failed " + part);
            slot++;
        }

        level.setBlockAndUpdate(root, ModBlocks.GRILL_STOVE.get().defaultBlockState());
        var grill = (GrillStoveBlockEntity) level.getBlockEntity(root);
        var arm = ArmInteractionPoint.create(level, root, level.getBlockState(root));
        helper.assertTrue(grill.placeClamp(0), "Clamp placement failed");
        var pork = new ItemStack(Items.PORKCHOP);
        helper.assertTrue(arm != null && arm.insert(pork.copy(), true).isEmpty() && grill.getDisplayItem(0).isEmpty()
                && arm.insert(pork, false).isEmpty() && grill.getDisplayItem(0).is(Items.PORKCHOP), "Grill input");
        helper.assertTrue(arm.extract(0, 1, false).isEmpty(), "Arm extracted raw input");
        for (int tick = 0; tick < 350; tick++) {
            grill.tick();
        }
        helper.assertTrue(grill.isWaitingFlip(0) && grill.flipAll(), "Expected grill flip");
        for (int tick = 0; tick < 350; tick++) {
            grill.tick();
        }
        helper.assertTrue(arm.extract(0, 1, true).is(Items.COOKED_PORKCHOP) && grill.isFinished(0)
                && arm.extract(0, 1, false).is(Items.COOKED_PORKCHOP) && !grill.isFinished(0)
                && grill.getSlotRole(0) == com.gunmu.northeast_china_delight.common.blockentity.GrillSlot.SlotRole.CLAMP_PRIMARY,
                "Grill output should leave clamp");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = NortheastChinaDelight.MODID)
    public static void dryingFanProcessesEntityStackAndReturnsBowls(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        ItemEntity entity = new ItemEntity(helper.getLevel(), pos.getX() + 0.5, pos.getY() + 0.5,
                pos.getZ() + 0.5, new ItemStack(ModItems.SOY_MILK.get(), 8));
        helper.getLevel().addFreshEntity(entity);
        CompoundTag processing = new CompoundTag();
        processing.putString("Type", "northeast_china_delight:drying");
        processing.putInt("Time", 1);
        CompoundTag createData = new CompoundTag();
        createData.put("Processing", processing);
        entity.getPersistentData().put("CreateData", createData);
        helper.assertTrue(FanProcessing.applyProcessing(entity, ModFanProcessingTypes.DRYING.get()),
                "Create 应通过真实风干处理入口完成加工");
        List<ItemEntity> bowls = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(pos).inflate(1), dropped -> dropped.getItem().is(Items.BOWL));
        helper.assertTrue(entity.getItem().is(ModItems.DRIED_TOFU.get()) && entity.getItem().getCount() == 16
                && bowls.stream().mapToInt(dropped -> dropped.getItem().getCount()).sum() == 8,
                "八份豆浆应产出十六份干豆腐及八个碗，不能丢失堆叠数量或抛出不可变列表异常");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = NortheastChinaDelight.MODID)
    public static void dryingDoesNotReplaceOtherFanProcessingTypes(GameTestHelper helper) {
        BlockPos fanPos = new BlockPos(1, 2, 1);
        BlockPos front = fanPos.east();
        helper.setBlock(fanPos, AllBlocks.ENCASED_FAN.getDefaultState()
                .setValue(EncasedFanBlock.FACING, Direction.EAST));
        helper.setBlock(front, Blocks.AIR);
        FanProcessingType drying = ModFanProcessingTypes.DRYING.get();
        helper.assertTrue(!drying.isValidAt(helper.getLevel(), helper.absolutePos(front)),
                "未运转的鼓风机正前方不应覆盖其他气流的风干判定");
        if (helper.getLevel().getBlockEntity(helper.absolutePos(fanPos)) instanceof EncasedFanBlockEntity fan) {
            fan.setSpeed(64.0F);
        }
        helper.assertTrue(drying.isValidAt(helper.getLevel(), helper.absolutePos(front))
                && !drying.isValidAt(helper.getLevel(), helper.absolutePos(front.east())),
                "裸风处理只能从运转中的鼓风机正前方的空气格开始");
        helper.setBlock(front, Blocks.IRON_BARS);
        helper.assertTrue(FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(front)) == drying,
                "Create 允许通风的铁栏杆应能透过裸风");
        helper.setBlock(front.east(), Blocks.WATER);
        helper.assertTrue(FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(front.east()))
                == FanProcessingType.parse("create:splashing"), "风道第二格的水仍应改为喷溅");
        helper.setBlock(front.east(), Blocks.AIR);
        helper.setBlock(front, Blocks.STONE);
        helper.assertTrue(!drying.isValidAt(helper.getLevel(), helper.absolutePos(front)),
                "实心方块应阻断裸风");
        helper.setBlock(front, Blocks.CAMPFIRE);
        helper.assertTrue(FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(front))
                == FanProcessingType.parse("create:smoking"), "营火应优先触发烟熏");
        helper.setBlock(front, Blocks.WATER);
        helper.assertTrue(FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(front))
                == FanProcessingType.parse("create:splashing"), "水催化的喷溅配方不能被风干顶掉");
        helper.setBlock(front, Blocks.LAVA);
        helper.assertTrue(FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(front))
                == FanProcessingType.parse("create:blasting"), "熔岩催化的鼓风配方不能被风干顶掉");
        helper.succeed();
    }
}
