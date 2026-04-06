package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.TimedServerChallenge;

@ChallengeDefinition(id = "slow", name = "Somebody say \"speed\"run?", mode = ChallengeMode.SERVER, timing = ChallengeTiming.TIMED, durationSeconds = 90)
public class SlowChallenge extends TimedServerChallenge {
    private static final Identifier SLOW_ID = Identifier.of("twistmycraft", "slow");

    @Override
    protected void apply(ServerPlayerEntity player) {
        if (player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED) == null) {
            return;
        }
        if (player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).getModifier(SLOW_ID) == null) {
            player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).addTemporaryModifier(
                    new EntityAttributeModifier(SLOW_ID, -0.08, EntityAttributeModifier.Operation.ADD_VALUE)
            );
        }
    }

    @Override
    protected void revert(ServerPlayerEntity player) {
        if (player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED) != null) {
            player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).removeModifier(SLOW_ID);
        }
    }
}
