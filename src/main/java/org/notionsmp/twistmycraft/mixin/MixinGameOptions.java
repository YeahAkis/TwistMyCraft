package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.options.GameOptions;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public class MixinGameOptions {
    @Inject(method = "write", at = @At("HEAD"))
    private void beforeWrite(CallbackInfo ci) {
        ClientChallengeState.beforeOptionsWrite((GameOptions) (Object) this);
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void afterWrite(CallbackInfo ci) {
        ClientChallengeState.afterOptionsWrite((GameOptions) (Object) this);
    }
}
