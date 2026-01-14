package org.notionsmp.twistmycraft.challenge;

import java.util.Random;

public enum ChallengeType {
    QUAKE_FOV("Quake Pro FOV"),
    NO_JUMP("No Jumping"),
    INVERTED_KEYS("Inverted Controls"),
    INVERTED_MOUSE("Inverted Mouse"),
    UPSIDE_DOWN("Upside Down"),
    RANDOM_LANGUAGE("Random Language"),
    ANGRY_BEES("Angry Bees"),
    FOUR_HEARTS("Max Health 4 Hearts"),
    RANDOM_DROPS("Random Drops"),
    HALF_SCREEN("Half Screen"),
    STRETCHED("Stretched"),
    INVERTED_WORLD("Inverted World");

    private static final ChallengeType[] VALUES = values();
    private final String displayName;

    ChallengeType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ChallengeType random(Random random) {
        return VALUES[random.nextInt(VALUES.length)];
    }
}
