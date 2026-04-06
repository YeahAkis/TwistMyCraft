package org.notionsmp.twistmycraft.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.notionsmp.twistmycraft.challenge.ViewportMask;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {
    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(method = "renderWorld", at = @At("HEAD"))
    private void flip(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci) {
        if (ClientChallengeState.stretched()) {
            matrices.scale(2.0f, 1.0f, 1.0f);
        }
        if (ClientChallengeState.offCenter()) {
            matrices.translate(-1, 0, 0);
        }
    }

    @Inject(
            method = "render(FJZ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gl/ShaderEffect;render(F)V",
                    shift = At.Shift.AFTER
            )
    )
    private void fixMC194675(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
        RenderSystem.enableTexture();
    }

    @Inject(method = "render(FJZ)V", at = @At("TAIL"))
    private void renderViewportMask(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
        int width = this.client.getWindow().getScaledWidth();
        int height = this.client.getWindow().getScaledHeight();
        ViewportMask mask = ClientChallengeState.getViewportMask(width, height, tickDelta);
        if (mask == null) {
            return;
        }

        int left = Math.max(0, mask.x());
        int top = Math.max(0, mask.y());
        int right = Math.min(width, mask.x() + mask.width());
        int bottom = Math.min(height, mask.y() + mask.height());
        MatrixStack matrices = new MatrixStack();
        InGameHud.fill(matrices, 0, 0, width, top, 0xFF000000);
        InGameHud.fill(matrices, 0, bottom, width, height, 0xFF000000);
        InGameHud.fill(matrices, 0, top, left, bottom, 0xFF000000);
        InGameHud.fill(matrices, right, top, width, bottom, 0xFF000000);
    }

    @Inject(method = "toggleShadersEnabled", at = @At("HEAD"), cancellable = true)
    private void disableF4(CallbackInfo ci) {
        if (ClientChallengeState.hasShaderChallenge()) {
            ci.cancel();
        }
    }
}
