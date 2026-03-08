package org.notionsmp.twistmycraft.challenge.impl;

import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.framework.SpawnChallenge;

@ChallengeDefinition(id = "spider_jockey", name = "Yuck, I hate spiders", mode = ChallengeMode.SERVER, timing = ChallengeTiming.INSTANT)
public class SpiderJockeyChallenge extends SpawnChallenge {
    @Override
    protected void spawn(ServerPlayerEntity player) {
        spawnJockey(player, EntityType.SPIDER, EntityType.SKELETON, 1, false);
    }
}
