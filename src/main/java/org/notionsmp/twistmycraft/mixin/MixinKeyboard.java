package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import org.lwjgl.glfw.GLFW;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class MixinKeyboard {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void handleChallenges(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (window != this.client.getWindow().getHandle()) return;

        if (ClientChallengeState.noJump && this.client.currentScreen == null) {
            KeyBinding jumpKey = this.client.options.keyJump;
            if (jumpKey.matchesKey(key, scancode)) {
                if (action == GLFW.GLFW_PRESS || action == GLFW.GLFW_REPEAT) {
                    if (jumpKey.isPressed()) {
                        jumpKey.setPressed(false);
                    }
                    ci.cancel();
                    return;
                }
            }
        }

        if (ClientChallengeState.disabledKey != -1 && key == ClientChallengeState.disabledKey) {
            if (action == GLFW.GLFW_PRESS || action == GLFW.GLFW_REPEAT) {
                ci.cancel();
            }
        }
    }
}