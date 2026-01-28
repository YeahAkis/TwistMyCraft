package org.notionsmp.twistmycraft.mixin.accessor;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeArray;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BiomeArray.class)
public interface BiomeArrayAccessor {
    @Accessor("data")
    Biome[] getData();
}