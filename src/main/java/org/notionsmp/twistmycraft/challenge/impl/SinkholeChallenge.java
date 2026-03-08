package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "sinkhole", name = "Sinkhole", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class SinkholeChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        BlockPos center = player.getBlockPos();
        int floorY = 0;
        int cobwebY = floorY + 1;

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                int startY = center.getY();
                for (int y = startY; y >= cobwebY; y--) {
                    BlockPos target = new BlockPos(center.getX() + x, y, center.getZ() + z);
                    world.setBlockState(target, Blocks.AIR.getDefaultState());
                }

                BlockPos cobwebPos = new BlockPos(center.getX() + x, cobwebY, center.getZ() + z);
                world.setBlockState(cobwebPos, Blocks.COBWEB.getDefaultState());
            }
        }
    }
}
