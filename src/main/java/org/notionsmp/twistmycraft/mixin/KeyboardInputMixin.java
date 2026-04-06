package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.notionsmp.twistmycraft.mixin.accessor.InputAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void invertMovement(CallbackInfo ci) {
        if (!ClientChallengeState.invertMovement()) return;

        Input input = (Input) (Object) this;
        PlayerInput in = input.playerInput;
        input.playerInput = new PlayerInput(
                in.backward(),
                in.forward(),
                in.right(),
                in.left(),
                in.jump(),
                in.sneak(),
                in.sprint()
        );

        Vec2f movement = ((InputAccessor) input).getMovementVector();
        ((InputAccessor) input).setMovementVector(new Vec2f(-movement.x, -movement.y));
    }
}
