package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ChallengeClientContext;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.ShaderChallenge;

@ChallengeDefinition(id = "mega_invert", name = "Why don't we invert everything", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class MegaInvertChallenge extends ShaderChallenge {
    @Override
    public void onClientStart(ChallengeClientContext context, ChallengeInstance instance) {
        context.rememberInvertMouse();
    }

    @Override
    public boolean invertMovement() {
        return true;
    }

    @Override
    public boolean lockControls() {
        return true;
    }

    @Override
    public boolean forceInvertMouse() {
        return true;
    }

    @Override
    public boolean lockMouseOptions() {
        return true;
    }

    @Override
    protected Identifier getShaderId(ChallengeInstance instance) {
        return new Identifier("minecraft", "shaders/post/invert.json");
    }
}
