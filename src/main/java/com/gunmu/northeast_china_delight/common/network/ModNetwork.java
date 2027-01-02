package com.gunmu.northeast_china_delight.common.network;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(NortheastChinaDelight.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private static int nextId = 0;

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(nextId++,
                SyncGrillSeasoningsPacket.class,
                SyncGrillSeasoningsPacket::encode,
                SyncGrillSeasoningsPacket::decode,
                SyncGrillSeasoningsPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void syncGrillSeasonings(@org.jetbrains.annotations.Nullable ServerPlayer player) {
        SyncGrillSeasoningsPacket packet = new SyncGrillSeasoningsPacket(List.copyOf(GrillSeasoningManager.all()));
        if (player != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
        } else {
            CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
        }
    }
}
