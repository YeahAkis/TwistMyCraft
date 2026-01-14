package org.notionsmp.twistmycraft.challenge;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class MidasTouchManager {

    static List<Block> dontReplace = List.of(Blocks.AIR, Blocks.END_PORTAL_FRAME, Blocks.END_PORTAL, Blocks.NETHER_PORTAL, Blocks.BEDROCK);

    public static void applyMidasTouch(ServerPlayerEntity player) {
        World world = player.world;
        BlockPos playerPos = player.getBlockPos();

        int size = 5;

        for (int x = -size; x <= size; x++) {
            for (int y = -size; y <= size; y++) {
                for (int z = -size; z <= size; z++) {
                    BlockPos targetPos = playerPos.add(x, y, z);
                    if (world.getBlockState(targetPos).getBlock() != Blocks.GOLD_BLOCK &&
                            !dontReplace.contains(world.getBlockState(targetPos).getBlock())) {
                        world.setBlockState(targetPos, Blocks.GOLD_BLOCK.getDefaultState());
                    }
                }
            }
        }

        Inventory inventory = player.inventory;

        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isEmpty() && isToolOrArmor(stack)) {
                Item item = stack.getItem();
                Item goldenItem = getGoldenEquivalent(item);
                if (goldenItem != null) {
                    inventory.setStack(slot, new ItemStack(goldenItem, stack.getCount()));
                }
            }
        }

        convertPlayerArmor(player);
    }

    private static boolean isToolOrArmor(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof ToolItem || item instanceof ArmorItem || item instanceof SwordItem;
    }

    private static Item getGoldenEquivalent(Item item) {
        if (item instanceof PickaxeItem) return Items.GOLDEN_PICKAXE;
        if (item instanceof AxeItem) return Items.GOLDEN_AXE;
        if (item instanceof ShovelItem) return Items.GOLDEN_SHOVEL;
        if (item instanceof HoeItem) return Items.GOLDEN_HOE;
        if (item instanceof SwordItem) return Items.GOLDEN_SWORD;

        if (item instanceof ArmorItem armorItem) {
            switch (armorItem.getSlotType()) {
                case HEAD: return Items.GOLDEN_HELMET;
                case CHEST: return Items.GOLDEN_CHESTPLATE;
                case LEGS: return Items.GOLDEN_LEGGINGS;
                case FEET: return Items.GOLDEN_BOOTS;
            }
        }

        return null;
    }

    private static void convertPlayerArmor(ServerPlayerEntity player) {
        EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        for (EquipmentSlot slot : armorSlots) {
            ItemStack armor = player.getEquippedStack(slot);
            if (!armor.isEmpty() && armor.getItem() instanceof ArmorItem) {
                Item goldenItem = getGoldenEquivalent(armor.getItem());
                if (goldenItem != null) {
                    player.equipStack(slot, new ItemStack(goldenItem, armor.getCount()));
                }
            }
        }
    }
}