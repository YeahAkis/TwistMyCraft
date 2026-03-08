package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;

@ChallengeDefinition(id = "inverted_keys", name = "Inverted Controls", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class InvertedKeysChallenge extends Challenge {
    @Override
    public boolean invertMovement() {
        return true;
    }

    @Override
    public boolean lockControls() {
        return true;
    }
}
