package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeClientContext;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;

@ChallengeDefinition(id = "inverted_mouse", name = "Inverted Mouse", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class InvertedMouseChallenge extends Challenge {
    @Override
    public void onClientStart(ChallengeClientContext context, ChallengeInstance instance) {
        context.rememberInvertMouse();
    }

    @Override
    public boolean forceInvertMouse() {
        return true;
    }

    @Override
    public boolean lockMouseOptions() {
        return true;
    }
}
