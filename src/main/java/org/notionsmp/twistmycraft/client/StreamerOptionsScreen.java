package org.notionsmp.twistmycraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.notionsmp.twistmycraft.client.config.StreamerConfigScreen;

public class StreamerOptionsScreen extends Screen {
    private final Screen parent;

    public StreamerOptionsScreen(Screen parent) {
        super(Text.literal("Streamer Mode"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        MinecraftClient.getInstance().setScreen(new StreamerConfigScreen(parent));
    }
}
