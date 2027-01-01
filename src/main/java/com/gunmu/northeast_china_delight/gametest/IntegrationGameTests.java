package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.villager.SideDishMerchantTrades;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.nio.file.Files;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class IntegrationGameTests {
    private IntegrationGameTests() {
    }

    @GameTest(template = "empty")
    public static void kubePluginResources(GameTestHelper helper) throws IOException {
        var file = ModList.get().getModFileById(NortheastChinaDelight.MODID).getFile();
        String plugin = NortheastChinaDelight.class.getPackageName() + ".integration.kubejs.NortheastKubeJSPlugin";
        for (String path : new String[]{"kubejs.plugins.txt", "META-INF/kubejs.plugins.txt"}) {
            helper.assertTrue(Files.readString(file.findResource(path)).strip().equals(plugin), "Bad " + path);
        }
        // Do not resolve the optional KubeJS superclass on a Forge-only server.
        helper.assertTrue(Files.isRegularFile(file.findResource(plugin.replace('.', '/') + ".class")),
                "Missing plugin");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void merchantTradeLevels(GameTestHelper helper) {
        var trades = SideDishMerchantTrades.tradeListingArrays();
        helper.assertTrue(trades.size() == 5, "Missing merchant levels");
        for (int level = 1; level <= 5; level++) {
            var listings = trades.get(level);
            helper.assertTrue(listings.length > 0
                    && SideDishMerchantTrades.offersAt(level) == Math.min(2, listings.length),
                    "Merchant display out of sync at level " + level);
        }
        helper.succeed();
    }
}
