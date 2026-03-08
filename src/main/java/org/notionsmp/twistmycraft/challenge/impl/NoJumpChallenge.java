package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;

@ChallengeDefinition(id = "no_jump", name = "No Jumping", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class NoJumpChallenge extends Challenge {
    @Override
    public boolean preventJump() {
        return true;
    }

    @Override
    public boolean lockControls() {
        return true;
    }
}
