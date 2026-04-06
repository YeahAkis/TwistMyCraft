package org.notionsmp.twistmycraft.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import org.notionsmp.twistmycraft.util.ColorUtil;

public class IntroScreen extends Screen {
    private static final int MAX_TICKS = 240;
    private int ticks = 0;

    public IntroScreen() {
        super(new LiteralText("Intro"));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        fill(matrices, 0, 0, this.width, this.height, 0xFF000000);

        matrices.push();
        float titleScale = 4f;
        matrices.translate(this.width / 2f, 20, 0);
        matrices.scale(titleScale, titleScale, 1.0f);
        drawCenteredString(matrices, this.textRenderer, "Twist My Craft", 0, 0, 0xFFFFD700);
        matrices.pop();

        drawCenteredString(matrices, this.textRenderer, "Made by YeahAkis_", this.width / 2, 60, 0xFFB3B3B3);

        int flashingLightsColor = ColorUtil.getSineWaveColor(0xFF0000, 0xFFBB00, 10);
        drawCenteredString(
                matrices,
                this.textRenderer,
                "FLASHING LIGHTS",
                this.width / 2,
                80,
                flashingLightsColor
        );

        int centerY = this.height / 2 - 10;
        drawCenteredString(
                matrices,
                this.textRenderer,
                "Every couple of minutes, a random twist occurs.",
                this.width / 2,
                centerY - 10,
                0xFFFFFFFF
        );


        matrices.push();
        float smallerScale = 0.5f;
        matrices.translate(this.width / 2f, centerY, 0);
        matrices.scale(smallerScale, smallerScale, 1.0f);
        drawCenteredString(
                matrices,
                this.textRenderer,
                "(configurable before making the world using gamerules)",
                0,
                0,
                0xFF888888
        );
        matrices.pop();

        drawCenteredString(
                matrices,
                this.textRenderer,
                "Each twist changes the game,",
                this.width / 2,
                centerY + 14,
                0xFFFFFFFF
        );

        drawCenteredString(
                matrices,
                this.textRenderer,
                "making it more fun and harder (or easier).",
                this.width / 2,
                centerY + 26,
                0xFFFFFFFF
        );

        drawCenteredString(
                matrices,
                this.textRenderer,
                "No run is the same.",
                this.width / 2,
                centerY + 48,
                0xFFFFFFFF
        );

        matrices.push();
        matrices.translate(this.width / 2f, centerY + 58, 0);
        matrices.scale(smallerScale, smallerScale, 1.0f);
        drawCenteredString(
                matrices,
                this.textRenderer,
                "(Unless you get lucky)",
                0,
                0,
                0xFF888888
        );
        matrices.pop();

        int animatedColor = ColorUtil.getSineWaveColor(0xFFFFFF, 0x000000, 20);
        drawCenteredString(
                matrices,
                this.textRenderer,
                "Press Enter to skip",
                this.width / 2,
                this.height - 40,
                animatedColor
        );

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public void tick() {
        ticks++;
        if (ticks >= MAX_TICKS) {
            this.onClose();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            this.onClose();
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
