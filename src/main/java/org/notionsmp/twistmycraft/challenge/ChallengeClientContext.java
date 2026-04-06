package org.notionsmp.twistmycraft.challenge;

import net.minecraft.util.Identifier;

import java.util.List;

public interface ChallengeClientContext {
    boolean hasActiveChallenge(String challengeId);

    void rememberFov();

    Double getRememberedFov();

    void rememberInvertMouse();

    Boolean getRememberedInvertMouse();

    void rememberLanguage();

    String getRememberedLanguageCode();

    void setLanguage(String code);

    List<String> getAvailableLanguageCodes();

    void reloadResources();

    void loadShader(Identifier shaderId);

    void disableShader();

    Identifier getLoadedShader();

    List<Identifier> getAvailableShaders();

    long getTickCounter();
}
