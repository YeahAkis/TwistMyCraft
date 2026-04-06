package org.notionsmp.twistmycraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.GameRules;
import org.notionsmp.twistmycraft.challenge.ChallengeRegistry;
import org.notionsmp.twistmycraft.challenge.ServerChallengeManager;
import org.notionsmp.twistmycraft.config.StreamerClientConfig;
import org.notionsmp.twistmycraft.config.StreamerServerConfig;
import org.notionsmp.twistmycraft.network.ModPackets;
import org.notionsmp.twistmycraft.stream.StreamerManager;

public class TwistMyCraft implements ModInitializer {
    public static final GameRules.Key<GameRules.IntRule> CHALLENGE_INTERVAL =
            GameRuleRegistry.register(
                    "challengeInterval",
                    GameRules.Category.MISC,
                    GameRuleFactory.createIntRule(60, 1, 86400)
            );

    @Override
    public void onInitialize() {
        ModPackets.init();
        StreamerClientConfig.load();
        StreamerServerConfig.load();
        ChallengeRegistry.init();
        ServerChallengeManager.init();
        StreamerManager.init();
    }
}
