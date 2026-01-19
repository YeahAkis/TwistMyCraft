package org.notionsmp.twistmycraft.mixin.accessor;

import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(net.minecraft.client.render.GameRenderer.class)
public interface GameRendererAccessor {
    @Accessor("SHADERS_LOCATIONS")
    static Identifier[] getShadersLocations() {
        throw new AssertionError();
    }
}