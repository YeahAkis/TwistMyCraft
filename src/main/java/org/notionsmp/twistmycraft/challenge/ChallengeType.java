package org.notionsmp.twistmycraft.challenge;

import java.util.Random;

public enum ChallengeType {
    ANGRY_BEES("Angry Bees"),
    ANGRY_WOLVES("Angry Wolves"),
    BARTER("Let's barter!"),
    CHICKEN_JOCKEY("CHICKEN JOCKEY!"),
    DESATURATE("Ewww where's the color"),
    FOUR_HEARTS("Max Health 4 Hearts"),
    GOLEMS("Here, have some iron"),
    INVERT_COLOR("Inverted Colors"),
    INVERTED_KEYS("Inverted Controls"),
    INVERTED_MOUSE("Inverted Mouse"),
    MIDAS_TOUCH("Midas Touch"),
    MEGA_INVERT("Why don't we invert everything"),
    MOSAIC("Low resolution"),
    NETHER("Here, have some Nether"),
    NO_JUMP("No Jumping"),
    OFF_CENTER("Off Centered"),
    OVERSATURATE("My eyes are bleeding"),
    QUAKE_FOV("Quake Pro FOV"),
    RANDOM_DROPS("Random Drops"),
    RANDOM_LANGUAGE("Random Language"),
    RANDOM_SHADER("Shader Roulette"),
    RED_SCREEN("Hope you like red!"),
    SLOW("Somebody say \"speed\"run?"),
    SPIDER_JOCKEY("Yuck, I hate spiders"),
    STRETCHED("Stretched"),
    UPSIDE_DOWN("Upside Down");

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
