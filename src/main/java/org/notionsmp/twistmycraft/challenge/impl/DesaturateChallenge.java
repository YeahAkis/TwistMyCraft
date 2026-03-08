package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.ShaderChallenge;

@ChallengeDefinition(id = "desaturate", name = "Ewww where's the color", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class DesaturateChallenge extends ShaderChallenge {
    @Override
    protected Identifier getShaderId(ChallengeInstance instance) {
        return new Identifier("twistmycraft", "shaders/post/desaturate.json");
    }
}
