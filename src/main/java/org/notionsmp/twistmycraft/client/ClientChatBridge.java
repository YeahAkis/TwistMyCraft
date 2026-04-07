package org.notionsmp.twistmycraft.client;

import org.notionsmp.twistmycraft.client.stream.ClientTwitchChatClient;
import org.notionsmp.twistmycraft.client.stream.ClientYouTubeChatClient;
import org.notionsmp.twistmycraft.config.StreamerClientConfig;
import org.notionsmp.twistmycraft.stream.StreamSourceKey;
import org.notionsmp.twistmycraft.util.StoppableThread;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ClientChatBridge {
    private static final Object LOCK = new Object();
    private static final Map<String, StoppableThread> RUNNING = new HashMap<>();

    private ClientChatBridge() {
    }

    public static void reloadFromConfig() {
        StreamerClientConfig cfg = StreamerClientConfig.load();
        Set<String> desired = new HashSet<>();

        for (StreamerClientConfig.Source source : cfg.sources) {
            if (source == null) {
                continue;
            }
            if (!source.showChat) {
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

        synchronized (LOCK) {
            RUNNING.entrySet().removeIf(e -> {
                if (desired.contains(e.getKey())) {
                    return false;
                }
                e.getValue().shutdown();
                return true;
            });

            for (StreamerClientConfig.Source source : cfg.sources) {
                if (source == null || !source.showChat) {
                    continue;
                }
                String id = source.id == null ? "" : source.id.trim();
                if (id.isBlank()) {
                    continue;
                }
                String key = source.platform == StreamerClientConfig.Platform.TWITCH
                        ? StreamSourceKey.twitchKey(id)
                        : StreamSourceKey.youtubeKey(id);
                key = StreamSourceKey.normalizeKey(key);
                if (RUNNING.containsKey(key)) {
                    continue;
                }

                StoppableThread client = switch (source.platform) {
                    case TWITCH -> new ClientTwitchChatClient(id);
                    case YOUTUBE -> new ClientYouTubeChatClient(id, cfg.youtubeApiKey);
                };
                RUNNING.put(key, client);
                client.start();
            }
        }
    }

    public static void shutdownAll() {
        synchronized (LOCK) {
            for (StoppableThread t : RUNNING.values()) {
                t.shutdown();
            }
            RUNNING.clear();
        }
    }
}
