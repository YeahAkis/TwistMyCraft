package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeServerContext;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;

@ChallengeDefinition(id = "lightning_storm", name = "Lightning Storm", mode = ChallengeMode.SERVER, timing = ChallengeTiming.TIMED, durationSeconds = 30)
public class LightningStormChallenge extends Challenge {
    @Override
    public void onServerStart(ChallengeServerContext context, ChallengeInstance instance) {
        instance.putData("tick_delay", 0);
    }

    @Override
    public void onServerTick(ChallengeServerContext context, ChallengeInstance instance) {
        Integer tickDelay = instance.getData("tick_delay", Integer.class);
        int nextDelay = tickDelay == null ? 0 : tickDelay;
        if (nextDelay > 0) {
            instance.putData("tick_delay", nextDelay - 1);
            return;
        }

        for (ServerPlayerEntity player : context.getPlayers()) {
            spawn(player);
        }

        instance.putData("tick_delay", 39);
    }

    private void spawn(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        int offsetX = player.getRandom().nextInt(13) - 6;
        int offsetZ = player.getRandom().nextInt(13) - 6;
        BlockPos strikePos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, player.getBlockPos().add(offsetX, 0, offsetZ));

        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
        if (lightning == null) {
            return;
        }

        lightning.updatePosition(strikePos.getX() + 0.5, strikePos.getY(), strikePos.getZ() + 0.5);
        world.spawnEntity(lightning);
    }
}
