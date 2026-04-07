package org.notionsmp.twistmycraft.client.stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import org.notionsmp.twistmycraft.client.ClientChatState;
import org.notionsmp.twistmycraft.stream.StreamSourceKey;
import org.notionsmp.twistmycraft.stream.YouTubeLiveLookup;
import org.notionsmp.twistmycraft.util.StoppableThread;

import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class ClientYouTubeChatClient extends StoppableThread {
    private final String channelId;
    private final String apiKey;
    private final String sourceKey;
    private final Set<String> seen = new HashSet<>();

    private String liveChatId;

    public ClientYouTubeChatClient(String channelId, String apiKey) {
        super("TwistMyCraft-YouTube-" + channelId);
        this.channelId = channelId == null ? "" : channelId.trim();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.sourceKey = StreamSourceKey.youtubeKey(this.channelId);
    }

    @Override
    public void run() {
        if (channelId.isBlank() || apiKey.isBlank()) {
            return;
        }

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
                    pollOnce();
                    sleepQuiet(3_000L);
                } catch (Exception e) {
                    liveChatId = null;
                    sleepQuiet(10_000L);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void pollOnce() throws Exception {
        String encodedChat = URLEncoder.encode(liveChatId, StandardCharsets.UTF_8);
        String encodedKey = URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        URL url = new URL(
                "https://www.googleapis.com/youtube/v3/liveChat/messages?liveChatId="
                        + encodedChat + "&part=snippet,authorDetails&maxResults=200&key=" + encodedKey
        );

        JsonObject root = JsonParser.parseReader(new InputStreamReader(url.openStream())).getAsJsonObject();
        JsonArray items = root.getAsJsonArray("items");
        if (items == null) {
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            JsonObject obj = items.get(i).getAsJsonObject();
            String id = obj.get("id").getAsString();
            if (!seen.add(id)) {
                continue;
            }

            JsonObject snippet = obj.getAsJsonObject("snippet");
            JsonObject author = obj.getAsJsonObject("authorDetails");

            String msg = snippet.get("displayMessage").getAsString();
            String name = author.get("displayName").getAsString();
            boolean isMod = author.get("isChatModerator").getAsBoolean() || author.get("isChatOwner").getAsBoolean();

            int color = isMod ? 0x5555FF : 0xAAAAAA;
            MinecraftClient.getInstance().execute(() -> ClientChatState.addMessage(sourceKey, name, msg, color, isMod));
        }
    }

    private void sleepQuiet(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}

