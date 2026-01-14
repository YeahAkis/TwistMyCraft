package org.notionsmp.twistmycraft.mixin.invoker;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Sprite.class)
public interface SpriteInvoker {
    @Invoker("<init>")
    static Sprite invokeInit(
            SpriteAtlasTexture spriteAtlasTexture,
            Sprite.Info info,
            int maxLevel,
            int atlasWidth,
            int atlasHeight,
            int x,
            int y,
            NativeImage nativeImage
    ) {
        throw new AssertionError();
    }
}