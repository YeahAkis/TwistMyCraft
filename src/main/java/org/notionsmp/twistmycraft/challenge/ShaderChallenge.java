package org.notionsmp.twistmycraft.challenge;

import net.minecraft.util.Identifier;

public abstract class ShaderChallenge extends Challenge {
    protected abstract Identifier getShaderId(ChallengeInstance instance);

    @Override
    public final Identifier getShader(ChallengeInstance instance) {
        return getShaderId(instance);
    }
}
