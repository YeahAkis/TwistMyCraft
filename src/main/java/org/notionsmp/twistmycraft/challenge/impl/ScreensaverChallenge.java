package org.notionsmp.twistmycraft.challenge.impl;

import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeClientContext;
import org.notionsmp.twistmycraft.challenge.ChallengeDefinition;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeMode;
import org.notionsmp.twistmycraft.challenge.ChallengeTiming;
import org.notionsmp.twistmycraft.challenge.ViewportMask;

@ChallengeDefinition(id = "screensaver", name = "Screensaver", mode = ChallengeMode.CLIENT, timing = ChallengeTiming.TIMED, durationSeconds = 120)
public class ScreensaverChallenge extends Challenge {
    private static final String X_KEY = "x";
    private static final String Y_KEY = "y";
    private static final String PREV_X_KEY = "prevX";
    private static final String PREV_Y_KEY = "prevY";
    private static final String VX_KEY = "vx";
    private static final String VY_KEY = "vy";
    private static final String W_KEY = "w";
    private static final String H_KEY = "h";
    private static final String LAST_TICK_KEY = "lastTick";

    @Override
    public ViewportMask getViewportMask(int screenWidth, int screenHeight, float tickDelta, long tickCounter, ChallengeInstance instance) {
        int width = Math.max(24, screenWidth / 3);
        int height = Math.max(24, screenHeight / 3);
        int maxX = Math.max(0, screenWidth - width);
        int maxY = Math.max(0, screenHeight - height);

        Double x = instance.getData(X_KEY, Double.class);
        Double y = instance.getData(Y_KEY, Double.class);
        Double prevX = instance.getData(PREV_X_KEY, Double.class);
        Double prevY = instance.getData(PREV_Y_KEY, Double.class);
        Double vx = instance.getData(VX_KEY, Double.class);
        Double vy = instance.getData(VY_KEY, Double.class);
        Long lastTick = instance.getData(LAST_TICK_KEY, Long.class);

        if (x == null || y == null || prevX == null || prevY == null || vx == null || vy == null || width != valueOrZero(instance.getData(W_KEY, Integer.class)) || height != valueOrZero(instance.getData(H_KEY, Integer.class))) {
            x = (double) Math.max(0, (screenWidth - width) / 2);
            y = (double) Math.max(0, (screenHeight - height) / 2);
            prevX = x;
            prevY = y;
            vx = 4.5;
            vy = 3.25;
            instance.putData(W_KEY, width);
            instance.putData(H_KEY, height);
            instance.putData(X_KEY, x);
            instance.putData(Y_KEY, y);
            instance.putData(PREV_X_KEY, prevX);
            instance.putData(PREV_Y_KEY, prevY);
            instance.putData(VX_KEY, vx);
            instance.putData(VY_KEY, vy);
            instance.putData(LAST_TICK_KEY, tickCounter);
            return new ViewportMask((int) Math.round(x), (int) Math.round(y), width, height);
        }

        if (lastTick == null || lastTick.longValue() != tickCounter) {
            prevX = x;
            prevY = y;
            x += vx;
            y += vy;

            if (x <= 0.0 || x >= maxX) {
                vx = -vx;
                x = Math.max(0.0, Math.min(maxX, x));
            }
            if (y <= 0.0 || y >= maxY) {
                vy = -vy;
                y = Math.max(0.0, Math.min(maxY, y));
            }

            instance.putData(X_KEY, x);
            instance.putData(Y_KEY, y);
            instance.putData(PREV_X_KEY, prevX);
            instance.putData(PREV_Y_KEY, prevY);
            instance.putData(VX_KEY, vx);
            instance.putData(VY_KEY, vy);
            instance.putData(LAST_TICK_KEY, tickCounter);
        }

        double renderX = lerp(prevX, x, tickDelta);
        double renderY = lerp(prevY, y, tickDelta);
        return new ViewportMask(
                (int) Math.round(Math.max(0.0, Math.min(maxX, renderX))),
                (int) Math.round(Math.max(0.0, Math.min(maxY, renderY))),
                width,
                height
        );
    }

    private double lerp(double start, double end, float delta) {
        return start + ((end - start) * Math.max(0.0F, Math.min(1.0F, delta)));
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
