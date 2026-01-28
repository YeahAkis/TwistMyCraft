package org.notionsmp.twistmycraft.mixin.invoker;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(World.class)
public interface WorldInvoker {
    @Invoker("isValid")
    static boolean callIsValid(BlockPos pos) {
        throw new AssertionError();
    }
}
