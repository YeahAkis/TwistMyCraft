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
    ANGRY_WOLVES("Angry Wolves"),
    GOLEMS("Here, have some iron"),
    FOUR_HEARTS("Max Health 4 Hearts"),
    RANDOM_DROPS("Random Drops"),
    OFF_CENTER("Off Centered"),
    STRETCHED("Stretched"),
    RED_SCREEN("Hope you like red!"),
    DESATURATE("Ewww where's the color"),
    INVERT_COLOR("Inverted Colors"),
    MIDAS_TOUCH("Midas Touch"),
    OVERSATURATE("My eyes are bleeding"),
    MOSAIC("Low resolution"),
    SLOW("Somebody say \"speed\"run?"),
    BARTER("Let's barter!"),
    MEGA_INVERT("Why don't we invert everything");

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
