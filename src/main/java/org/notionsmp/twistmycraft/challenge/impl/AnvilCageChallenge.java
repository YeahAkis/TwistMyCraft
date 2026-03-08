package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.block.Blocks;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.CageChallenge;

@ChallengeDefinition(id = "anvil_cage", name = "Look up", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class AnvilCageChallenge extends CageChallenge {
    public AnvilCageChallenge() {
        super(Blocks.DAMAGED_ANVIL, true, 32);
    }
}
