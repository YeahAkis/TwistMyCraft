package org.notionsmp.twistmycraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.notionsmp.twistmycraft.challenge.ChallengeType;
import org.notionsmp.twistmycraft.mixin.accessor.KeyBindingAccessor;
import org.notionsmp.twistmycraft.mixin.invoker.GameRendererInvoker;

import java.util.*;

public class ClientChallengeState {
    public static ChallengeType active;
    public static int barTicks;
    public static int barMax;

    public static double oldFov;
    public static boolean oldInvertMouse;
    public static LanguageDefinition oldLanguage;
    public static Map<String, InputUtil.Key> oldKeybinds = new HashMap<>();

    public static boolean noJump;
    public static boolean invertedKeys;
    public static boolean invertedWorld;
    public static boolean offCenter;
    public static boolean stretched;

    private static final Set<ChallengeType> SHADER_CHALLENGES = Set.of(
            ChallengeType.RED_SCREEN,
            ChallengeType.DESATURATE,
            ChallengeType.INVERT_COLOR,
            ChallengeType.OVERSATURATE,
            ChallengeType.MOSAIC
    );

    public static int disabledKey = -1;
    public static final List<Integer> disabledKeys = new ArrayList<>();

    public static void start(ChallengeType type) {
        active = type;
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;

        if (type == ChallengeType.QUAKE_FOV) {
            oldFov = o.fov;
            o.fov = 140;
        }

        if (type == ChallengeType.UPSIDE_DOWN) {
            oldFov = o.fov;
            o.fov = -oldFov;
        }

        if (type == ChallengeType.INVERTED_MOUSE) {
            oldInvertMouse = o.invertYMouse;
            o.invertYMouse = true;
        }

        if (type == ChallengeType.NO_JUMP) noJump = true;
        if (type == ChallengeType.INVERTED_WORLD) invertedWorld = true;
        if (type == ChallengeType.OFF_CENTER) offCenter = true;
        if (type == ChallengeType.STRETCHED) stretched = true;

        if (type == ChallengeType.INVERTED_KEYS) {
            invertedKeys = true;
            oldKeybinds.clear();

            oldKeybinds.put("key.forward", ((KeyBindingAccessor)o.keyForward).getBoundKey());
            oldKeybinds.put("key.back", ((KeyBindingAccessor)o.keyBack).getBoundKey());
            oldKeybinds.put("key.left", ((KeyBindingAccessor)o.keyLeft).getBoundKey());
            oldKeybinds.put("key.right", ((KeyBindingAccessor)o.keyRight).getBoundKey());

            o.keyForward.setBoundKey(oldKeybinds.get("key.back"));
            o.keyBack.setBoundKey(oldKeybinds.get("key.forward"));
            o.keyLeft.setBoundKey(oldKeybinds.get("key.right"));
            o.keyRight.setBoundKey(oldKeybinds.get("key.left"));

            o.keyForward.setPressed(false);
            o.keyBack.setPressed(false);
            o.keyLeft.setPressed(false);
            o.keyRight.setPressed(false);

            KeyBinding.updateKeysByCode();
        }

        if (type == ChallengeType.RANDOM_LANGUAGE) {
            LanguageManager lm = mc.getLanguageManager();
            oldLanguage = lm.getLanguage();
            List<LanguageDefinition> list = new ArrayList<>(lm.getAllLanguages());
            lm.setLanguage(list.get(new Random().nextInt(list.size())));
            mc.reloadResources();
        }
    }

    public static void end() {
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;

        if (active == ChallengeType.QUAKE_FOV || active == ChallengeType.UPSIDE_DOWN) o.fov = oldFov;
        if (active == ChallengeType.INVERTED_MOUSE) o.invertYMouse = oldInvertMouse;
        if (active == ChallengeType.RANDOM_LANGUAGE && oldLanguage != null) {
            mc.getLanguageManager().setLanguage(oldLanguage);
            mc.reloadResources();
        }

        if (SHADER_CHALLENGES.contains(active)) {
            mc.gameRenderer.disableShader();
        }

        if (active == ChallengeType.INVERTED_KEYS) {
            if (!oldKeybinds.isEmpty()) {
                o.keyForward.setBoundKey(oldKeybinds.get("key.forward"));
                o.keyBack.setBoundKey(oldKeybinds.get("key.back"));
                o.keyLeft.setBoundKey(oldKeybinds.get("key.left"));
                o.keyRight.setBoundKey(oldKeybinds.get("key.right"));
                KeyBinding.updateKeysByCode();
            }
        }

        noJump = false;
        invertedKeys = false;
        invertedWorld = false;
        offCenter = false;
        stretched = false;
        disabledKeys.clear();
        oldKeybinds.clear();
        active = null;
    }

    private static Identifier getShaderId(ChallengeType type) {
        return switch (type) {
            case RED_SCREEN -> new Identifier("twistmycraft", "shaders/post/red.json");
            case DESATURATE -> new Identifier("twistmycraft", "shaders/post/desaturate.json");
            case INVERT_COLOR -> new Identifier("minecraft", "shaders/post/invert.json");
            case OVERSATURATE -> new Identifier("twistmycraft", "shaders/post/oversaturate.json");
            case MOSAIC -> new Identifier("twistmycraft", "shaders/post/mosaic.json");
            default -> null;
        };
    }

    public static void tick(MinecraftClient client) {
        if (active == null) return;

        if (SHADER_CHALLENGES.contains(active)) {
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

    public static void resetAll() {
        end();
        barTicks = 0;
        barMax = 0;
    }
}