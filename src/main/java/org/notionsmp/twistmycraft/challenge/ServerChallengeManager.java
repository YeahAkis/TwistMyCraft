package org.notionsmp.twistmycraft.challenge;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.notionsmp.twistmycraft.TwistMyCraft;
import org.notionsmp.twistmycraft.network.payload.ChallengeSyncPayload;
import org.notionsmp.twistmycraft.stream.StreamerManager;

import java.util.*;

public final class ServerChallengeManager {
    private static final Random RANDOM = new Random();
    private static final Map<Long, ChallengeInstance> ACTIVE = new LinkedHashMap<>();
    private static final Runtime RUNTIME = new Runtime();
    private static boolean running;
    private static boolean paused;
    private static int intervalProgress;
    private static long nextToken = 1L;
    private static String lastRandomId;

    private ServerChallengeManager() {
    }

    public static void init() {
        ChallengeRegistry.init();
        ServerTickEvents.START_SERVER_TICK.register(ServerChallengeManager::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(ServerChallengeManager::stop);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                CommandManager.literal("tmc")
                        .then(CommandManager.literal("start").executes(context -> {
                            start(context.getSource().getServer());
                            context.getSource().sendFeedback(() -> Text.literal("Challenge timer started."), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("stop").executes(context -> {
                            stop(context.getSource().getServer());
                            context.getSource().sendFeedback(() -> Text.literal("Challenge timer stopped."), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("pause").executes(context -> {
                            pause(context.getSource().getServer());
                            context.getSource().sendFeedback(() -> Text.literal("Challenge timer paused."), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("resume").executes(context -> {
                            resume(context.getSource().getServer());
                            context.getSource().sendFeedback(() -> Text.literal("Challenge timer resumed."), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("reloadstreamercfg")
                                .requires(source -> source.hasPermissionLevel(2))
                                .executes(context -> {
                                    StreamerManager.reload(context.getSource().getServer());
                                    context.getSource().sendFeedback(() -> Text.literal("Streamer config reloaded."), false);
                                    return 1;
                                }))
                        .then(CommandManager.literal("challenge")
                                .then(CommandManager.argument("challenge_id", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            for (String id : ChallengeRegistry.ids()) {
                                                builder.suggest(id);
                                            }
                                            builder.suggest("random");
                                            return builder.buildFuture();
                                        })
                                        .executes(context -> {
                                            String id = StringArgumentType.getString(context, "challenge_id");
                                            Challenge challenge = "random".equalsIgnoreCase(id)
                                                    ? ChallengeRegistry.random(RANDOM, activeIds(), lastRandomId)
                                                    : ChallengeRegistry.get(id);
                                            if (challenge == null) {
                                                context.getSource().sendError(Text.literal("Unknown challenge: " + id));
                                                return 0;
                                            }
                                            activate(context.getSource().getServer(), challenge);
                                            context.getSource().sendFeedback(() -> Text.literal("Challenge triggered: " + challenge.getName()), false);
                                            return 1;
                                        })))
        ));
    }

    public static boolean isChallengeActive(String challengeId) {
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getId().equals(challengeId)) {
                return true;
            }
        }
        return false;
    }

    private static void tick(MinecraftServer server) {
        RUNTIME.server = server;
        if (running && !paused) {
            int intervalTicks = getIntervalTicks(server);
            intervalProgress++;
            if (intervalProgress >= intervalTicks) {
                intervalProgress = 0;
                Challenge challenge = ChallengeRegistry.random(RANDOM, activeIds(), lastRandomId);
                if (challenge != null) {
                    activate(server, challenge);
                }
            }
        }

        if (!ACTIVE.isEmpty()) {
            List<Long> expired = new ArrayList<>();
            for (ChallengeInstance instance : ACTIVE.values()) {
                if (instance.getChallenge().getMode() == ChallengeMode.SERVER) {
                    instance.getChallenge().onServerTick(RUNTIME, instance);
                }
                if (!paused) {
                    instance.setRemainingTicks(instance.getRemainingTicks() - 1);
                }
                if (instance.getRemainingTicks() <= 0) {
                    expired.add(instance.getToken());
                }
            }
            for (Long token : expired) {
                stopInstance(token);
            }
        }

        sync(server);
    }

    private static void start(MinecraftServer server) {
        running = true;
        paused = false;
        sync(server);
    }

    private static void pause(MinecraftServer server) {
        paused = true;
        sync(server);
    }

    private static void resume(MinecraftServer server) {
        running = true;
        paused = false;
        sync(server);
    }

    private static void stop(MinecraftServer server) {
        running = false;
        paused = false;
        intervalProgress = 0;
        List<Long> tokens = new ArrayList<>(ACTIVE.keySet());
        for (Long token : tokens) {
            stopInstance(token);
        }
        if (server != null) {
            sync(server);
        }
    }

    private static void activate(MinecraftServer server, Challenge challenge) {
        RUNTIME.server = server;
        intervalProgress = 0;
        lastRandomId = challenge.getId();
        List<Long> duplicates = new ArrayList<>();
        for (ChallengeInstance instance : ACTIVE.values()) {
            if (instance.getChallenge().getId().equals(challenge.getId())) {
                duplicates.add(instance.getToken());
            }
        }
        for (Long token : duplicates) {
            stopInstance(token);
        }
        int durationTicks = challenge.getTiming() == ChallengeTiming.TIMED ? challenge.getDurationTicks() : 1;
        ChallengeInstance instance = new ChallengeInstance(nextToken++, challenge, durationTicks, durationTicks);
        ACTIVE.put(instance.getToken(), instance);
        if (challenge.getMode() == ChallengeMode.SERVER) {
            challenge.onServerStart(RUNTIME, instance);
        }
        sync(server);
    }

    private static void stopInstance(long token) {
        ChallengeInstance instance = ACTIVE.remove(token);
        if (instance == null) {
            return;
        }
        if (instance.getChallenge().getMode() == ChallengeMode.SERVER && RUNTIME.server != null) {
            instance.getChallenge().onServerStop(RUNTIME, instance);
        }
    }

    private static int getIntervalTicks(MinecraftServer server) {
        return Math.max(20, server.getGameRules().get(TwistMyCraft.CHALLENGE_INTERVAL).get() * 20);
    }

    private static int getIntervalRemaining(MinecraftServer server) {
        return Math.max(0, getIntervalTicks(server) - intervalProgress);
    }

    private static Set<String> activeIds() {
        Set<String> ids = new LinkedHashSet<>();
        for (ChallengeInstance instance : ACTIVE.values()) {
            ids.add(instance.getChallenge().getId());
        }
        return ids;
    }

    private static void sync(MinecraftServer server) {
        if (server == null) {
            return;
        }
        List<ChallengeSyncPayload.Entry> entries = new ArrayList<>(ACTIVE.size());
        for (ChallengeInstance instance : ACTIVE.values()) {
            entries.add(new ChallengeSyncPayload.Entry(
                    instance.getToken(),
                    instance.getChallenge().getId(),
                    instance.getTotalTicks(),
                    instance.getRemainingTicks()
            ));
        }
        ChallengeSyncPayload payload = new ChallengeSyncPayload(
                running,
                paused,
                getIntervalTicks(server),
                getIntervalRemaining(server),
                entries
        );
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private static final class Runtime implements ChallengeServerContext {
        private MinecraftServer server;

        @Override
        public MinecraftServer getServer() {
            return server;
        }

        @Override
        public Collection<ServerPlayerEntity> getPlayers() {
            return server == null ? List.of() : server.getPlayerManager().getPlayerList();
        }

        @Override
        public Random getRandom() {
            return RANDOM;
        }

        @Override
        public boolean hasActiveChallenge(String challengeId) {
            return isChallengeActive(challengeId);
        }
    }
}
