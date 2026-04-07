package org.notionsmp.twistmycraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.notionsmp.twistmycraft.challenge.ChallengeRegistry;
import org.notionsmp.twistmycraft.network.ModPackets;

public class TwistMyCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModPackets.init();
        ChallengeRegistry.init();
        ClientPackets.init();
        ClientChatBridge.reloadFromConfig();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ClientChallengeState.resetAll();
            ClientChatBridge.shutdownAll();
        });

        ClientTickEvents.START_CLIENT_TICK.register(ClientChallengeState::tick);
    }
}
