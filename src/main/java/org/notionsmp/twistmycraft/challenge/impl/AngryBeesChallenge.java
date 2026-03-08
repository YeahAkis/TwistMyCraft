package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "angry_bees", name = "Angry Bees", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class AngryBeesChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        spawnHostileEntities(player, EntityType.BEE, 25);
    }
}
