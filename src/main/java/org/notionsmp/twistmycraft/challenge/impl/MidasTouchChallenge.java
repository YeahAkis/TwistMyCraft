package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.MidasTouchManager;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "midas_touch", name = "Midas Touch", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class MidasTouchChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        MidasTouchManager.applyMidasTouch(player);
    }
}
