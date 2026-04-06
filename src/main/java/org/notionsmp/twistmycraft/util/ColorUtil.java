package org.notionsmp.twistmycraft.util;

public class ColorUtil {
    private static long startTime = System.currentTimeMillis();

    public static int getSineWaveColor(int color1, int color2, int durationTicks) {
        long elapsed = System.currentTimeMillis() - startTime;
        float progress = (float) (Math.sin(elapsed * Math.PI / (durationTicks * 50)) + 1) * 0.5f;

        int a1 = (color1 >> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;

        int a2 = (color2 >> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;

        if (a1 == 0) a1 = 0xFF;
        if (a2 == 0) a2 = 0xFF;

        int a = (int) (a1 + (a2 - a1) * progress);
        int r = (int) (r1 + (r2 - r1) * progress);
        int g = (int) (g1 + (g2 - g1) * progress);
        int b = (int) (b1 + (b2 - b1) * progress);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
