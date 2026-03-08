package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "barter", name = "Let's barter!", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class BarterChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        barter(player, 5);
    }
}
