package org.notionsmp.twistmycraft.mixin;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootWorldContext;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import org.notionsmp.twistmycraft.challenge.ServerChallengeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Mixin(LootTable.class)
public class MixinLootTable {
    @Inject(
            method = "generateLoot(Lnet/minecraft/loot/context/LootWorldContext;JLjava/util/function/Consumer;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void randomize(LootWorldContext context, long seed, Consumer<ItemStack> lootConsumer, CallbackInfo ci) {
        if (!ServerChallengeManager.isChallengeActive("random_drops")) {
            return;
        }

        Random random = Random.create(seed);
        List<Identifier> ids = new ArrayList<>(Registries.ITEM.getIds());
        Identifier id = ids.get(random.nextInt(ids.size()));
        Item item = Registries.ITEM.get(id);

        ItemStack stack = new ItemStack(item, 1);
        lootConsumer.accept(stack);
        ci.cancel();
    }
}
