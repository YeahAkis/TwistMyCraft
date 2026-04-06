package org.notionsmp.twistmycraft.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.notionsmp.twistmycraft.network.payload.ChallengeSyncPayload;
import org.notionsmp.twistmycraft.network.payload.ChatMessagePayload;

public final class ModPackets {
    private ModPackets() {
    }

    private static boolean initialized;

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        PayloadTypeRegistry.playS2C().register(ChallengeSyncPayload.ID, ChallengeSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ChatMessagePayload.ID, ChatMessagePayload.CODEC);
    }
}
