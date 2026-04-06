package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class MixinClientPlayerEntity {
    @Shadow
    private boolean autoJumpEnabled;

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void disableAutoJumpIfNoJump(CallbackInfo ci) {
        if (ClientChallengeState.preventJump()) {
            this.autoJumpEnabled = false;
        }
    }
}
