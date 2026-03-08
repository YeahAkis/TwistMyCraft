package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeClientContext;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;

import java.util.List;
import java.util.Random;

@ChallengeDefinition(id = "random_language", name = "Random Language", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class RandomLanguageChallenge extends Challenge {
    @Override
    public void onClientStart(ChallengeClientContext context, ChallengeInstance instance) {
        context.rememberLanguage();
        List<String> languages = context.getAvailableLanguageCodes();
        if (languages.isEmpty()) {
            return;
        }
        Random random = new Random();
        String current = context.getRememberedLanguageCode();
        String selected = languages.get(random.nextInt(languages.size()));
        if (languages.size() > 1) {
            while (selected.equals(current)) {
                selected = languages.get(random.nextInt(languages.size()));
            }
        }
        context.setLanguage(selected);
        context.reloadResources();
    }

    @Override
    public void onClientStop(ChallengeClientContext context, ChallengeInstance instance) {
        if (context.hasActiveChallenge(getId())) {
            return;
        }
        String code = context.getRememberedLanguageCode();
        if (code != null) {
            context.setLanguage(code);
            context.reloadResources();
        }
    }

    @Override
    public boolean lockLanguageOptions() {
        return true;
    }
}
