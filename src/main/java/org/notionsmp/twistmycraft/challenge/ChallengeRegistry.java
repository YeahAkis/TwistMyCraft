package org.notionsmp.twistmycraft.challenge;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ChallengeRegistry {
    private static final Map<String, Challenge> CHALLENGES = new LinkedHashMap<>();
    private static boolean initialized;
    private static final String ROOT_PACKAGE = "org.notionsmp.twistmycraft.challenge";
    private static final String ROOT_PATH = ROOT_PACKAGE.replace('.', '/');

    private ChallengeRegistry() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        for (Class<? extends Challenge> type : discoverChallenges()) {
            register(instantiate(type));
        }
    }

    public static Challenge get(String id) {
        return CHALLENGES.get(id);
    }

    public static Collection<Challenge> all() {
        return CHALLENGES.values();
    }

    public static List<String> ids() {
        return new ArrayList<>(CHALLENGES.keySet());
    }

    public static Challenge random(Random random, Collection<String> excludedIds, String lastId) {
        List<Challenge> choices = new ArrayList<>();
        for (Challenge challenge : CHALLENGES.values()) {
            if (excludedIds.contains(challenge.getId())) {
                continue;
            }
            choices.add(challenge);
        }
        if (choices.isEmpty()) {
            return null;
        }
        if (lastId != null && choices.size() > 1) {
            choices.removeIf(challenge -> challenge.getId().equals(lastId));
        }
        return choices.get(random.nextInt(choices.size()));
    }

    private static void register(Challenge challenge) {
        CHALLENGES.put(challenge.getId(), challenge);
    }

    private static Challenge instantiate(Class<? extends Challenge> type) {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to instantiate challenge " + type.getName(), e);
        }
    }

    private static List<Class<? extends Challenge>> discoverChallenges() {
        try {
            Path source = Path.of(ChallengeRegistry.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isDirectory(source)) {
                return discoverFromDirectory(source.resolve(ROOT_PATH));
            }
            if (Files.isRegularFile(source)) {
                return discoverFromArchive(source);
            }
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Failed to scan challenge classes", e);
        }
        throw new IllegalStateException("Unsupported challenge class source");
    }

    private static List<Class<? extends Challenge>> discoverFromDirectory(Path root) throws IOException {
        if (!Files.exists(root)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.walk(root)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(root::relativize)
                    .map(Path::toString)
                    .map(name -> name.replace('\\', '/'))
                    .filter(name -> name.endsWith(".class"))
                    .filter(name -> !name.contains("$"))
                    .map(name -> ROOT_PACKAGE + "." + name.substring(0, name.length() - 6).replace('/', '.'))
                    .map(ChallengeRegistry::loadChallengeClass)
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(Class::getName))
                    .collect(Collectors.toList());
        }
    }

    private static List<Class<? extends Challenge>> discoverFromArchive(Path archive) throws IOException {
        try (FileSystem fileSystem = FileSystems.newFileSystem(archive, new HashMap<>())) {
            Path root = fileSystem.getPath("/" + ROOT_PATH);
            return discoverFromDirectory(root);
        }
    }

    @SuppressWarnings("unchecked")
    private static Class<? extends Challenge> loadChallengeClass(String className) {
        try {
            Class<?> type = Class.forName(className);
            if (!Challenge.class.isAssignableFrom(type)) {
                return null;
            }
            if (!type.isAnnotationPresent(ChallengeDefinition.class)) {
                return null;
            }
            if (Modifier.isAbstract(type.getModifiers())) {
                return null;
            }
            return (Class<? extends Challenge>) type;
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load challenge class " + className, e);
        }
    }
}
