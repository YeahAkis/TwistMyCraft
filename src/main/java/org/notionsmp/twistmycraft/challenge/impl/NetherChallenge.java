package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.NetherWorldManager;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "nether", name = "Here, have some Nether", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class NetherChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        NetherWorldManager.apply(player);
    }
}
