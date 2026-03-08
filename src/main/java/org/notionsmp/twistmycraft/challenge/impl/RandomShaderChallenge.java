package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ChallengeClientContext;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.ShaderChallenge;

import java.util.List;
import java.util.Random;

@ChallengeDefinition(id = "random_shader", name = "Shader Roulette", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class RandomShaderChallenge extends ShaderChallenge {
    @Override
    public void onClientStart(ChallengeClientContext context, ChallengeInstance instance) {
        roll(context, instance);
    }

    @Override
    public void onClientTick(ChallengeClientContext context, ChallengeInstance instance) {
        Integer nextRoll = instance.getData("nextRoll", Integer.class);
        if (nextRoll == null || context.getTickCounter() >= nextRoll) {
            roll(context, instance);
        }
    }

    @Override
    protected Identifier getShaderId(ChallengeInstance instance) {
        return instance.getData("shaderId", Identifier.class);
    }

    private void roll(ChallengeClientContext context, ChallengeInstance instance) {
        List<Identifier> shaders = context.getAvailableShaders();
        if (shaders.isEmpty()) {
            instance.putData("shaderId", null);
            return;
        }
        Random random = new Random();
        Identifier current = instance.getData("shaderId", Identifier.class);
        Identifier selected = shaders.get(random.nextInt(shaders.size()));
        if (shaders.size() > 1) {
            while (selected.equals(current)) {
                selected = shaders.get(random.nextInt(shaders.size()));
            }
        }
        instance.putData("shaderId", selected);
        instance.putData("nextRoll", (int) context.getTickCounter() + 100);
    }
}
