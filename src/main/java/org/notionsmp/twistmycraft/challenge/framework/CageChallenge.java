package org.notionsmp.twistmycraft.challenge.framework;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public abstract class CageChallenge extends SpawnChallenge {
    private final Block block;
    private final boolean hollow;
    private final int height;

    protected CageChallenge(Block block, boolean hollow, int height) {
        this.block = block;
        this.hollow = hollow;
        this.height = height;
    }

    private static void clearDropPath(ServerWorld world, BlockPos center, int height) {
        int startY = center.getY();
        int endY = center.getY() + height;
        for (int y = startY; y <= endY; y++) {
            world.setBlockState(new BlockPos(center.getX(), y, center.getZ()), Blocks.AIR.getDefaultState());
        }
    }

    @Override
    protected final void spawn(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        BlockPos center = player.getBlockPos();
        BlockPos floor = center.down();
        BlockPos roof = center.up(3);

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                world.setBlockState(floor.add(x, 0, z), Blocks.IRON_BLOCK.getDefaultState());
            }
        }

        for (int y = 0; y <= 2; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && z == 0) {
                        continue;
                    }
                    world.setBlockState(center.add(x, y, z), Blocks.IRON_BARS.getDefaultState());
                }
            }
        }

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (hollow && x == 0 && z == 0) {
                    continue;
                }
                world.setBlockState(roof.add(x, 0, z), Blocks.IRON_BLOCK.getDefaultState());
            }
        }

        clearDropPath(world, center, height);
        world.setBlockState(center.up(height), getBlockState());
    }

    protected BlockState getBlockState() {
        return block.getDefaultState();
    }
}
