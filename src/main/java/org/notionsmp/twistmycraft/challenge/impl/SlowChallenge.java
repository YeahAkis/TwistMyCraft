package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.TimedServerChallenge;

import java.util.UUID;

@ChallengeDefinition(id = "slow", name = "Somebody say \"speed\"run?", mode = ChallengeMode.SERVER, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class SlowChallenge extends TimedServerChallenge {
    private static final UUID SLOW_UUID = UUID.fromString("f35991f1-dc56-445f-97ab-1bce60d74faa");

    @Override
    protected void apply(ServerPlayerEntity player) {
        if (player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED) == null) {
            return;
        }
        if (player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).getModifier(SLOW_UUID) == null) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).addTemporaryModifier(
                    new EntityAttributeModifier(SLOW_UUID, "slow", -0.08, EntityAttributeModifier.Operation.ADDITION)
            );
        }
    }

    @Override
    protected void revert(ServerPlayerEntity player) {
        if (player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED) != null) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).removeModifier(SLOW_UUID);
        }
    }
}
