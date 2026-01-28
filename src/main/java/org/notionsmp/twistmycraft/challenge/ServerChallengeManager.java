package org.notionsmp.twistmycraft.challenge;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.notionsmp.twistmycraft.TwistMyCraft;
import org.notionsmp.twistmycraft.network.ModPackets;

import java.util.*;

public class ServerChallengeManager {
    private static final Random RANDOM = new Random();
    private static final Map<MinecraftServer, TimerState> TIMERS = new HashMap<>();

    private static ChallengeType active;
    private static ChallengeType last;

    private static boolean running;
    private static boolean paused;

    private static final UUID slowUUID = UUID.fromString("f35991f1-dc56-445f-97ab-1bce60d74faa");

    private static class TimerState {
        int ticks;
        int maxTicks;
    }

    public static void init() {
        ServerTickEvents.START_SERVER_TICK.register(ServerChallengeManager::tick);

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            stop(server);
            TIMERS.clear();
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> {
            dispatcher.register(
                    CommandManager.literal("tmc")
                            .then(CommandManager.literal("start")
                                    .executes(ctx -> {
                                        start(ctx.getSource().getMinecraftServer());
                                        ctx.getSource().sendFeedback(new LiteralText("Challenge timer started."), false);
                                        return 1;
                                    })
                            )
                            .then(CommandManager.literal("pause")
                                    .executes(ctx -> {
                                        pause();
                                        ctx.getSource().sendFeedback(new LiteralText("Challenge timer paused."), false);
                                        return 1;
                                    })
                            )
                            .then(CommandManager.literal("stop")
                                    .executes(ctx -> {
                                        stop(ctx.getSource().getMinecraftServer());
                                        ctx.getSource().sendFeedback(new LiteralText("Challenge timer stopped."), false);
                                        return 1;
                                    })
                            )
                            .then(CommandManager.literal("challenge")
                                    .then(CommandManager.argument("challenge", StringArgumentType.word())
                                            .suggests((context, builder) -> {
                                                for (ChallengeType t : ChallengeType.values())
                                                    builder.suggest(t.name().toLowerCase());
                                                builder.suggest("random");
                                                return builder.buildFuture();
                                            })
                                            .executes(ctx -> {
                                                String name = StringArgumentType.getString(ctx, "challenge");
                                                ChallengeType type;

                                                if (name.equalsIgnoreCase("random")) {
                                                    type = ChallengeType.random(RANDOM);
                                                } else {
                                                    try {
                                                        type = ChallengeType.valueOf(name.toUpperCase());
                                                    } catch (IllegalArgumentException e) {
                                                        ctx.getSource().sendError(new LiteralText("Unknown challenge: " + name));
                                                        return 0;
                                                    }
                                                }

                                                resetChallenge(ctx.getSource().getMinecraftServer(), type);
                                                ctx.getSource().sendFeedback(new LiteralText("Challenge set to " + type.name()), false);
                                                return 1;
                                            })
                                    )
                            )
            );
        });
    }

    private static void tick(MinecraftServer server) {
        if (!running || paused) return;

        TimerState t = TIMERS.computeIfAbsent(server, s -> new TimerState());
        t.maxTicks = server.getGameRules().get(TwistMyCraft.CHALLENGE_INTERVAL).get() * 20;
        t.ticks++;

        syncBar(server, t);

        if (t.ticks < t.maxTicks) return;

        t.ticks = 0;

        if (active != null) end(server);
        startNext(server);
    }

    private static void start(MinecraftServer server) {
        if (!running) {
            running = true;
            paused = false;
            TIMERS.computeIfAbsent(server, s -> new TimerState()).ticks = 0;
            return;
        }
        if (paused) paused = false;
    }

    private static void pause() {
        paused = true;
    }

    private static void stop(MinecraftServer server) {
        running = false;
        paused = false;

        if (active != null) end(server);

        TimerState t = TIMERS.computeIfAbsent(server, s -> new TimerState());
        t.ticks = 0;
        t.maxTicks = 0;

        resetBar(server);
    }

    private static void startNext(MinecraftServer server) {
        ChallengeType next;
        do next = ChallengeType.random(RANDOM);
        while (next == last);

        last = next;
        active = next;

        if (active == ChallengeType.RANDOM_DROPS)
            ServerChallengeState.randomDrops = true;

        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeEnumConstant(active);

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            applyServer(p, active);
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(p, ModPackets.START, buf);
        }
    }

    public static void resetChallenge(MinecraftServer server, ChallengeType type) {
        TimerState t = TIMERS.computeIfAbsent(server, s -> new TimerState());
        t.ticks = 0;

        if (active != null) end(server);

        active = type;
        if (active == ChallengeType.RANDOM_DROPS)
            ServerChallengeState.randomDrops = true;

        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeEnumConstant(active);

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            applyServer(p, active);
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(p, ModPackets.START, buf);
        }
    }

    private static void end(MinecraftServer server) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            revertServer(p, active);
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(p, ModPackets.END, buf);
        }

        if (active == ChallengeType.RANDOM_DROPS)
            ServerChallengeState.randomDrops = false;

        active = null;
    }

    private static void syncBar(MinecraftServer server, TimerState t) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeInt(t.ticks);
        buf.writeInt(t.maxTicks);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList())
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(p, ModPackets.BAR, buf);
    }

    private static void resetBar(MinecraftServer server) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeInt(0);
        buf.writeInt(0);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList())
            ServerSidePacketRegistry.INSTANCE.sendToPlayer(p, ModPackets.BAR, buf);
    }

    private static void applyServer(ServerPlayerEntity player, ChallengeType type) {
        switch (type) {
            case ANGRY_BEES -> spawnHostileEntities(player, EntityType.BEE, 25);
            case ANGRY_WOLVES -> spawnHostileEntities(player, EntityType.WOLF, 10);
            case GOLEMS -> spawnHostileEntities(player, EntityType.IRON_GOLEM, 2);
            case CHICKEN_JOCKEY -> spawnJockey(player, EntityType.CHICKEN, EntityType.ZOMBIE, 1, true);
            case SPIDER_JOCKEY -> spawnJockey(player, EntityType.SPIDER, EntityType.SKELETON, 1, false);
            case FOUR_HEARTS -> {
                player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
                player.setHealth(8.0F);
            }
            case BARTER -> barter(player, 5);
            case SLOW -> player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)
                    .addTemporaryModifier(new EntityAttributeModifier(
                            slowUUID, "slow", -0.08, EntityAttributeModifier.Operation.ADDITION));
            case MIDAS_TOUCH -> MidasTouchManager.applyMidasTouch(player);
            case NETHER -> NetherWorldManager.apply(player);
        }
    }

    private static void revertServer(ServerPlayerEntity player, ChallengeType type) {
        if (type == ChallengeType.FOUR_HEARTS)
            player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
        if (type == ChallengeType.SLOW)
            player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).removeModifier(slowUUID);
    }

    private static void barter(ServerPlayerEntity player, int amount) {
        ServerWorld world = player.getServerWorld();
        LootTable table = world.getServer().getLootManager().getTable(LootTables.PIGLIN_BARTERING_GAMEPLAY);

        for (int i = 0; i < amount; i++) {
            List<ItemStack> loot = table.generateLoot(
                    new LootContext.Builder(world)
                            .parameter(LootContextParameters.THIS_ENTITY, player)
                            .random(world.random)
                            .build(LootContextTypes.BARTER)
            );
            for (ItemStack stack : loot)
                player.dropItem(stack, true, false);
        }
    }

    private static <T extends MobEntity> void spawnHostileEntities(ServerPlayerEntity player, EntityType<T> type, int count) {
        BlockPos pos = player.getBlockPos();
        World world = player.world;

        for (int i = 0; i < count; i++) {
            T e = type.create(world);
            e.refreshPositionAndAngles(pos, 0, 0);

            if (e instanceof Angerable a) {
                a.setAngryAt(player.getUuid());
                a.setAngerTime(Integer.MAX_VALUE);
            }
            if (e instanceof HostileEntity h)
                h.setTarget(player);

            world.spawnEntity(e);
        }
    }

    private static <T extends MobEntity, P extends MobEntity> void spawnJockey(
            ServerPlayerEntity player,
            EntityType<T> mountType,
            EntityType<P> riderType,
            int amount,
            boolean baby
    ) {
        BlockPos pos = player.getBlockPos();
        World world = player.world;

        for (int i = 0; i < amount; i++) {
            T mount = mountType.create(world);
            P rider = riderType.create(world);

            mount.refreshPositionAndAngles(pos, 0, 0);
            rider.refreshPositionAndAngles(pos, 0, 0);

            if (mount instanceof Angerable a) {
                a.setAngryAt(player.getUuid());
                a.setAngerTime(Integer.MAX_VALUE);
            }
            if (rider instanceof Angerable a) {
                a.setAngryAt(player.getUuid());
                a.setAngerTime(Integer.MAX_VALUE);
            }
            if (mount instanceof HostileEntity h)
                h.setTarget(player);
            if (rider instanceof HostileEntity h)
                h.setTarget(player);

            if (baby) rider.setBaby(true);

            StatusEffectInstance fireRes = new StatusEffectInstance(
                    StatusEffects.FIRE_RESISTANCE,
                    Integer.MAX_VALUE,
                    0,
                    false,
                    false,
                    false
            );

            mount.addStatusEffect(fireRes);
            rider.addStatusEffect(fireRes);

            world.spawnEntity(mount);
            world.spawnEntity(rider);
            rider.startRiding(mount);
        }
    }
}
