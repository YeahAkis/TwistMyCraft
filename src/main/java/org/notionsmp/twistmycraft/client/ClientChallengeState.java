package org.notionsmp.twistmycraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.*;
import org.notionsmp.twistmycraft.mixin.invoker.GameRendererInvoker;

import java.util.*;

public final class ClientChallengeState {
    private static final int INSTANT_DISPLAY_TICKS = 100;
    private static final Map<Long, ChallengeInstance> ACTIVE = new LinkedHashMap<>();
    private static final Map<Long, DisplayEntry> RECENT = new LinkedHashMap<>();
    private static final Context CONTEXT = new Context();
    private static boolean running;
    private static boolean paused;
    private static int intervalTicks;
    private static int intervalRemainingTicks;
    private static long tickCounter;
    private static Integer rememberedFov;
    private static Boolean rememberedInvertMouse;
    private static String rememberedLanguageCode;
    private static Boolean writeFovValue;
    private static Boolean writeInvertMouseValue;
    private static Identifier appliedShader;

    private ClientChallengeState() {
    }

    public static void applySync(boolean runningValue, boolean pausedValue, int intervalTicksValue, int intervalRemainingTicksValue, List<SyncEntry> entries) {
        running = runningValue;
        paused = pausedValue;
        intervalTicks = intervalTicksValue;
        intervalRemainingTicks = intervalRemainingTicksValue;

        Map<Long, SyncEntry> incoming = new LinkedHashMap<>();
        for (SyncEntry entry : entries) {
            incoming.put(entry.token(), entry);
            ChallengeInstance instance = ACTIVE.get(entry.token());
            if (instance == null) {
                Challenge challenge = ChallengeRegistry.get(entry.id());
                if (challenge == null) {
                    continue;
                }
                instance = new ChallengeInstance(entry.token(), challenge, entry.totalTicks(), entry.remainingTicks());
                ACTIVE.put(entry.token(), instance);
                if (challenge.getMode() == ChallengeMode.CLIENT) {
                    challenge.onClientStart(CONTEXT, instance);
                }
            } else {
                instance.setRemainingTicks(entry.remainingTicks());
            }
        }

        List<Long> removed = new ArrayList<>();
        for (Long token : ACTIVE.keySet()) {
            if (!incoming.containsKey(token)) {
                removed.add(token);
            }
        }
        removed.sort(Comparator.reverseOrder());
        for (Long token : removed) {
            ChallengeInstance instance = ACTIVE.remove(token);
            if (instance != null) {
                if (instance.getTotalTicks() <= 1) {
                    RECENT.put(token, new DisplayEntry(
                            instance.getChallenge().getName(),
                            INSTANT_DISPLAY_TICKS,
                            INSTANT_DISPLAY_TICKS,
                            true
                    ));
                }
                if (instance.getChallenge().getMode() == ChallengeMode.CLIENT) {
                    instance.getChallenge().onClientStop(CONTEXT, instance);
                }
            }
        }
    }

