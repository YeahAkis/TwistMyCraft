package org.notionsmp.twistmycraft.challenge;

import net.minecraft.util.Identifier;

public abstract class Challenge {
    private final ChallengeDefinition definition = getClass().getAnnotation(ChallengeDefinition.class);

    public final String getId() {
        return definition.id();
    }

    public final String getName() {
        return definition.name();
    }

    public final ChallengeMode getMode() {
        return definition.mode();
    }

    public final ChallengeTiming getTiming() {
        return definition.timing();
    }

    public final int getDurationSeconds() {
        return definition.durationSeconds();
    }

    public final int getDurationTicks() {
        return Math.max(1, getDurationSeconds() * 20);
    }

    public void onServerStart(ChallengeServerContext context, ChallengeInstance instance) {
    }

    public void onServerTick(ChallengeServerContext context, ChallengeInstance instance) {
    }

    public void onServerStop(ChallengeServerContext context, ChallengeInstance instance) {
    }

    public void onClientStart(ChallengeClientContext context, ChallengeInstance instance) {
    }

    public void onClientTick(ChallengeClientContext context, ChallengeInstance instance) {
    }

    public void onClientStop(ChallengeClientContext context, ChallengeInstance instance) {
    }

    public boolean invertMovement() {
        return false;
    }

    public boolean preventJump() {
        return false;
    }

    public boolean offCenter() {
        return false;
    }

    public boolean stretched() {
        return false;
    }

    public boolean lockControls() {
        return false;
    }

    public boolean lockMouseOptions() {
        return false;
    }

    public boolean lockLanguageOptions() {
        return false;
    }

    public boolean lockFov() {
        return false;
    }

    public boolean forceInvertMouse() {
        return false;
    }

    public Double getFovOverride(double originalFov, ChallengeInstance instance) {
        return null;
    }

    public Identifier getShader(ChallengeInstance instance) {
        return null;
    }

    public ViewportMask getViewportMask(int screenWidth, int screenHeight, float tickDelta, long tickCounter, ChallengeInstance instance) {
        return null;
    }
}
