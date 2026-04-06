package org.notionsmp.twistmycraft.challenge;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class MidasTouchManager {

    private static final Random RANDOM = new Random();
    private static final double chancePercent = 40;
    static List<Block> dontReplace = List.of(Blocks.AIR, Blocks.END_PORTAL_FRAME, Blocks.END_PORTAL, Blocks.NETHER_PORTAL, Blocks.BEDROCK);

    public static void applyMidasTouch(ServerPlayerEntity player) {
        World world = player.getWorld();
        BlockPos playerPos = player.getBlockPos();

        int size = 5;
        int gradientSize = 2;

        int fullSize = size + gradientSize;

        for (int x = -fullSize; x <= fullSize; x++) {
            for (int y = -fullSize; y <= fullSize; y++) {
                for (int z = -fullSize; z <= fullSize; z++) {
                    BlockPos targetPos = playerPos.add(x, y, z);
                    Block currentBlock = world.getBlockState(targetPos).getBlock();

                    if (currentBlock == Blocks.GOLD_BLOCK || dontReplace.contains(currentBlock)) continue;
                    if (!world.getBlockState(targetPos).isSolidBlock(world, targetPos)) continue;

                    int distance = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));

                    if (distance <= size) {
                        world.setBlockState(targetPos, Blocks.GOLD_BLOCK.getDefaultState());
                    } else if (distance <= size + gradientSize) {
                        if (RANDOM.nextBoolean()) {
                            world.setBlockState(targetPos, Blocks.GOLD_BLOCK.getDefaultState());
                        }
                    }
                }
            }
        }

        Inventory inventory = player.getInventory();

        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isEmpty() && isToolOrArmor(stack)) {
                if (RANDOM.nextFloat() < chancePercent / 100) {
                    Item item = stack.getItem();
                    Item goldenItem = getGoldenEquivalent(item);
                    if (goldenItem != null) {
                        inventory.setStack(slot, new ItemStack(goldenItem, stack.getCount()));
                    }
                }
            }
        }

        convertPlayerArmor(player);
    }

    private static boolean isToolOrArmor(ItemStack stack) {
        Item item = stack.getItem();
        Identifier id = Registries.ITEM.getId(item);
        String path = id == null ? "" : id.getPath();
        return path.endsWith("_pickaxe")
                || path.endsWith("_axe")
                || path.endsWith("_shovel")
                || path.endsWith("_hoe")
                || path.endsWith("_sword")
                || path.endsWith("_helmet")
                || path.endsWith("_chestplate")
                || path.endsWith("_leggings")
                || path.endsWith("_boots");
    }

    private static Item getGoldenEquivalent(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        String path = id == null ? "" : id.getPath();

        if (path.endsWith("_pickaxe")) return Items.GOLDEN_PICKAXE;
        if (path.endsWith("_axe")) return Items.GOLDEN_AXE;
        if (path.endsWith("_shovel")) return Items.GOLDEN_SHOVEL;
        if (path.endsWith("_hoe")) return Items.GOLDEN_HOE;
        if (path.endsWith("_sword")) return Items.GOLDEN_SWORD;

        if (path.endsWith("_helmet")) return Items.GOLDEN_HELMET;
        if (path.endsWith("_chestplate")) return Items.GOLDEN_CHESTPLATE;
        if (path.endsWith("_leggings")) return Items.GOLDEN_LEGGINGS;
        if (path.endsWith("_boots")) return Items.GOLDEN_BOOTS;

        return null;
    }

    private static void convertPlayerArmor(ServerPlayerEntity player) {
        EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        for (EquipmentSlot slot : armorSlots) {
            ItemStack armor = player.getEquippedStack(slot);
            if (!armor.isEmpty() && isToolOrArmor(armor)) {
                if (RANDOM.nextFloat() < chancePercent / 100) {
                    Item goldenItem = getGoldenEquivalent(armor.getItem());
                    if (goldenItem != null) {
                        player.equipStack(slot, new ItemStack(goldenItem, armor.getCount()));
                    }
                }
            }
        }
    }
}
