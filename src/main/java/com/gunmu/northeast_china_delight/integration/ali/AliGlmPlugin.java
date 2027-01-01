package com.gunmu.northeast_china_delight.integration.ali;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.loot.IModLootInfoProvider;
import com.gunmu.northeast_china_delight.common.config.NortheastChinaConfig;
import com.gunmu.northeast_china_delight.common.loot.ButcherLootModifier;
import com.gunmu.northeast_china_delight.common.loot.ChestLootConfigModifier;
import com.gunmu.northeast_china_delight.common.loot.FishermanLootModifier;
import com.gunmu.northeast_china_delight.common.loot.NortheastFishingLootModifier;
import com.gunmu.northeast_china_delight.common.loot.PigOffalLootModifier;
import com.gunmu.northeast_china_delight.common.loot.StructureSeedsLootModifier;
import com.gunmu.northeast_china_delight.common.loot.VillageSeedsLootModifier;
import com.gunmu.northeast_china_delight.common.villager.ModVillagerProfessions;
import com.gunmu.northeast_china_delight.common.villager.SideDishMerchantTrades;
import com.yanny.aci.api.NumberExpr;
import com.yanny.ali.api.AliEntrypoint;
import com.yanny.ali.api.IOperation;
import com.yanny.ali.api.IServerRegistry;
import com.yanny.ali.api.IServerUtils;
import com.yanny.ali.api.TradeLevelInfo;
import com.yanny.ali.plugin.glm.GlobalLootModifierUtils;
import com.yanny.ali.plugin.glm.IGlobalLootModifierPlugin;
import com.yanny.ali.plugin.glm.IPageLootModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** ALI 无法从全局战利品修改器推断产物，需显式提供掉落表。 */
@AliEntrypoint
public final class AliGlmPlugin implements IGlobalLootModifierPlugin {
    public AliGlmPlugin() {
    }

    @Override
    public String getModId() {
        return NortheastChinaDelight.MODID;
    }

    @Override
    public void registerGlobalLootModifier(IGlobalLootModifierPlugin.IRegistry registry) {
        registry.registerGlobalLootModifier(PigOffalLootModifier.class, AliGlmPlugin::pigOffal);
        registry.registerGlobalLootModifier(NortheastFishingLootModifier.class, AliGlmPlugin::fishing);
        registry.registerGlobalLootModifier(ButcherLootModifier.class, AliGlmPlugin::chest);
        registry.registerGlobalLootModifier(FishermanLootModifier.class, AliGlmPlugin::chest);
        registry.registerGlobalLootModifier(StructureSeedsLootModifier.class, AliGlmPlugin::chest);
        registry.registerGlobalLootModifier(VillageSeedsLootModifier.class, AliGlmPlugin::chest);
        registry.registerGlobalLootModifier(ChestLootConfigModifier.class, AliGlmPlugin::chestLootConfig);
    }

    /** ALI 无法自动发现动态注册的副食商交易。 */
    @Override
    public void registerServer(IServerRegistry registry) {
        registry.registerTrades(
                ModVillagerProfessions.SIDE_DISH_MERCHANT_ID,
                EntityType.VILLAGER,
                SideDishMerchantTrades::tradeListingArrays,
                level -> new TradeLevelInfo(NumberExpr.constant(SideDishMerchantTrades.offersAt(level))));
    }

    private static Optional<IPageLootModifier> pigOffal(IServerUtils utils, IModLootInfoProvider modifier) {
        return Optional.of(page(utils, modifier, conditions -> {
            List<IOperation> operations = new ArrayList<>();
            if (modifier.tables().isEmpty()) {
                return operations;
            }
            var pool = modifier.tables().get(0);
            if (pool.rolls().isEmpty()) {
                return operations;
            }
            NumberExpr one = AliGlmNodes.count(1, 1);
            float chance = pool.rolls().get(0);
            for (var entry : pool.entries()) {
                operations.add(AliGlmNodes.add(utils, conditions, entry.item(), chance, one));
            }
            pool.whenBurning().forEach((raw, smoked) ->
                    operations.add(AliGlmNodes.replace(utils, conditions, raw, smoked, chance, one)));
            return operations;
        }));
    }

    private static Optional<IPageLootModifier> fishing(IServerUtils utils, IModLootInfoProvider modifier) {
        return Optional.of(page(utils, modifier, conditions ->
                AliGlmNodes.union(utils, conditions, modifier.tables(),
                        AliGlmNodes.count(1, 1))));
    }

    private static Optional<IPageLootModifier> chest(IServerUtils utils, IModLootInfoProvider modifier) {
        return Optional.of(chestPage(utils, modifier, conditions -> {
            List<IOperation> operations = new ArrayList<>();
            for (var table : modifier.tables()) {
                int total = table.total();
                if (total <= 0) {
                    continue;
                }
                for (float chance : table.rolls()) {
                    for (var entry : table.entries()) {
                        operations.add(AliGlmNodes.add(utils, conditions, entry.item(),
                                chance * entry.weight() / total, AliGlmNodes.count(entry.min(), entry.max())));
                    }
                }
            }
            return operations;
        }));
    }

    /** 箱子白名单只过滤已有掉落，禁用项应显示为移除。 */
    private static Optional<IPageLootModifier> chestLootConfig(IServerUtils utils, IModLootInfoProvider modifier) {
        return Optional.of(GlobalLootModifierUtils.getLootModifier(utils,
                modifier, modifier.conditions(), (page, unexplained) -> {
                    if (page.paramSet() != LootContextParamSets.CHEST) {
                        return List.of();
                    }
                    return modifier.chestRemoval()
                            .map(rule -> List.of(AliGlmNodes.remove(rule)))
                            .orElseGet(List::of);
                }));
    }

    private static IPageLootModifier page(IServerUtils utils, IModLootInfoProvider modifier,
            Function<List<LootItemCondition>, List<IOperation>> builder) {
        List<LootItemCondition> conditions = modifier.conditions();

        return GlobalLootModifierUtils.getLootModifier(utils, modifier,
                conditions, (page, unexplained) -> builder.apply(unexplained));
    }

    private static IPageLootModifier chestPage(IServerUtils utils, IModLootInfoProvider modifier,
            Function<List<LootItemCondition>, List<IOperation>> builder) {
        return page(utils, modifier, conditions ->
                NortheastChinaConfig.isChestLootEnabled() ? builder.apply(conditions) : List.of());
    }
}
