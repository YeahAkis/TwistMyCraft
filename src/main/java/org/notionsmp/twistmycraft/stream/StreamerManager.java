package org.notionsmp.twistmycraft.stream;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.notionsmp.twistmycraft.config.StreamerClientConfig;
import org.notionsmp.twistmycraft.config.StreamerServerConfig;
import org.notionsmp.twistmycraft.util.StoppableThread;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class StreamerManager {
    private static final Object LOCK = new Object();
    private static final Map<String, StoppableThread> RUNNING = new HashMap<>();

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(StreamerManager::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> stopAll());
    }

    private static void onServerStarted(MinecraftServer server) {
        reload(server);
    }

    public static void reload(MinecraftServer server) {
        if (server == null) {
            return;
        }

        Set<String> desired = new HashSet<>();
        if (server.isDedicated()) {
            StreamerServerConfig cfg = StreamerServerConfig.load();
            if (!cfg.enableStreamerMode) {
                stopAll();
                return;
            }
            for (String key : cfg.commandSources) {
                desired.add(StreamSourceKey.normalizeKey(key));
            }
            apply(server, desired, cfg.youtubeApiKey);
        } else {
            StreamerClientConfig cfg = StreamerClientConfig.load();
            for (StreamerClientConfig.Source source : cfg.sources) {
                if (source == null || !source.allowCommands) {
                    continue;
                }
                String id = source.id == null ? "" : source.id.trim();
                if (id.isBlank()) {
                    continue;
                }
                String key = source.platform == StreamerClientConfig.Platform.TWITCH
                        ? StreamSourceKey.twitchKey(id)
                        : StreamSourceKey.youtubeKey(id);
                desired.add(StreamSourceKey.normalizeKey(key));
            }
            apply(server, desired, cfg.youtubeApiKey);
        }
    }

    private static void apply(MinecraftServer server, Set<String> desired, String youtubeApiKey) {
        synchronized (LOCK) {
            RUNNING.entrySet().removeIf(e -> {
                if (desired.contains(e.getKey())) {
                    return false;
                }
                e.getValue().shutdown();
                return true;
            });

            for (String key : desired) {
                if (RUNNING.containsKey(key)) {
                    continue;
                }
                StoppableThread client;
                if (StreamSourceKey.isTwitch(key)) {
                    client = new TwitchChatClient(StreamSourceKey.idPart(key), server);
                } else if (StreamSourceKey.isYouTube(key)) {
                    client = new YouTubeChatClient(StreamSourceKey.idPart(key), server, youtubeApiKey);
                } else {
                    continue;
                }
                RUNNING.put(key, client);
                client.start();
            }
        }
    }

    private static void stopAll() {
        synchronized (LOCK) {
            for (StoppableThread t : RUNNING.values()) {
                t.shutdown();
            }
            RUNNING.clear();
        }
    }
}
