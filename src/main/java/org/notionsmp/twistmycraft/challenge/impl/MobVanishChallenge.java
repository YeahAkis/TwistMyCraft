package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeServerContext;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;

import java.util.List;

@ChallengeDefinition(id = "mob_vanish", name = "Now You See Me", mode = ChallengeMode.SERVER, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class MobVanishChallenge extends Challenge {
    @Override
    public void onServerTick(ChallengeServerContext context, ChallengeInstance instance) {
        for (ServerPlayerEntity player : context.getPlayers()) {
            clearMobs(player);
        }
    }

    private void clearMobs(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Box area = player.getBoundingBox().expand(2.5, 2.5, 2.5);
        List<Entity> entities = world.getEntities(player, area, this::shouldVanish);

        for (Entity entity : entities) {
            world.spawnParticles(
                    ParticleTypes.SMOKE,
                    entity.getX(),
                    entity.getBodyY(0.5),
                    entity.getZ(),
                    12,
                    0.25,
                    0.35,
                    0.25,
                    0.01
            );
            entity.remove();
        }
    }

    private boolean shouldVanish(Entity entity) {
        return !(entity instanceof PlayerEntity || entity instanceof EnderDragonEntity);
    }
}
