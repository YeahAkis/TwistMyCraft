package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.*;

@ChallengeDefinition(id = "oversaturate", name = "My eyes are bleeding", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class OversaturateChallenge extends ShaderChallenge {
    @Override
    protected Identifier getShaderId(ChallengeInstance instance) {
        return new Identifier("twistmycraft", "shaders/post/oversaturate.json");
    }
}
