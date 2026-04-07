package org.notionsmp.twistmycraft.stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class YouTubeLiveLookup {
    private YouTubeLiveLookup() {
    }

    public static LiveChatInfo resolveLiveChat(String channelId, String apiKey) throws Exception {
        if (channelId == null || channelId.isBlank()) {
            return null;
        }
        if (apiKey == null || apiKey.isBlank()) {
            return null;
        }

        String encodedChannel = URLEncoder.encode(channelId.trim(), StandardCharsets.UTF_8);
        String encodedKey = URLEncoder.encode(apiKey.trim(), StandardCharsets.UTF_8);

        URL searchUrl = new URL(
                "https://www.googleapis.com/youtube/v3/search?part=id&eventType=live&type=video&maxResults=1&channelId="
                        + encodedChannel + "&key=" + encodedKey
        );

        JsonObject searchRoot = JsonParser.parseReader(new InputStreamReader(searchUrl.openStream())).getAsJsonObject();
        JsonArray searchItems = searchRoot.getAsJsonArray("items");
        if (searchItems == null || searchItems.isEmpty()) {
            return null;
        }

        JsonObject idObj = searchItems.get(0).getAsJsonObject().getAsJsonObject("id");
        if (idObj == null || !idObj.has("videoId")) {
            return null;
        }
        String videoId = idObj.get("videoId").getAsString();
        if (videoId == null || videoId.isBlank()) {
            return null;
        }

        String encodedVideo = URLEncoder.encode(videoId, StandardCharsets.UTF_8);
        URL videoUrl = new URL(
                "https://www.googleapis.com/youtube/v3/videos?part=liveStreamingDetails&id="
                        + encodedVideo + "&key=" + encodedKey
        );

        JsonObject videoRoot = JsonParser.parseReader(new InputStreamReader(videoUrl.openStream())).getAsJsonObject();
        JsonArray videoItems = videoRoot.getAsJsonArray("items");
        if (videoItems == null || videoItems.isEmpty()) {
            return null;
        }
        JsonObject details = videoItems.get(0).getAsJsonObject().getAsJsonObject("liveStreamingDetails");
        if (details == null || !details.has("activeLiveChatId")) {
            return null;
        }
        String liveChatId = details.get("activeLiveChatId").getAsString();
        if (liveChatId == null || liveChatId.isBlank()) {
            return null;
        }
        return new LiveChatInfo(videoId, liveChatId);
    }

    public record LiveChatInfo(String videoId, String liveChatId) {
    }
}

