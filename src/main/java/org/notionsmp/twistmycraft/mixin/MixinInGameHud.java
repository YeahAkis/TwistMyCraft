package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ViewportMask;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.notionsmp.twistmycraft.client.ClientChatState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class MixinInGameHud {
    private static final Identifier TWITCH_ICON = Identifier.of("twistmycraft", "textures/hud/twitch.png");
    private static final Identifier YOUTUBE_ICON = Identifier.of("twistmycraft", "textures/hud/youtube.png");

    @Inject(method = "render", at = @At("TAIL"))
    private void render(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int width = mc.getWindow().getScaledWidth();
        int height = mc.getWindow().getScaledHeight();
        float tickDelta = tickCounter.getTickProgress(false);
        int hudTop = 0;

        if (ClientChallengeState.hasIntervalBar()) {
            int progress = ClientChallengeState.getIntervalTicks() - ClientChallengeState.getIntervalRemainingTicks();
            int filled = ClientChallengeState.getIntervalTicks() <= 0
                    ? 0
                    : (int) ((float) progress / (float) ClientChallengeState.getIntervalTicks() * width);
            context.fill(0, 0, width, 4, 0x33000000);
            context.fill(0, 0, filled, 4, 0xFF7B2FFF);
            hudTop = 8;
        }

        int challengeY = hudTop + 8;
        for (ClientChallengeState.DisplayEntry entry : ClientChallengeState.getDisplayEntries()) {
            int textX = 8;
            int textY = challengeY;
            int barWidth = Math.min(220, Math.max(140, width / 4));
            var lines = mc.textRenderer.wrapLines(Text.literal(entry.name()), barWidth);
            int textHeight = Math.max(10, lines.size() * 10);
            int barY = textY + textHeight + 2;
            int filled = entry.totalTicks() <= 0 ? 0 : (int) ((float) entry.remainingTicks() / (float) entry.totalTicks() * barWidth);
            context.fill(textX - 4, textY - 4, textX + barWidth + 4, barY + 6, 0x66000000);
            for (int i = 0; i < lines.size(); i++) {
                context.drawTextWithShadow(mc.textRenderer, lines.get(i), textX, textY + (i * 10), 0xFFFFFFFF);
            }
            context.fill(textX, barY, textX + barWidth, barY + 2, 0x33FFFFFF);
            context.fill(textX, barY, textX + filled, barY + 2, 0xFFFFFFFF);
            challengeY = barY + 10;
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

            var lines = mc.textRenderer.wrapLines(Text.literal(cm.message()), messageWidth);

            String separator = ": ";
            int sepWidth = mc.textRenderer.getWidth(separator);
            int nameWidth = mc.textRenderer.getWidth(cm.name());
            int prefixWidth = sepWidth + nameWidth;
            Identifier icon = iconFor(cm.sourceKey());
            int iconRenderSize = 10;
            int iconTextureSize = 16;
            int iconGap = 3;
            if (icon != null) {
                prefixWidth += iconRenderSize + iconGap;
            }
            if (cm.isMod()) {
                prefixWidth += mc.textRenderer.getWidth("[M] ");
            }

            int totalHeight = lines.size() * 10;
            context.fill(anchorX - prefixWidth - 2, y - 3, width, y + totalHeight + 1, backgroundColor);

            int textWhite = (textA << 24) | 0x00FFFFFF;
            int nameColor = (textA << 24) | (cm.color() & 0x00FFFFFF);
            int modColor = (textA << 24) | 0x0000FF00;

            for (int i = 0; i < lines.size(); i++) {
                if (i == 0) {
                    int currentLeftX = anchorX - sepWidth - nameWidth;
                    context.drawTextWithShadow(mc.textRenderer, separator, anchorX - sepWidth, y, textWhite);
                    context.drawTextWithShadow(mc.textRenderer, cm.name(), currentLeftX, y, nameColor);

                    if (cm.isMod()) {
                        int modWidth = mc.textRenderer.getWidth("[M] ");
                        currentLeftX -= modWidth;
                        context.drawTextWithShadow(mc.textRenderer, "[M] ", currentLeftX, y, modColor);
                    }

                    if (icon != null) {
                        currentLeftX -= iconRenderSize + iconGap;
                        int lineHeight = 10;
                        int iconY = y + (lineHeight - iconRenderSize) / 2 - 1;
                        context.drawTexture(RenderPipelines.GUI_TEXTURED, icon, currentLeftX, iconY, 0.0f, 0.0f, iconRenderSize, iconRenderSize, iconTextureSize, iconTextureSize, iconTextureSize, iconTextureSize);
                    }
                }

                context.drawTextWithShadow(mc.textRenderer, lines.get(i), anchorX, y, textWhite);
                y += 10;
            }

            y += 4;
        }

        ViewportMask mask = ClientChallengeState.getViewportMask(width, height, tickDelta);
        if (mask != null) {
            int left = Math.max(0, mask.x());
            int top = Math.max(0, mask.y());
            int right = Math.min(width, mask.x() + mask.width());
            int bottom = Math.min(height, mask.y() + mask.height());
            context.fill(0, 0, width, top, 0xFF000000);
            context.fill(0, bottom, width, height, 0xFF000000);
            context.fill(0, top, left, bottom, 0xFF000000);
            context.fill(right, top, width, bottom, 0xFF000000);
        }
    }

    private static Identifier iconFor(String sourceKey) {
        if (sourceKey == null) {
            return null;
        }
        if (sourceKey.startsWith("ttv-")) {
            return TWITCH_ICON;
        }
        if (sourceKey.startsWith("yt-")) {
            return YOUTUBE_ICON;
        }
        return null;
    }
}
