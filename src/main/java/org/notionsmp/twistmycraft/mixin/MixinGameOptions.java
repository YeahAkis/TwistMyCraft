package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.notionsmp.twistmycraft.challenge.ChallengeType;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public class MixinGameOptions {
    @Shadow public KeyBinding keyForward;
    @Shadow public KeyBinding keyBack;
    @Shadow public KeyBinding keyLeft;
    @Shadow public KeyBinding keyRight;
    @Shadow public boolean invertYMouse;

    @Inject(method = "setKeyCode", at = @At("HEAD"), cancellable = true)
    private void preventKeyRebinding(KeyBinding key, InputUtil.Key code, CallbackInfo ci) {
        if (ClientChallengeState.active != null) {
            if (ClientChallengeState.active == ChallengeType.INVERTED_KEYS || ClientChallengeState.active == ChallengeType.MEGA_INVERT) {
                if (key == keyForward || key == keyBack || key == keyLeft || key == keyRight) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "write", at = @At("HEAD"))
    private void restoreBeforeSave(CallbackInfo ci) {
        if (ClientChallengeState.active != null) {
            boolean wasInverted = this.invertYMouse;
            this.invertYMouse = ClientChallengeState.oldInvertMouse;

            if ((ClientChallengeState.active == ChallengeType.INVERTED_KEYS || ClientChallengeState.active == ChallengeType.MEGA_INVERT) && !ClientChallengeState.oldKeybinds.isEmpty()) {
                keyForward.setBoundKey(ClientChallengeState.oldKeybinds.get("key.forward"));
                keyBack.setBoundKey(ClientChallengeState.oldKeybinds.get("key.back"));
                keyLeft.setBoundKey(ClientChallengeState.oldKeybinds.get("key.left"));
                keyRight.setBoundKey(ClientChallengeState.oldKeybinds.get("key.right"));
            }

            this.invertYMouse = wasInverted;
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void reloadAfterLoad(CallbackInfo ci) {
        if (ClientChallengeState.active == ChallengeType.INVERTED_MOUSE || ClientChallengeState.active == ChallengeType.MEGA_INVERT) {
            this.invertYMouse = true;
        }
    }
}