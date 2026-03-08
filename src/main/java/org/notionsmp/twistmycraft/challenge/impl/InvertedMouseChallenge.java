package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.*;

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
