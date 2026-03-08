package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "chicken_jockey", name = "CHICKEN JOCKEY!", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class ChickenJockeyChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        spawnJockey(player, EntityType.CHICKEN, EntityType.ZOMBIE, 1, true);
    }
}
