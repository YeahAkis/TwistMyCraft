package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "cobweb_trap", name = "Cobweb Trap", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class CobwebTrapChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        BlockPos base = player.getBlockPos();

        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 2; y++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos target = base.add(x, y, z);
                    if (x == 0 && z == 0 && y == 0) {
                        continue;
                    }
                    if (x == 0 && z == 0 && y == 1) {
                        continue;
                    }

                    BlockState current = world.getBlockState(target);
                    if (!current.getMaterial().isReplaceable() && !current.isAir()) {
                        continue;
                    }

                    world.setBlockState(target, Blocks.COBWEB.getDefaultState());
                }
            }
        }

        BlockPos feet = base;
        BlockPos body = base.up();
        if (world.getBlockState(feet).getMaterial().isReplaceable() || world.getBlockState(feet).isAir()) {
            world.setBlockState(feet, Blocks.COBWEB.getDefaultState());
        }
        if (world.getBlockState(body).getMaterial().isReplaceable() || world.getBlockState(body).isAir()) {
            world.setBlockState(body, Blocks.COBWEB.getDefaultState());
        }
    }
}
