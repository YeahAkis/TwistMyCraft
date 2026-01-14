package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class MixinInGameHud {
    @Inject(method = "render", at = @At("TAIL"))
    private void render(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (ClientChallengeState.barMax <= 0) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        int width = mc.getWindow().getScaledWidth();
        int filled = (int)((float)ClientChallengeState.barTicks / ClientChallengeState.barMax * width);

        InGameHud.fill(matrices, 0, 0, filled, 4, 0xFF7B2FFF);

        if (ClientChallengeState.active != null) {
            mc.textRenderer.drawWithShadow(matrices, ClientChallengeState.active.getDisplayName(), 4, 6, 0xFFFFFFFF);
        }
    }
}
