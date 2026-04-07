package org.notionsmp.twistmycraft.stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;

import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class YouTubeChatClient extends ChatCommandHandler {
    private final String channelId;
    private final String apiKey;
    private final Set<String> seen = new HashSet<>();
    private String liveChatId;

    public YouTubeChatClient(String channelId, MinecraftServer server, String apiKey) {
        super(StreamSourceKey.youtubeKey(channelId), server);
        this.channelId = channelId == null ? "" : channelId.trim();
        this.apiKey = apiKey;
    }

    @Override
    public void run() {
        try {
            while (isRunning()) {
                if (liveChatId == null) {
                    YouTubeLiveLookup.LiveChatInfo info = YouTubeLiveLookup.resolveLiveChat(channelId, apiKey);
                    if (info == null) {
                        sleepQuiet(20_000L);
                        continue;
                    }
                    liveChatId = info.liveChatId();
                    seen.clear();
                }

                try {
                    poll();
                    sleepQuiet(3_000L);
                } catch (Exception e) {
                    liveChatId = null;
                    sleepQuiet(10_000L);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void poll() throws Exception {
        String encodedChat = URLEncoder.encode(liveChatId, StandardCharsets.UTF_8);
        String encodedKey = URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        URL url = new URL("https://www.googleapis.com/youtube/v3/liveChat/messages?liveChatId="
                + encodedChat + "&part=snippet,authorDetails&maxResults=200&key=" + encodedKey);

        JsonObject root = JsonParser.parseReader(new InputStreamReader(url.openStream())).getAsJsonObject();

        JsonArray items = root.getAsJsonArray("items");
        if (items == null) {
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            JsonObject obj = items.get(i).getAsJsonObject();
            String id = obj.get("id").getAsString();
            if (!seen.add(id)) continue;

            JsonObject snippet = obj.getAsJsonObject("snippet");

            String msg = snippet.get("displayMessage").getAsString();
            handleMessage(msg);
        }
    }

    private void sleepQuiet(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}
