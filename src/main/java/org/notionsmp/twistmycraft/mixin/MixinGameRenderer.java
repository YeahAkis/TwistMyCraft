package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {
    @Shadow
    @Final
    private MinecraftClient client;

    @ModifyArgs(
            method = "renderWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"
            )
    )
    private void applyWorldTransforms(Args args) {
        if (!ClientChallengeState.stretched() && !ClientChallengeState.offCenter()) {
            return;
        }

        Matrix4f positionMatrix = args.get(4);
        Matrix4f transformed = new Matrix4f(positionMatrix);
        if (ClientChallengeState.stretched()) {
            transformed.scale(2.0f, 1.0f, 1.0f);
        }
        if (ClientChallengeState.offCenter()) {
            transformed.translate(-1.0f, 0.0f, 0.0f);
        }
        args.set(4, transformed);
    }

    @Inject(method = "togglePostProcessorEnabled", at = @At("HEAD"), cancellable = true)
    private void disableF4(CallbackInfo ci) {
        if (ClientChallengeState.hasShaderChallenge()) {
            ci.cancel();
        }
    }
}
