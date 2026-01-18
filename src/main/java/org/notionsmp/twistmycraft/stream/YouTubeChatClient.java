package org.notionsmp.twistmycraft.stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;

import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

public class YouTubeChatClient extends ChatCommandHandler {
    private final String videoId;
    private final String apiKey;
    private String liveChatId;
    private final Set<String> seen = new HashSet<>();

    public YouTubeChatClient(String videoId, MinecraftServer server, String apiKey) {
        super(server);
        this.videoId = videoId;
        this.apiKey = apiKey;
    }

    public void run() {
        try {
            resolveLiveChatId();
            while (true) {
                poll();
                Thread.sleep(3000);
            }
        } catch (Exception ignored) {}
    }

    private void resolveLiveChatId() throws Exception {
        URL url = new URL(
                "https://www.googleapis.com/youtube/v3/videos?part=liveStreamingDetails&id="
                        + videoId + "&key=" + apiKey
        );

        JsonObject root = new JsonParser()
                .parse(new InputStreamReader(url.openStream()))
                .getAsJsonObject();

        liveChatId = root.getAsJsonArray("items")
                .get(0).getAsJsonObject()
                .getAsJsonObject("liveStreamingDetails")
                .get("activeLiveChatId").getAsString();
    }

    private void poll() throws Exception {
        URL url = new URL(
                "https://www.googleapis.com/youtube/v3/liveChat/messages?liveChatId="
                        + liveChatId + "&part=snippet&key=" + apiKey
        );

        JsonObject root = new JsonParser()
                .parse(new InputStreamReader(url.openStream()))
                .getAsJsonObject();

        JsonArray items = root.getAsJsonArray("items");

        for (int i = 0; i < items.size(); i++) {
            JsonObject obj = items.get(i).getAsJsonObject();
            String id = obj.get("id").getAsString();
            if (!seen.add(id)) continue;

            String msg = obj.getAsJsonObject("snippet")
                    .get("displayMessage")
                    .getAsString();

            handleMessage(msg);
        }
    }
}
