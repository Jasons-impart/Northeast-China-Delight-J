package com.gunmu.northeast_china_delight.common.network;

import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoning;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record SyncGrillSeasoningsPacket(List<GrillSeasoning> seasonings) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(seasonings.size());
        for (GrillSeasoning seasoning : seasonings) {
            seasoning.toNetwork(buf);
        }
    }

    public static SyncGrillSeasoningsPacket decode(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        List<GrillSeasoning> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(GrillSeasoning.fromNetwork(buf));
        }
        return new SyncGrillSeasoningsPacket(list);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context ctx = contextSupplier.get();
        ctx.enqueueWork(() -> GrillSeasoningManager.setFromList(seasonings));
        ctx.setPacketHandled(true);
    }
}
