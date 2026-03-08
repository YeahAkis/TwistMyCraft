package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.*;

@ChallengeDefinition(id = "upside_down", name = "Upside Down", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class UpsideDownChallenge extends Challenge {
    @Override
    public void onClientStart(ChallengeClientContext context, ChallengeInstance instance) {
        context.rememberFov();
    }

    @Override
    public Double getFovOverride(double originalFov, ChallengeInstance instance) {
        return -originalFov;
    }

    @Override
    public boolean lockFov() {
        return true;
    }
}
