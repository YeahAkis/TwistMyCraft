package org.notionsmp.twistmycraft.mixin;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.notionsmp.twistmycraft.challenge.ServerChallengeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Mixin(LootTable.class)
public class MixinLootTable {
    @Inject(
            method = "generateLoot(Lnet/minecraft/loot/context/LootContext;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void randomize(LootContext context, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!ServerChallengeManager.isChallengeActive("random_drops")) return;

        Random random = context.getRandom();
        int index = random.nextInt(Registry.ITEM.getIds().size());
        Identifier id = Registry.ITEM.getIds().toArray(new Identifier[0])[index];
        Item item = Registry.ITEM.get(id);

        ItemStack stack = new ItemStack(item, 1);
        if (stack.getItem() instanceof EnchantedBookItem) {
            int enchantCount = 1 + random.nextInt(5);
            Identifier[] enchantIds = Registry.ENCHANTMENT.getIds().toArray(new Identifier[0]);
            if (enchantIds.length == 0) {
                cir.setReturnValue(Collections.singletonList(stack));
                return;
            }
            Set<Identifier> used = new HashSet<>();

            int attempts = 0;
            while (used.size() < enchantCount && attempts < enchantCount * 10) {
                Identifier enchantId = enchantIds[random.nextInt(enchantIds.length)];
                attempts++;
                if (!used.add(enchantId)) continue;

                Enchantment enchantment = Registry.ENCHANTMENT.get(enchantId);
                int level = 1 + random.nextInt(20);
                EnchantedBookItem.addEnchantment(stack, new EnchantmentLevelEntry(enchantment, level));
            }
        }
        cir.setReturnValue(Collections.singletonList(stack));
    }
}
