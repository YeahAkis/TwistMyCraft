package org.notionsmp.twistmycraft.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.notionsmp.twistmycraft.util.ColorUtil;

public class IntroScreen extends Screen {
    private static final int MAX_TICKS = 240;
    private int ticks = 0;

    public IntroScreen() {
        super(Text.literal("Intro"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF000000);

        var matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(this.width / 2f, 20f);
        matrices.scale(4f, 4f);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Twist My Craft"), 0, 0, 0xFFFFD700);
        matrices.popMatrix();

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Made by YeahAkis_"), this.width / 2, 60, 0xFFB3B3B3);

        int flashingLightsColor = ColorUtil.getSineWaveColor(0xFFFF0000, 0xFFFFBB00, 10);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("FLASHING LIGHTS"), this.width / 2, 80, flashingLightsColor);

        int centerY = this.height / 2 - 10;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Every couple of minutes, a random twist occurs."), this.width / 2, centerY - 10, 0xFFFFFFFF);

        matrices.pushMatrix();
        matrices.translate(this.width / 2f, (float) centerY);
        matrices.scale(0.5f, 0.5f);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("(configurable before making the world using gamerules)"), 0, 0, 0xFF888888);
        matrices.popMatrix();

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Each twist changes the game,"), this.width / 2, centerY + 14, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("making it more fun and harder (or easier)."), this.width / 2, centerY + 26, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("No run is the same."), this.width / 2, centerY + 48, 0xFFFFFFFF);

        matrices.pushMatrix();
        matrices.translate(this.width / 2f, (centerY + 58f));
        matrices.scale(0.5f, 0.5f);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("(Unless you get lucky)"), 0, 0, 0xFF888888);
        matrices.popMatrix();

        int animatedColor = ColorUtil.getSineWaveColor(0xFFFFFFFF, 0x00000000, 20);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Press Enter to skip"), this.width / 2, this.height - 40, animatedColor);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void tick() {
        ticks++;
        if (ticks >= MAX_TICKS) {
            this.close();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            this.close();
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
