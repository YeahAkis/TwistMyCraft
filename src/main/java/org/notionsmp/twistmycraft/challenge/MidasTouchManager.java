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
import java.util.Random;

public class MidasTouchManager {

    private static final Random RANDOM = new Random();
    private static final double chancePercent = 40;
    static List<Block> dontReplace = List.of(Blocks.AIR, Blocks.END_PORTAL_FRAME, Blocks.END_PORTAL, Blocks.NETHER_PORTAL, Blocks.BEDROCK);

    public static void applyMidasTouch(ServerPlayerEntity player) {
        World world = player.world;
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

        Inventory inventory = player.inventory;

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
                case HEAD:
                    return Items.GOLDEN_HELMET;
                case CHEST:
                    return Items.GOLDEN_CHESTPLATE;
                case LEGS:
                    return Items.GOLDEN_LEGGINGS;
                case FEET:
                    return Items.GOLDEN_BOOTS;
            }
        }

        return null;
    }

    private static void convertPlayerArmor(ServerPlayerEntity player) {
        EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        for (EquipmentSlot slot : armorSlots) {
            ItemStack armor = player.getEquippedStack(slot);
            if (!armor.isEmpty() && armor.getItem() instanceof ArmorItem) {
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