package org.notionsmp.twistmycraft.challenge;

import java.util.HashMap;
import java.util.Map;

public class ChallengeInstance {
    private final long token;
    private final Challenge challenge;
    private final int totalTicks;
    private final Map<String, Object> data = new HashMap<>();
    private int remainingTicks;

    public ChallengeInstance(long token, Challenge challenge, int totalTicks, int remainingTicks) {
        this.token = token;
        this.challenge = challenge;
        this.totalTicks = totalTicks;
        this.remainingTicks = remainingTicks;
    }

    public long getToken() {
        return token;
    }

    public Challenge getChallenge() {
        return challenge;
    }

    public int getTotalTicks() {
        return totalTicks;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public void setRemainingTicks(int remainingTicks) {
        this.remainingTicks = remainingTicks;
    }

    public void putData(String key, Object value) {
        data.put(key, value);
    }

    public Object getData(String key) {
        return data.get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T getData(String key, Class<T> type) {
        Object value = data.get(key);
        if (value == null || !type.isInstance(value)) {
            return null;
        }
        return (T) value;
    }

    public boolean hasData(String key) {
        return data.containsKey(key);
    }
}
