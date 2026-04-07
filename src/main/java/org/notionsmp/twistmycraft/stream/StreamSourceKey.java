package org.notionsmp.twistmycraft.stream;

public final class StreamSourceKey {
    private StreamSourceKey() {
    }

    public static String twitchKey(String channel) {
        String id = channel == null ? "" : channel.trim().toLowerCase();
        return "ttv-" + id;
    }

    public static String youtubeKey(String channelId) {
        String id = channelId == null ? "" : channelId.trim();
        return "yt-" + id;
    }

    public static String normalizeKey(String key) {
        if (key == null) {
            return "";
        }
        String trimmed = key.trim();
        if (trimmed.startsWith("ttv-")) {
            return "ttv-" + trimmed.substring(4).trim().toLowerCase();
        }
        if (trimmed.startsWith("yt-")) {
            return "yt-" + trimmed.substring(3).trim();
        }
        return trimmed;
    }

    public static boolean isTwitch(String key) {
        return key != null && key.startsWith("ttv-");
    }

    public static boolean isYouTube(String key) {
        return key != null && key.startsWith("yt-");
    }

    public static String idPart(String key) {
        if (key == null) {
            return "";
        }
        if (isTwitch(key)) {
            return key.substring(4);
        }
        if (isYouTube(key)) {
            return key.substring(3);
        }
        return key;
    }
}

