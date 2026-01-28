package org.notionsmp.twistmycraft.challenge;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeArray;
import net.minecraft.world.chunk.WorldChunk;
import org.notionsmp.twistmycraft.mixin.accessor.BiomeArrayAccessor;
import org.notionsmp.twistmycraft.mixin.invoker.WorldInvoker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NetherWorldManager {

    private static final Random RANDOM = new Random();
    private static final int FLAGS = 18;

    public static void apply(ServerPlayerEntity player) {
        World world = player.world;
        BlockPos origin = player.getBlockPos();

        boolean warped = RANDOM.nextBoolean();

        int size = 8;
        int gradient = 4;
        int max = size + gradient;

        List<BlockPos> flora = new ArrayList<>();
        List<BlockPos> water = new ArrayList<>();

        for (int x = -max; x <= max; x++) {
            for (int y = -max; y <= max; y++) {
                for (int z = -max; z <= max; z++) {
                    BlockPos pos = origin.add(x, y, z);
                    int d = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));

                    if (d > max) continue;
                    if (d > size && !RANDOM.nextBoolean()) continue;

                    Block block = world.getBlockState(pos).getBlock();

                    if (block == Blocks.WATER || block == Blocks.SEAGRASS || block == Blocks.KELP) {
                        water.add(pos);
                    } else if (isFlora(block)) {
                        flora.add(pos);
                    } else {
                        transformTerrain(world, pos, warped);
                    }
                }
            }
        }

        for (BlockPos pos : flora) {
            transformFlora(world, pos, warped);
        }

        for (BlockPos pos : water) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), FLAGS);
        }

        for (BlockPos pos : water) {
            world.setBlockState(pos, Blocks.LAVA.getDefaultState(), FLAGS);
        }

        setBiomeCube((ServerWorld) world, player, origin, max,
                warped ? Biomes.WARPED_FOREST : Biomes.CRIMSON_FOREST);
    }

    private static boolean isFlora(Block block) {
        return block == Blocks.GRASS
                || block == Blocks.TALL_GRASS
                || block.isIn(BlockTags.LEAVES)
                || block.isIn(BlockTags.FLOWERS);
    }

    private static void transformTerrain(World world, BlockPos pos, boolean warped) {
        Block block = world.getBlockState(pos).getBlock();

        if (block == Blocks.GRASS_BLOCK) {
            set(world, pos, warped ? Blocks.WARPED_NYLIUM : Blocks.CRIMSON_NYLIUM);
        } else if (block == Blocks.DIRT) {
            set(world, pos, Blocks.NETHERRACK);
        } else if (block == Blocks.STONE || block == Blocks.COBBLESTONE) {
            set(world, pos, Blocks.BLACKSTONE);
        } else if (block == Blocks.SAND || block == Blocks.RED_SAND) {
            set(world, pos, Blocks.SOUL_SAND);
        } else if (block.isIn(BlockTags.LOGS)) {
            set(world, pos, block.getTranslationKey().contains("stripped") ? (warped ? Blocks.STRIPPED_WARPED_STEM : Blocks.STRIPPED_CRIMSON_STEM) : (warped ? Blocks.WARPED_STEM : Blocks.CRIMSON_STEM));
        }
    }

    private static void transformFlora(World world, BlockPos pos, boolean warped) {
        Block block = world.getBlockState(pos).getBlock();

        if (block == Blocks.GRASS) {
            if (warped) {
                int r = RANDOM.nextInt(3);
                set(world, pos, r == 0 ? Blocks.WARPED_ROOTS :
                        r == 1 ? Blocks.WARPED_FUNGUS :
                                Blocks.NETHER_SPROUTS);
            } else {
                set(world, pos, RANDOM.nextBoolean()
                        ? Blocks.CRIMSON_ROOTS
                        : Blocks.CRIMSON_FUNGUS);
            }
        } else if (block == Blocks.TALL_GRASS) {
            if (warped) {
                placeTwistingVines2Tall(world, pos);
            } else {
                set(world, pos, Blocks.CRIMSON_ROOTS);
            }
        } else if (block.isIn(BlockTags.LEAVES)) {
            set(world, pos, warped ? Blocks.WARPED_WART_BLOCK : Blocks.NETHER_WART_BLOCK);
        }
    }

    private static void placeTwistingVines2Tall(World world, BlockPos pos) {
        BlockPos up = pos.up();

        if (!WorldInvoker.callIsValid(up) || !world.getBlockState(up).isAir()) {
            set(world, pos, Blocks.WARPED_ROOTS);
            return;
        }

        world.setBlockState(pos, Blocks.TWISTING_VINES.getDefaultState(), FLAGS);
        world.setBlockState(up, Blocks.TWISTING_VINES_PLANT.getDefaultState(), FLAGS);
    }

    private static void set(World world, BlockPos pos, Block block) {
        world.setBlockState(pos, block.getDefaultState(), FLAGS);
    }

    private static void setBiomeCube(ServerWorld world, ServerPlayerEntity player, BlockPos origin, int radius, Biome biome) {
        int minX = origin.getX() - radius;
        int maxX = origin.getX() + radius;
        int minZ = origin.getZ() - radius;
        int maxZ = origin.getZ() + radius;

        int minCellX = Math.floorDiv(minX, 4);
        int maxCellX = Math.floorDiv(maxX, 4);
        int minCellZ = Math.floorDiv(minZ, 4);
        int maxCellZ = Math.floorDiv(maxZ, 4);

        int minChunkX = Math.floorDiv(minX, 16);
        int maxChunkX = Math.floorDiv(maxX, 16);
        int minChunkZ = Math.floorDiv(minZ, 16);
        int maxChunkZ = Math.floorDiv(maxZ, 16);

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                int blockX = cellX << 2;
                int blockZ = cellZ << 2;

                WorldChunk chunk = world.getChunk(blockX >> 4, blockZ >> 4);
                BiomeArray array = chunk.getBiomeArray();

                int biomeX = cellX & 3;
                int biomeZ = cellZ & 3;

                Biome[] data = ((BiomeArrayAccessor) array).getData();
                for (int biomeY = 0; biomeY < 64; biomeY++) {
                    int index = (biomeY << 4) | (biomeZ << 2) | biomeX;
                    data[index] = biome;
                }

                chunk.setShouldSave(true);
            }
        }

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                WorldChunk chunk = world.getChunk(cx, cz);
                player.networkHandler.sendPacket(new ChunkDataS2CPacket(chunk, 65535, false));
            }
        }
    }
}
