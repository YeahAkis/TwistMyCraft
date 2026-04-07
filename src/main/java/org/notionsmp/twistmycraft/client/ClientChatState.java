package org.notionsmp.twistmycraft.client;

import java.util.ArrayList;
import java.util.List;

public class ClientChatState {
    public static final List<ChatMessage> messages = new ArrayList<>();
    private static final int MAX_MESSAGES = 15;

    private static final long LIFETIME_MS = 15_000L;
    private static final long FADE_OUT_MS = 900L;
    private static final long POP_IN_MS = 120L;

    public static void addMessage(String sourceKey, String name, String message, int color, boolean isMod) {
        if (messages.size() >= MAX_MESSAGES) {
            messages.remove(0);
        }
        messages.add(new ChatMessage(sourceKey, name, message, color, isMod, System.currentTimeMillis()));
    }

    public static void tickCull() {
        long now = System.currentTimeMillis();
        messages.removeIf(m -> now - m.createdAtMs() >= LIFETIME_MS);
    }

    public static float alpha(ChatMessage m) {
        long now = System.currentTimeMillis();
        long age = now - m.createdAtMs();
        if (age <= 0) return 0.0f;

        float a = 1.0f;

        if (age < POP_IN_MS) {
            a *= (float) age / (float) POP_IN_MS;
        }

        long fadeStart = LIFETIME_MS - FADE_OUT_MS;
        if (age > fadeStart) {
            float t = (float) (age - fadeStart) / (float) FADE_OUT_MS;
            if (t < 0f) t = 0f;
            if (t > 1f) t = 1f;
            a *= (1.0f - t);
        }

        if (a < 0f) a = 0f;
        if (a > 1f) a = 1f;
        return a;
    }

    public record ChatMessage(String sourceKey, String name, String message, int color, boolean isMod, long createdAtMs) {
    }
}
