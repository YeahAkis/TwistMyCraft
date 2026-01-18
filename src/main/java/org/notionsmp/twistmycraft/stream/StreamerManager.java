package org.notionsmp.twistmycraft.stream;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.notionsmp.twistmycraft.config.StreamerClientConfig;
import org.notionsmp.twistmycraft.config.StreamerServerConfig;

public class StreamerManager {

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(StreamerManager::onServerStarted);
    }

    private static void onServerStarted(MinecraftServer server) {
        StreamerServerConfig serverCfg = StreamerServerConfig.load();
        if (!serverCfg.enableStreamerMode) return;

        StreamerClientConfig clientCfg = StreamerClientConfig.load();
        if (clientCfg.streamId == null || clientCfg.streamId.isEmpty()) return;

        if (clientCfg.platform == StreamerClientConfig.Platform.TWITCH) {
            new TwitchChatClient(clientCfg.streamId, server).start();
        } else {
            new YouTubeChatClient(clientCfg.streamId, server, serverCfg.youtubeApiKey).start();
        }
    }
}
