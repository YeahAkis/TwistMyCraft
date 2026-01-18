package org.notionsmp.twistmycraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class TwistMyCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPackets.init();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ClientChallengeState.resetAll();
        });

        ClientTickEvents.START_CLIENT_TICK.register(ClientChallengeState::tick);
    }
}