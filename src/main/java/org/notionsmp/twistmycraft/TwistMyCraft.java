package org.notionsmp.twistmycraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.GameRules;
import org.notionsmp.twistmycraft.challenge.ServerChallengeManager;

public class TwistMyCraft implements ModInitializer {
    public static final GameRules.Key<GameRules.IntRule> CHALLENGE_INTERVAL =
            GameRuleRegistry.register("challengeInterval", GameRules.Category.MISC, GameRuleFactory.createIntRule(5, 1, 60));

    @Override
    public void onInitialize() {
        ServerChallengeManager.init();
    }
}
