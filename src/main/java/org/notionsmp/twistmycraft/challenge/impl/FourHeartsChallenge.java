package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.TimedServerChallenge;

@ChallengeDefinition(id = "four_hearts", name = "Max Health 4 Hearts", mode = ChallengeMode.SERVER, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class FourHeartsChallenge extends TimedServerChallenge {
    @Override
    protected void apply(ServerPlayerEntity player) {
        if (player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH) != null) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
            if (player.getHealth() > 8.0F) {
                player.setHealth(8.0F);
            }
        }
    }

    @Override
    protected void revert(ServerPlayerEntity player) {
        if (player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH) != null) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
            if (player.getHealth() > 20.0F) {
                player.setHealth(20.0F);
            }
        }
    }
}