    public static void tick(MinecraftClient client) {
        tickCounter++;
        tickRecent();
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT) {
                instance.getChallenge().onClientTick(CONTEXT, instance);
            }
        }
        applyFov(client);
        applyInvertMouse(client);
        applyShader(client);
    }

    public static void resetAll() {
        List<Long> tokens = new ArrayList<>(ACTIVE.keySet());
        tokens.sort(Comparator.reverseOrder());
        for (Long token : tokens) {
            ChallengeInstance instance = ACTIVE.remove(token);
            if (instance != null && instance.getChallenge().getMode() == ChallengeMode.CLIENT) {
                instance.getChallenge().onClientStop(CONTEXT, instance);
            }
        }
        running = false;
        paused = false;
        intervalTicks = 0;
        intervalRemainingTicks = 0;
        RECENT.clear();
        restoreFov(MinecraftClient.getInstance());
        restoreInvertMouse(MinecraftClient.getInstance());
        restoreLanguage(MinecraftClient.getInstance());
        disableShader(MinecraftClient.getInstance());
    }

    public static boolean isChallengeActive(String challengeId) {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getId().equals(challengeId)) {
                return true;
            }
        }
        return false;
    }

    public static boolean invertMovement() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().invertMovement()) {
                return true;
            }
        }
        return false;
    }

    public static boolean preventJump() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().preventJump()) {
                return true;
            }
        }
        return false;
    }

    public static boolean offCenter() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().offCenter()) {
                return true;
            }
        }
        return false;
    }

    public static boolean stretched() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().stretched()) {
                return true;
            }
        }
        return false;
    }

    public static boolean lockControls() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().lockControls()) {
                return true;
            }
        }
        return false;
    }

    public static boolean lockMouseOptions() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().lockMouseOptions()) {
                return true;
            }
        }
        return false;
    }

    public static boolean lockLanguageOptions() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().lockLanguageOptions()) {
                return true;
            }
        }
        return false;
    }

    public static boolean lockFov() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().lockFov()) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasShaderChallenge() {
        return currentShaderInstance() != null;
    }

    public static ViewportMask getViewportMask(int screenWidth, int screenHeight, float tickDelta) {
        List<ChallengeInstance> values = new ArrayList<>(ACTIVE.values());
        values.sort(Comparator.comparingLong(ChallengeInstance::getToken).reversed());
        for (ChallengeInstance instance : values) {
            if (instance.getChallenge().getMode() != ChallengeMode.CLIENT) {
                continue;
            }
            ViewportMask mask = instance.getChallenge().getViewportMask(screenWidth, screenHeight, tickDelta, tickCounter, instance);
            if (mask != null) {
                return mask;
            }
        }
        return null;
    }

    public static List<DisplayEntry> getDisplayEntries() {
        List<DisplayEntry> entries = new ArrayList<>();
        List<ChallengeInstance> values = new ArrayList<>(ACTIVE.values());
        values.sort(Comparator.comparingLong(ChallengeInstance::getToken).reversed());
        for (ChallengeInstance instance : values) {
            entries.add(new DisplayEntry(
                    instance.getChallenge().getName(),
                    instance.getTotalTicks(),
                    instance.getRemainingTicks(),
                    instance.getTotalTicks() <= 1
            ));
        }
        List<Map.Entry<Long, DisplayEntry>> recentEntries = new ArrayList<>(RECENT.entrySet());
        recentEntries.sort((left, right) -> Long.compare(right.getKey(), left.getKey()));
        for (Map.Entry<Long, DisplayEntry> entry : recentEntries) {
            entries.add(entry.getValue());
        }
        return entries;
    }

    public static boolean hasIntervalBar() {
        return intervalTicks > 0;
    }

    public static int getIntervalTicks() {
        return intervalTicks;
    }

    public static int getIntervalRemainingTicks() {
        return intervalRemainingTicks;
    }

    public static void beforeOptionsWrite(GameOptions options) {
        writeFovValue = rememberedFov != null;
        writeInvertMouseValue = rememberedInvertMouse != null;
        if (rememberedFov != null) {
            options.getFov().setValue(rememberedFov);
        }
        if (rememberedInvertMouse != null) {
            options.getInvertYMouse().setValue(rememberedInvertMouse);
        }
    }

    public static void afterOptionsWrite(GameOptions options) {
        if (Boolean.TRUE.equals(writeFovValue)) {
            Integer value = currentFovOverride();
            if (value != null) {
                options.getFov().setValue(value);
            }
        }
        if (Boolean.TRUE.equals(writeInvertMouseValue) && shouldInvertMouse()) {
            options.getInvertYMouse().setValue(true);
        }
        writeFovValue = null;
        writeInvertMouseValue = null;
    }

    private static void applyFov(MinecraftClient client) {
        if (client == null) {
            return;
        }
        Integer override = currentFovOverride();
        if (override == null) {
            restoreFov(client);
            return;
        }
        if (rememberedFov == null) {
            rememberedFov = client.options.getFov().getValue();
        }
        client.options.getFov().setValue(override);
    }

    private static void restoreFov(MinecraftClient client) {
        if (client == null || rememberedFov == null) {
            return;
        }
        client.options.getFov().setValue(rememberedFov);
        rememberedFov = null;
    }

    private static Integer currentFovOverride() {
        Integer original = rememberedFov;
        List<ChallengeInstance> values = new ArrayList<>(ACTIVE.values());
        values.sort(Comparator.comparingLong(ChallengeInstance::getToken).reversed());
        for (ChallengeInstance instance : values) {
            if (instance.getChallenge().getMode() != ChallengeMode.CLIENT) {
                continue;
            }
            if (original == null) {
                original = MinecraftClient.getInstance() == null ? null : MinecraftClient.getInstance().options.getFov().getValue();
            }
            double originalValue = original == null ? 70.0 : original;
            Double override = instance.getChallenge().getFovOverride(originalValue, instance);
            if (override != null) {
                return (int) Math.round(override);
            }
        }
        return null;
    }

    private static void applyInvertMouse(MinecraftClient client) {
        if (client == null) {
            return;
        }
        if (!shouldInvertMouse()) {
            restoreInvertMouse(client);
            return;
        }
        if (rememberedInvertMouse == null) {
            rememberedInvertMouse = client.options.getInvertYMouse().getValue();
        }
        client.options.getInvertYMouse().setValue(true);
    }

    private static boolean shouldInvertMouse() {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() == ChallengeMode.CLIENT && instance.getChallenge().forceInvertMouse()) {
                return true;
            }
        }
        return false;
    }

    private static void restoreInvertMouse(MinecraftClient client) {
        if (client == null || rememberedInvertMouse == null) {
            return;
        }
        client.options.getInvertYMouse().setValue(rememberedInvertMouse);
        rememberedInvertMouse = null;
    }

    private static void applyShader(MinecraftClient client) {
        if (client == null) {
            return;
        }
        ChallengeInstance instance = currentShaderInstance();
        if (instance == null) {
            disableShader(client);
            return;
        }
        Identifier shader = instance.getChallenge().getShader(instance);
        if (shader == null) {
            disableShader(client);
            return;
        }
        Identifier active = client.gameRenderer.getPostProcessorId();
        if (!shader.equals(appliedShader) || active == null || !shader.equals(active)) {
            CONTEXT.loadShader(shader);
        }
    }

    private static ChallengeInstance currentShaderInstance() {
        ChallengeInstance selected = null;
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getMode() != ChallengeMode.CLIENT) {
                continue;
            }
            if (instance.getChallenge().getShader(instance) != null) {
                selected = instance;
            }
        }
        return selected;
    }

    private static void disableShader(MinecraftClient client) {
        if (client == null) {
            return;
        }
        if (client.gameRenderer.getPostProcessorId() != null) {
            client.gameRenderer.clearPostProcessor();
        }
        appliedShader = null;
    }

    private static void restoreLanguage(MinecraftClient client) {
        if (client == null || rememberedLanguageCode == null) {
            return;
        }
        CONTEXT.setLanguage(rememberedLanguageCode);
        CONTEXT.reloadResources();
        rememberedLanguageCode = null;
    }

    private static void tickRecent() {
        List<Long> expired = new ArrayList<>();
        List<Map.Entry<Long, DisplayEntry>> updates = new ArrayList<>();
        for (Map.Entry<Long, DisplayEntry> entry : RECENT.entrySet()) {
            DisplayEntry display = entry.getValue();
            int remaining = display.remainingTicks() - 1;
            if (remaining <= 0) {
                expired.add(entry.getKey());
            } else {
                updates.add(Map.entry(entry.getKey(), new DisplayEntry(display.name(), display.totalTicks(), remaining, true)));
            }
        }
        for (Map.Entry<Long, DisplayEntry> entry : updates) {
            RECENT.put(entry.getKey(), entry.getValue());
        }
        for (Long token : expired) {
            RECENT.remove(token);
        }
    }

    public record SyncEntry(long token, String id, int totalTicks, int remainingTicks) {
    }

    public record DisplayEntry(String name, int totalTicks, int remainingTicks, boolean instant) {
    }

    private static final class Context implements ChallengeClientContext {
        @Override
        public boolean hasActiveChallenge(String challengeId) {
            return isChallengeActive(challengeId);
        }

        @Override
        public void rememberFov() {
            if (rememberedFov == null && MinecraftClient.getInstance() != null) {
                rememberedFov = MinecraftClient.getInstance().options.getFov().getValue();
            }
        }

        @Override
        public Double getRememberedFov() {
            return rememberedFov == null ? null : rememberedFov.doubleValue();
        }

        @Override
        public void rememberInvertMouse() {
            if (rememberedInvertMouse == null && MinecraftClient.getInstance() != null) {
                rememberedInvertMouse = MinecraftClient.getInstance().options.getInvertYMouse().getValue();
            }
        }

        @Override
        public Boolean getRememberedInvertMouse() {
            return rememberedInvertMouse;
        }

        @Override
        public void rememberLanguage() {
            if (rememberedLanguageCode != null) {
                return;
            }
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null) {
                return;
            }
            rememberedLanguageCode = client.getLanguageManager().getLanguage();
        }

        @Override
        public String getRememberedLanguageCode() {
            return rememberedLanguageCode;
        }

        @Override
        public void setLanguage(String code) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null) {
                return;
            }
            LanguageManager manager = client.getLanguageManager();
            if (manager.getLanguage(code) != null) {
                manager.setLanguage(code);
            }
        }

        @Override
        public List<String> getAvailableLanguageCodes() {
            MinecraftClient client = MinecraftClient.getInstance();
            List<String> codes = new ArrayList<>();
            if (client == null) {
                return codes;
            }
            codes.addAll(client.getLanguageManager().getAllLanguages().keySet());
            return codes;
        }

        @Override
        public void reloadResources() {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) {
                client.reloadResources();
            }
        }

        @Override
        public void loadShader(Identifier shaderId) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null) {
                return;
            }
            client.execute(() -> {
                ((GameRendererInvoker) client.gameRenderer).invokeSetPostProcessor(shaderId);
                appliedShader = shaderId;
            });
        }

        @Override
        public void disableShader() {
            ClientChallengeState.disableShader(MinecraftClient.getInstance());
        }

        @Override
        public Identifier getLoadedShader() {
            return appliedShader;
        }

        @Override
        public List<Identifier> getAvailableShaders() {
            return List.of(
                    Identifier.of("twistmycraft", "desaturate"),
                    Identifier.of("minecraft", "invert"),
                    Identifier.of("twistmycraft", "mosaic"),
                    Identifier.of("twistmycraft", "oversaturate"),
                    Identifier.of("twistmycraft", "red")
            );
        }

        @Override
        public long getTickCounter() {
            return tickCounter;
        }
    }
}
