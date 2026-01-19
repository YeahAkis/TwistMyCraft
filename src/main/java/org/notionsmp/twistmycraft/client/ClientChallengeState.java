package org.notionsmp.twistmycraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ChallengeType;
import org.notionsmp.twistmycraft.mixin.accessor.GameRendererAccessor;
import org.notionsmp.twistmycraft.mixin.invoker.GameRendererInvoker;

import java.util.*;

public class ClientChallengeState {
    public static ChallengeType active;
    public static int barTicks;
    public static int barMax;

    private static int shaderChangeTimer = 0;
    private static final int SHADER_CHANGE_INTERVAL = 100;

    private static int currentShaderIndex = -1;
    private static Identifier currentShaderId = null;

    private static List<Identifier> validShaders = null;

    public static double oldFov;
    public static boolean oldInvertMouse;
    public static LanguageDefinition oldLanguage;
    public static Map<String, InputUtil.Key> oldKeybinds = new HashMap<>();

    public static boolean noJump;
    public static boolean invertedKeys;
    public static boolean offCenter;
    public static boolean stretched;

    private static final Set<ChallengeType> SHADER_CHALLENGES = Set.of(
            ChallengeType.RED_SCREEN,
            ChallengeType.DESATURATE,
            ChallengeType.INVERT_COLOR,
            ChallengeType.OVERSATURATE,
            ChallengeType.MOSAIC,
            ChallengeType.MEGA_INVERT,
            ChallengeType.RANDOM_SHADER
    );

    public static int disabledKey = -1;
    public static final List<Integer> disabledKeys = new ArrayList<>();

    public static void start(ChallengeType type) {
        active = type;
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;

        shaderChangeTimer = 0;
        currentShaderIndex = -1;
        currentShaderId = null;
        validShaders = null;

        if (type == ChallengeType.QUAKE_FOV) {
            oldFov = o.fov;
            o.fov = 140;
        }

        if (type == ChallengeType.UPSIDE_DOWN) {
            oldFov = o.fov;
            o.fov = -oldFov;
        }

        if (type == ChallengeType.INVERTED_MOUSE || type == ChallengeType.MEGA_INVERT) {
            oldInvertMouse = o.invertYMouse;
            o.invertYMouse = true;
        }

        if (type == ChallengeType.NO_JUMP) noJump = true;
        if (type == ChallengeType.OFF_CENTER) offCenter = true;
        if (type == ChallengeType.STRETCHED) stretched = true;

        if (type == ChallengeType.INVERTED_KEYS || type == ChallengeType.MEGA_INVERT) invertedKeys = true;

        if (type == ChallengeType.RANDOM_LANGUAGE) {
            LanguageManager lm = mc.getLanguageManager();
            oldLanguage = lm.getLanguage();
            List<LanguageDefinition> list = new ArrayList<>(lm.getAllLanguages());
            lm.setLanguage(list.get(new Random().nextInt(list.size())));
            mc.reloadResources();
        }

        if (type == ChallengeType.RANDOM_SHADER) {
            applyRandomShader();
        }
    }

    public static void end() {
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;

        if (active == ChallengeType.QUAKE_FOV || active == ChallengeType.UPSIDE_DOWN) o.fov = oldFov;
        if (active == ChallengeType.INVERTED_MOUSE || active == ChallengeType.MEGA_INVERT) o.invertYMouse = oldInvertMouse;
        if (active == ChallengeType.RANDOM_LANGUAGE && oldLanguage != null) {
            mc.getLanguageManager().setLanguage(oldLanguage);
            mc.reloadResources();
        }

        if (SHADER_CHALLENGES.contains(active)) {
            mc.gameRenderer.disableShader();
        }

        noJump = false;
        invertedKeys = false;
        offCenter = false;
        stretched = false;
        disabledKeys.clear();
        oldKeybinds.clear();
        active = null;
        shaderChangeTimer = 0;
        currentShaderIndex = -1;
        currentShaderId = null;
        validShaders = null;
    }

    private static Identifier getShaderId(ChallengeType type) {
        return switch (type) {
            case RED_SCREEN -> new Identifier("twistmycraft", "shaders/post/red.json");
            case DESATURATE -> new Identifier("twistmycraft", "shaders/post/desaturate.json");
            case INVERT_COLOR, MEGA_INVERT -> new Identifier("minecraft", "shaders/post/invert.json");
            case OVERSATURATE -> new Identifier("twistmycraft", "shaders/post/oversaturate.json");
            case MOSAIC -> new Identifier("twistmycraft", "shaders/post/mosaic.json");
            default -> null;
        };
    }

    public static void tick(MinecraftClient client) {
        if (active == null) return;

        if (active == ChallengeType.RANDOM_SHADER) {

            ensureCurrentShaderIsActive();

            shaderChangeTimer++;
            if (shaderChangeTimer >= SHADER_CHANGE_INTERVAL) {
                applyRandomShader();
                shaderChangeTimer = 0;
            }
        } else if (SHADER_CHALLENGES.contains(active)) {
            applyShader(getShaderId(active));
        }
    }

    private static void applyShader(Identifier shaderId) {
        MinecraftClient.getInstance().execute(() -> {
            try {
                ((GameRendererInvoker) MinecraftClient.getInstance().gameRenderer).invokeLoadShader(shaderId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static void ensureCurrentShaderIsActive() {

        MinecraftClient.getInstance().execute(() -> {
            try {

                if (currentShaderId != null && MinecraftClient.getInstance().gameRenderer.getShader() == null) {

                    applyShader(currentShaderId);
                    System.out.println("Reapplied current shader after F5: " + currentShaderId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static void loadValidShaders() {
        if (validShaders != null) return;

        Identifier[] allShaders = GameRendererAccessor.getShadersLocations();
        validShaders = new ArrayList<>();

        for (Identifier shader : allShaders) {

            if (!shader.getPath().endsWith("outline.json")) {
                validShaders.add(shader);
            }
        }

        if (validShaders.isEmpty()) {
            System.err.println("No valid shaders found!");
        }
    }

    private static int getRandomShaderIndex() {
        loadValidShaders();

        if (validShaders.isEmpty()) {
            return -1;
        }

        Random random = new Random();
        int newIndex;

        if (validShaders.size() == 1) {

            return 0;
        }

        do {
            newIndex = random.nextInt(validShaders.size());
        } while (newIndex == currentShaderIndex);

        return newIndex;
    }

    private static void applyRandomShader() {
        MinecraftClient.getInstance().execute(() -> {
            try {
                int newIndex = getRandomShaderIndex();

                if (newIndex == -1) {
                    System.err.println("Could not find a valid shader to apply!");
                    return;
                }

                loadValidShaders();
                Identifier randomShaderId = validShaders.get(newIndex);
                currentShaderIndex = newIndex;
                currentShaderId = randomShaderId;

                ((GameRendererInvoker) MinecraftClient.getInstance().gameRenderer).invokeLoadShader(randomShaderId);
                System.out.println("Applied random shader: " + randomShaderId + " (index: " + newIndex + ")");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public static Identifier getCurrentShader() {
        return currentShaderId;
    }

    public static int getCurrentShaderIndex() {
        return currentShaderIndex;
    }

    public static void resetAll() {
        end();
        barTicks = 0;
        barMax = 0;
    }
}