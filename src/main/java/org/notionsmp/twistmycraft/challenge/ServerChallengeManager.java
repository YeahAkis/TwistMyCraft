package org.notionsmp.twistmycraft.challenge;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.notionsmp.twistmycraft.TwistMyCraft;
import org.notionsmp.twistmycraft.network.ModPackets;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class ServerChallengeManager {
    private static final Random RANDOM = new Random();
    private static final Map<MinecraftServer, TimerState> SERVER_TIMERS = new HashMap<>();
    private static ChallengeType active;
    private static ChallengeType last;

    public static final Map<String, String> playerKeybinds = new HashMap<>();

    private static class TimerState {
        int ticks;
        int maxTicks;
    }

    public static void init() {
        ServerTickEvents.START_SERVER_TICK.register(ServerChallengeManager::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (active != null) {
                end(server);
                active = null;
            }
            SERVER_TIMERS.clear();
            playerKeybinds.clear();
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> {
            dispatcher.register(
                    CommandManager.literal("tmc")
                            .then(CommandManager.argument("challenge", StringArgumentType.word())
                                    .suggests((context, builder) -> {
                                        for (ChallengeType type : ChallengeType.values()) {
                                            builder.suggest(type.name().toLowerCase());
                                        }
                                        builder.suggest("random");
                                        return builder.buildFuture();
                                    })
                                    .executes(ctx -> {
                                        String name = StringArgumentType.getString(ctx, "challenge");
                                        ChallengeType type;
                                        if (Objects.equals(name, "random")) {
                                            type = ChallengeType.random(RANDOM);
                                        } else {
                                            try {
                                                type = ChallengeType.valueOf(name.toUpperCase());
                                            } catch (Exception e) {
                                                ctx.getSource().sendFeedback(new LiteralText("Invalid challenge"), false);
                                                return 0;
                                            }
                                        }
                                        MinecraftServer server = ctx.getSource().getMinecraftServer();
                                        resetChallenge(server, type);
                                        ctx.getSource().sendFeedback(new LiteralText("Challenge set to " + type.name()), false);
                                        return 1;
                                    })
                            )
            );
        });
    }

    private static void tick(MinecraftServer server) {
        TimerState timer = SERVER_TIMERS.computeIfAbsent(server, k -> new TimerState());
        timer.maxTicks = server.getGameRules().get(TwistMyCraft.CHALLENGE_INTERVAL).get() * 20 * 60;

        timer.ticks++;
        syncBar(server, timer);

        if (timer.ticks < timer.maxTicks) return;

        timer.ticks = 0;

        if (active != null) {
            end(server);
        }

        start(server);
    }


    private static void syncBar(MinecraftServer server, TimerState timer) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeInt(timer.ticks);
        buf.writeInt(timer.maxTicks);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, ModPackets.BAR, buf);
        }
    }

    private static void start(MinecraftServer server) {
        TimerState timer = SERVER_TIMERS.get(server);

        ChallengeType next;
        do {
            next = ChallengeType.random(RANDOM);
        } while (next == last);

        last = next;
        active = next;

        if (active == ChallengeType.RANDOM_DROPS)
            ServerChallengeState.randomDrops = true;

        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeEnumConstant(active);

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            applyServer(player, active);
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, ModPackets.START, buf);
        }
    }


    private static void end(MinecraftServer server) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            revertServer(player, active);
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, ModPackets.END, buf);
        }

        if (active == ChallengeType.RANDOM_DROPS) ServerChallengeState.randomDrops = false;
        active = null;
    }

    public static void resetChallenge(MinecraftServer server, ChallengeType type) {
        TimerState timer = SERVER_TIMERS.computeIfAbsent(server, k -> new TimerState());
        timer.ticks = 0;
        end(server);
        active = type;
        if (active == ChallengeType.RANDOM_DROPS) ServerChallengeState.randomDrops = true;
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeEnumConstant(active);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            applyServer(player, active);
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, ModPackets.START, buf);
        }
    }

    private static void applyServer(ServerPlayerEntity player, ChallengeType type) {
        if (type == ChallengeType.ANGRY_BEES) {
            BlockPos pos = player.getBlockPos();
            World world = player.world;

            for (int i = 0; i < 50; i++) {
                BeeEntity bee = EntityType.BEE.create(world);
                bee.refreshPositionAndAngles(pos, 0, 0);

                bee.setAngryAt(player.getUuid());
                bee.setAngerTime(Integer.MAX_VALUE);
                bee.setTarget(player);

                world.spawnEntity(bee);
            }
        }

        if (type == ChallengeType.FOUR_HEARTS) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
            player.setHealth(8.0F);
        }
    }

    private static void revertServer(ServerPlayerEntity player, ChallengeType type) {
        if (type == ChallengeType.FOUR_HEARTS) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
        }
    }
}