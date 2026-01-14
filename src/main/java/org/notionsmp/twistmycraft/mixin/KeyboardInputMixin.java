package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.input.KeyboardInput;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void invertMovement(boolean slowDown, CallbackInfo ci) {
        if (!ClientChallengeState.invertedKeys) return;

        KeyboardInput self = (KeyboardInput)(Object)this;

        self.movementForward *= -1.0F;
        self.movementSideways *= -1.0F;

        // keep booleans consistent
        boolean f = self.pressingForward;
        self.pressingForward = self.pressingBack;
        self.pressingBack = f;

        boolean l = self.pressingLeft;
        self.pressingLeft = self.pressingRight;
        self.pressingRight = l;
    }
}
