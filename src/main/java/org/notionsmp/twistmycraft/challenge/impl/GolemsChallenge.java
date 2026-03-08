package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "golems", name = "Here, have some iron", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class GolemsChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        spawnHostileEntities(player, EntityType.IRON_GOLEM, 2);
    }
}
