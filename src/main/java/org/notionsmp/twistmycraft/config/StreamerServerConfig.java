package org.notionsmp.twistmycraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class StreamerServerConfig {
    public boolean enableStreamerMode = false;
    public String youtubeApiKey = "";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static StreamerServerConfig load() {
        try {
            File configDir = FabricLoader.getInstance().getConfigDir().toFile();
            File f = new File(configDir, "twistmycraft_server.json");

            if (!f.exists()) {
                StreamerServerConfig defaultConfig = new StreamerServerConfig();
                save(defaultConfig, f);
                return defaultConfig;
            }

            return GSON.fromJson(new FileReader(f), StreamerServerConfig.class);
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

            FileWriter writer = new FileWriter(file);
            GSON.toJson(config, writer);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}