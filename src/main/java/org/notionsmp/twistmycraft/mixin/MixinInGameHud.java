package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.notionsmp.twistmycraft.client.ClientChatState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class MixinInGameHud {
    @Inject(method = "render", at = @At("TAIL"))
    private void render(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int width = mc.getWindow().getScaledWidth();

        if (ClientChallengeState.barMax > 0) {
            int filled = (int) ((float) ClientChallengeState.barTicks / ClientChallengeState.barMax * width);
            InGameHud.fill(matrices, 0, 0, filled, 4, 0xFF7B2FFF);
            if (ClientChallengeState.active != null) {
                mc.textRenderer.drawWithShadow(matrices, ClientChallengeState.active.getDisplayName(), 4, 6, 0xFFFFFFFF);
            }
        }

        ClientChatState.tickCull();

        int y = mc.getWindow().getScaledHeight() / 4;
        int rightMargin = 5;
        int messageWidth = 120;
        int anchorX = width - rightMargin - messageWidth;

        for (ClientChatState.ChatMessage cm : ClientChatState.messages) {
            float a = ClientChatState.alpha(cm);
            if (a <= 0.001f) continue;

            int textA = (int) (a * 255.0f);
            if (textA < 0) textA = 0;
            if (textA > 255) textA = 255;

            int bgA = (int) (a * 64.0f);
            if (bgA < 0) bgA = 0;
            if (bgA > 255) bgA = 255;

            int backgroundColor = (bgA << 24);

            var lines = mc.textRenderer.wrapLines(new LiteralText(cm.message()), messageWidth);

            String separator = ": ";
            int sepWidth = mc.textRenderer.getWidth(separator);
            int nameWidth = mc.textRenderer.getWidth(cm.name());
            int prefixWidth = sepWidth + nameWidth;
            if (cm.isMod()) {
                prefixWidth += mc.textRenderer.getWidth("[M] ");
            }

            int totalHeight = lines.size() * 10;
            InGameHud.fill(matrices, anchorX - prefixWidth - 2, y - 3, width, y + totalHeight + 1, backgroundColor);

            int textWhite = (textA << 24) | 0x00FFFFFF;
            int nameColor = (textA << 24) | (cm.color() & 0x00FFFFFF);
            int modColor = (textA << 24) | 0x0000FF00;

            for (int i = 0; i < lines.size(); i++) {
                String lineText = lines.get(i).getString();

                if (i == 0) {
                    mc.textRenderer.drawWithShadow(matrices, separator, anchorX - sepWidth, y, textWhite);
                    mc.textRenderer.drawWithShadow(matrices, cm.name(), anchorX - sepWidth - nameWidth, y, nameColor);

                    if (cm.isMod()) {
                        int modWidth = mc.textRenderer.getWidth("[M] ");
                        mc.textRenderer.drawWithShadow(matrices, "[M] ", anchorX - sepWidth - nameWidth - modWidth, y, modColor);
                    }
                }

                mc.textRenderer.drawWithShadow(matrices, lineText, anchorX, y, textWhite);
                y += 10;
            }

            y += 4;
        }
    }
}