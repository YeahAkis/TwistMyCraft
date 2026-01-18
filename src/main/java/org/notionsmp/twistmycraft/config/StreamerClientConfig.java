package org.notionsmp.twistmycraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class StreamerClientConfig {
    public Platform platform = Platform.TWITCH;
    public String streamId = "";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public enum Platform {
        TWITCH,
        YOUTUBE
    }

    public static StreamerClientConfig load() {
        try {
            File configDir = FabricLoader.getInstance().getConfigDir().toFile();
            File f = new File(configDir, "twistmycraft_client.json");

            if (!f.exists()) {
                // Create default config
                StreamerClientConfig defaultConfig = new StreamerClientConfig();
                save(defaultConfig, f);
                return defaultConfig;
            }

            return GSON.fromJson(new FileReader(f), StreamerClientConfig.class);
        } catch (Exception e) {
            e.printStackTrace(); // Add logging
            return new StreamerClientConfig();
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

            FileWriter w = new FileWriter(f);
            GSON.toJson(this, w);
            w.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void save(StreamerClientConfig config, File file) {
        try {
            File parent = file.getParentFile();
            if (!parent.exists()) {
                parent.mkdirs();
            }

            FileWriter writer = new FileWriter(file);
            GSON.toJson(config, writer);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}