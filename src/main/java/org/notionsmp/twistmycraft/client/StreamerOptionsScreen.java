package org.notionsmp.twistmycraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringRenderable;
import org.notionsmp.twistmycraft.config.StreamerClientConfig;

public class StreamerOptionsScreen extends Screen {
    private final Screen parent;
    private StreamerClientConfig config;
    private TextFieldWidget input;

    public StreamerOptionsScreen(Screen parent) {
        super(new LiteralText("Streamer Mode"));
        this.parent = parent;
    }

    protected void init() {
        config = StreamerClientConfig.load();

        addButton(new ButtonWidget(width / 2 - 100, height / 2 - 40, 200, 20,
                new LiteralText(config.platform.name()),
                b -> {
                    config.platform = config.platform == StreamerClientConfig.Platform.TWITCH
                            ? StreamerClientConfig.Platform.YOUTUBE
                            : StreamerClientConfig.Platform.TWITCH;
                    b.setMessage(new LiteralText(config.platform.name()));
                    config.save();
                }));

        input = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2, 200, 20, LiteralText.EMPTY);
        input.setText(config.streamId);
        children.add(input);

        addButton(new ButtonWidget(width / 2 - 100, height / 2 + 40, 200, 20,
                new LiteralText("Done"),
                b -> {
                    config.streamId = input.getText();
                    config.save();
                    MinecraftClient.getInstance().openScreen(parent);
                }));
    }

    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, StringRenderable.plain("Streamer Mode"), width / 2, height / 2 - 70, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
        input.render(matrices, mouseX, mouseY, delta);
    }

    public boolean charTyped(char chr, int modifiers) {
        return input.charTyped(chr, modifiers);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return input.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }
}
