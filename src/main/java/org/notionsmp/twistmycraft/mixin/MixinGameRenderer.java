package org.notionsmp.twistmycraft.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ChallengeType;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.notionsmp.twistmycraft.mixin.invoker.GameRendererInvoker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "renderWorld", at = @At("HEAD"))
    private void flip(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci) {
        if (ClientChallengeState.invertedWorld) {
            matrices.scale(1, -1, 1);
        }
        if (ClientChallengeState.stretched) {
            matrices.scale(2.0f, 1.0f, 1.0f);
        }
        if (ClientChallengeState.offCenter) {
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

    @Inject(method = "toggleShadersEnabled", at = @At("HEAD"), cancellable = true)
    private void disableF4(CallbackInfo ci) {
        ci.cancel();
    }
}