package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;

@ChallengeDefinition(id = "random_drops", name = "Random Drops", mode = ChallengeMode.SERVER, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class RandomDropsChallenge extends Challenge {
}
