package org.notionsmp.twistmycraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.notionsmp.twistmycraft.config.StreamerClientConfig;

public class StreamerOptionsScreen extends Screen {
    private final Screen parent;
    private StreamerClientConfig config;
    private TextFieldWidget input;

    public StreamerOptionsScreen(Screen parent) {
        super(Text.literal("Streamer Mode"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        config = StreamerClientConfig.load();

        addDrawableChild(ButtonWidget.builder(Text.literal(config.platform.name()), b -> {
            config.platform = config.platform == StreamerClientConfig.Platform.TWITCH
                    ? StreamerClientConfig.Platform.YOUTUBE
                    : StreamerClientConfig.Platform.TWITCH;
            b.setMessage(Text.literal(config.platform.name()));
            config.save();
        }).dimensions(width / 2 - 100, height / 2 - 40, 200, 20).build());

        input = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2, 200, 20, Text.empty());
        input.setText(config.streamId);
        addSelectableChild(input);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> {
            config.streamId = input.getText();
            config.save();
            MinecraftClient.getInstance().setScreen(parent);
        }).dimensions(width / 2 - 100, height / 2 + 40, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Streamer Mode"), width / 2, height / 2 - 70, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
        input.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return input.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return input.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }
}
