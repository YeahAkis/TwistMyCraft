package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "negative_velocity", name = "Let's go the other way", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class NegativeVelocityChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        player.setVelocity(player.getVelocity().multiply(-1, -0.2, -1));
        player.velocityModified = true;
    }
}
