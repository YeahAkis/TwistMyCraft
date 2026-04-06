package org.notionsmp.twistmycraft.challenge;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Collection;
import java.util.Random;

public interface ChallengeServerContext {
    MinecraftServer getServer();

    Collection<ServerPlayerEntity> getPlayers();

    Random getRandom();

    boolean hasActiveChallenge(String challengeId);
}
