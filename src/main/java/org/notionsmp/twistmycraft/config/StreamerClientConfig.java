package org.notionsmp.twistmycraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StreamerClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public String youtubeApiKey = "";
    public List<Source> sources = new ArrayList<>();

    public static StreamerClientConfig load() {
        try {
            File configDir = FabricLoader.getInstance().getConfigDir().toFile();
            File f = new File(configDir, "twistmycraft_client.json");

            if (!f.exists()) {
                StreamerClientConfig defaultConfig = new StreamerClientConfig();
                save(defaultConfig, f);
                return defaultConfig;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
                StreamerClientConfig config = GSON.fromJson(reader, StreamerClientConfig.class);
                if (config == null) {
                    config = new StreamerClientConfig();
                }
                config.normalize();
                return config;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new StreamerClientConfig();
        }
    }

    private static void save(StreamerClientConfig config, File file) {
        try {
            File parent = file.getParentFile();
            if (!parent.exists()) {
                parent.mkdirs();
            }

            try (FileWriter writer = new FileWriter(file)) {
                GSON.toJson(config, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try {
            File configDir = FabricLoader.getInstance().getConfigDir().toFile();
            File f = new File(configDir, "twistmycraft_client.json");

            File parent = f.getParentFile();
            if (!parent.exists()) {
                parent.mkdirs();
            }

            normalize();
            try (FileWriter writer = new FileWriter(f)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public enum Platform {
        TWITCH,
        YOUTUBE
    }

    public static final class Source {
        public Platform platform = Platform.TWITCH;
        public String id = "";
        public boolean showChat = true;
        public boolean allowCommands = false;

        public Source() {
        }

        public Source(Platform platform, String id, boolean showChat, boolean allowCommands) {
            this.platform = platform;
            this.id = id;
            this.showChat = showChat;
            this.allowCommands = allowCommands;
        }
    }

    public Source getOrCreate(Platform platform, String id) {
        String normalizedId = normalizeId(platform, id);
        for (Source source : sources) {
            if (source.platform == platform && Objects.equals(normalizeId(platform, source.id), normalizedId)) {
                return source;
            }
        }
        Source created = new Source(platform, normalizedId, true, false);
        sources.add(created);
        return created;
    }

    public boolean shouldShowChat(Platform platform, String id) {
        String normalizedId = normalizeId(platform, id);
        for (Source source : sources) {
            if (source.platform == platform && Objects.equals(normalizeId(platform, source.id), normalizedId)) {
                return source.showChat;
            }
        }
        return false;
    }

    public boolean shouldAllowCommandsInSingleplayer(Platform platform, String id) {
        String normalizedId = normalizeId(platform, id);
        for (Source source : sources) {
            if (source.platform == platform && Objects.equals(normalizeId(platform, source.id), normalizedId)) {
                return source.allowCommands;
            }
        }
        return false;
    }

    private void normalize() {
        if (youtubeApiKey == null) {
            youtubeApiKey = "";
        }
        if (sources == null) {
            sources = new ArrayList<>();
        }
        for (Source source : sources) {
            if (source == null) {
                continue;
            }
            if (source.platform == null) {
                source.platform = Platform.TWITCH;
            }
            if (source.id == null) {
                source.id = "";
            }
            source.id = normalizeId(source.platform, source.id);
        }
        sources.removeIf(s -> s == null || s.id == null || s.id.isBlank());
    }

    private static String normalizeId(Platform platform, String id) {
        if (id == null) {
            return "";
        }
        String trimmed = id.trim();
        if (platform == Platform.TWITCH) {
            return trimmed.toLowerCase();
        }
        return trimmed;
    }
}
