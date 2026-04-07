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
import org.notionsmp.twistmycraft.stream.StreamSourceKey;

public class StreamerServerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public boolean enableStreamerMode = false;
    public String youtubeApiKey = "";
    public List<String> commandSources = new ArrayList<>();

    public static StreamerServerConfig load() {
        try {
            File configDir = FabricLoader.getInstance().getConfigDir().toFile();
            File f = new File(configDir, "twistmycraft_server.json");

            if (!f.exists()) {
                StreamerServerConfig defaultConfig = new StreamerServerConfig();
                save(defaultConfig, f);
                return defaultConfig;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
                StreamerServerConfig config = GSON.fromJson(reader, StreamerServerConfig.class);
                if (config == null) {
                    config = new StreamerServerConfig();
                }
                config.normalize();
                return config;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new StreamerServerConfig();
        }
    }

    private static void save(StreamerServerConfig config, File file) {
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
            File f = new File(configDir, "twistmycraft_server.json");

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

    private void normalize() {
        if (youtubeApiKey == null) {
            youtubeApiKey = "";
        }
        if (commandSources == null) {
            commandSources = new ArrayList<>();
        }
        for (int i = 0; i < commandSources.size(); i++) {
            String v = commandSources.get(i);
            if (v == null) {
                continue;
            }
            commandSources.set(i, StreamSourceKey.normalizeKey(v));
        }
        commandSources.removeIf(s -> s == null || s.isBlank());
    }
}
