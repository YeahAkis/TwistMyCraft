package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.notionsmp.twistmycraft.challenge.ChallengeType;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyBinding.class)
public class MixinKeyBinding {
    @Shadow private InputUtil.Key boundKey;

    @Inject(method = "setBoundKey", at = @At("HEAD"), cancellable = true)
    private void preventKeyRebinding(InputUtil.Key boundKey, CallbackInfo ci) {
        if (ClientChallengeState.active != null) {
            KeyBinding self = (KeyBinding)(Object)this;

            if (ClientChallengeState.active == ChallengeType.INVERTED_KEYS || ClientChallengeState.active == ChallengeType.MEGA_INVERT) {
                String translationKey = self.getTranslationKey();
                if (translationKey.equals("key.forward") || translationKey.equals("key.back") ||
                        translationKey.equals("key.left") || translationKey.equals("key.right")) {
                    ci.cancel();
                }
            }
        }
    }
}