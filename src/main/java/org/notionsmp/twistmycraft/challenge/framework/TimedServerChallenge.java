package org.notionsmp.twistmycraft.challenge.framework;

import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeServerContext;

public abstract class TimedServerChallenge extends Challenge {
    @Override
    public final void onServerStart(ChallengeServerContext context, ChallengeInstance instance) {
        for (ServerPlayerEntity player : context.getPlayers()) {
            apply(player);
        }
    }

    @Override
    public final void onServerTick(ChallengeServerContext context, ChallengeInstance instance) {
        for (ServerPlayerEntity player : context.getPlayers()) {
            apply(player);
        }
    }

    @Override
    public final void onServerStop(ChallengeServerContext context, ChallengeInstance instance) {
        for (ServerPlayerEntity player : context.getPlayers()) {
            revert(player);
        }
    }

    protected abstract void apply(ServerPlayerEntity player);

    protected void revert(ServerPlayerEntity player) {
    }
}
