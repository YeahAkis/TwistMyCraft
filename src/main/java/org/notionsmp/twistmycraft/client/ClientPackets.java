package org.notionsmp.twistmycraft.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.notionsmp.twistmycraft.network.payload.ChallengeSyncPayload;
import org.notionsmp.twistmycraft.network.payload.ChatMessagePayload;

import java.util.ArrayList;
import java.util.List;

public class ClientPackets {
    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(ChallengeSyncPayload.ID, (payload, context) -> {
            List<ClientChallengeState.SyncEntry> entries = new ArrayList<>(payload.entries().size());
            for (ChallengeSyncPayload.Entry entry : payload.entries()) {
                entries.add(new ClientChallengeState.SyncEntry(
                        entry.token(),
                        entry.id(),
                        entry.totalTicks(),
                        entry.remainingTicks()
                ));
            }
            ClientChallengeState.applySync(
                    payload.running(),
                    payload.paused(),
                    payload.intervalTicks(),
                    payload.intervalRemainingTicks(),
                    entries
            );
        });

        ClientPlayNetworking.registerGlobalReceiver(ChatMessagePayload.ID, (payload, context) ->
                ClientChatState.addMessage("", payload.name(), payload.message(), payload.color(), payload.isMod())
        );
    }
}
