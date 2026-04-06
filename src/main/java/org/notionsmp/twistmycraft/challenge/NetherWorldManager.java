package org.notionsmp.twistmycraft.challenge;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.ChunkBiomeDataS2CPacket;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.PalettedContainer;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class NetherWorldManager {

    private static final Random RANDOM = new Random();
    private static final int FLAGS = 18;

    public static void apply(ServerPlayerEntity player) {
        ServerWorld world = player.getWorld();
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

                    BlockState state = world.getBlockState(pos);
                    Block block = state.getBlock();

                    if (block == Blocks.WATER || block == Blocks.SEAGRASS || block == Blocks.KELP) {
                        water.add(pos);
                    } else if (isFlora(state)) {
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

        Registry<Biome> biomeRegistry = world.getRegistryManager().getOrThrow(RegistryKeys.BIOME);
        RegistryEntry<Biome> biome = biomeRegistry
                .getEntry((warped ? BiomeKeys.WARPED_FOREST : BiomeKeys.CRIMSON_FOREST).getValue())
                .orElse(null);
        if (biome != null) {
            setBiomeCube(world, player, origin, max, biome);
        }
    }

    private static boolean isFlora(BlockState state) {
        return state.getBlock() == Blocks.SHORT_GRASS
                || state.getBlock() == Blocks.TALL_GRASS
                || state.isIn(BlockTags.LEAVES)
                || state.isIn(BlockTags.FLOWERS);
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
        } else if (world.getBlockState(pos).isIn(BlockTags.LOGS)) {
            set(world, pos, block.getTranslationKey().contains("stripped") ? (warped ? Blocks.STRIPPED_WARPED_STEM : Blocks.STRIPPED_CRIMSON_STEM) : (warped ? Blocks.WARPED_STEM : Blocks.CRIMSON_STEM));
        }
    }

    private static void transformFlora(World world, BlockPos pos, boolean warped) {
        Block block = world.getBlockState(pos).getBlock();

        if (block == Blocks.SHORT_GRASS) {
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
        } else if (world.getBlockState(pos).isIn(BlockTags.LEAVES)) {
            set(world, pos, warped ? Blocks.WARPED_WART_BLOCK : Blocks.NETHER_WART_BLOCK);
        }
    }

    private static void placeTwistingVines2Tall(World world, BlockPos pos) {
        BlockPos up = pos.up();

        if (!World.isValid(up) || !world.getBlockState(up).isAir()) {
            set(world, pos, Blocks.WARPED_ROOTS);
            return;
        }

        world.setBlockState(pos, Blocks.TWISTING_VINES.getDefaultState(), FLAGS);
        world.setBlockState(up, Blocks.TWISTING_VINES_PLANT.getDefaultState(), FLAGS);
    }

    private static void set(World world, BlockPos pos, Block block) {
        world.setBlockState(pos, block.getDefaultState(), FLAGS);
    }

    @SuppressWarnings("unchecked")
    private static void setBiomeCube(ServerWorld world, ServerPlayerEntity player, BlockPos origin, int radius, RegistryEntry<Biome> biome) {
        int minX = origin.getX() - radius;
        int maxX = origin.getX() + radius;
        int minY = origin.getY() - radius;
        int maxY = origin.getY() + radius;
        int minZ = origin.getZ() - radius;
        int maxZ = origin.getZ() + radius;

        int minCellX = Math.floorDiv(minX, 4);
        int maxCellX = Math.floorDiv(maxX, 4);
        int minCellZ = Math.floorDiv(minZ, 4);
        int maxCellZ = Math.floorDiv(maxZ, 4);

        int minSectionIndex = world.getSectionIndex(minY);
        int maxSectionIndex = world.getSectionIndex(maxY);

        Map<Long, WorldChunk> touched = new LinkedHashMap<>();
        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                int chunkX = Math.floorDiv(cellX, 4);
                int chunkZ = Math.floorDiv(cellZ, 4);

                WorldChunk chunk = world.getChunk(chunkX, chunkZ);
                touched.put(chunk.getPos().toLong(), chunk);

                int biomeX = Math.floorMod(cellX, 4);
                int biomeZ = Math.floorMod(cellZ, 4);

                for (int sectionIndex = minSectionIndex; sectionIndex <= maxSectionIndex; sectionIndex++) {
                    ChunkSection section = chunk.getSection(sectionIndex);
                    PalettedContainer<RegistryEntry<Biome>> biomes = (PalettedContainer<RegistryEntry<Biome>>) section.getBiomeContainer();
                    for (int biomeY = 0; biomeY < 4; biomeY++) {
                        biomes.set(biomeX, biomeY, biomeZ, biome);
                    }
                }

                chunk.markNeedsSaving();
            }
        }

        if (!touched.isEmpty()) {
            player.networkHandler.sendPacket(ChunkBiomeDataS2CPacket.create(new ArrayList<>(touched.values())));
        }
    }
}
