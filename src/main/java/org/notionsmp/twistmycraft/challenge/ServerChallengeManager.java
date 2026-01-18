package org.notionsmp.twistmycraft.challenge;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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
import org.apache.logging.log4j.core.jmx.Server;
import org.notionsmp.twistmycraft.TwistMyCraft;
import org.notionsmp.twistmycraft.network.ModPackets;

import java.util.*;

public class ServerChallengeManager {
    private static final Random RANDOM = new Random();
    private static final Map<MinecraftServer, TimerState> SERVER_TIMERS = new HashMap<>();
    private static ChallengeType active;
    private static ChallengeType last;
    private static UUID slowUUID = UUID.fromString("f35991f1-dc56-445f-97ab-1bce60d74faa");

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
            case SLOW -> player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).addTemporaryModifier(new EntityAttributeModifier(slowUUID, "slow", -0.08, EntityAttributeModifier.Operation.ADDITION));
            case MIDAS_TOUCH -> MidasTouchManager.applyMidasTouch(player);
        }
    }

    private static void barter(ServerPlayerEntity player, int amount) {
        ServerWorld world = player.getServerWorld();
        LootTable lootTable = world.getServer()
                .getLootManager()
                .getTable(LootTables.PIGLIN_BARTERING_GAMEPLAY);

        for (int i = 0; i < amount; i++) {
            List<ItemStack> loot = lootTable.generateLoot(
                    new LootContext.Builder(world)
                            .parameter(LootContextParameters.THIS_ENTITY, player)
                            .random(world.random)
                            .build(LootContextTypes.BARTER)
            );

            for (ItemStack stack : loot) {
                player.dropItem(stack, true, false);
            }
        }
    }



    private static <T extends MobEntity> void spawnHostileEntities(ServerPlayerEntity player, EntityType<T> entityType, int count) {
        BlockPos pos = player.getBlockPos();
        World world = player.world;

        for (int i = 0; i < count; i++) {
            T entity = entityType.create(world);
            entity.refreshPositionAndAngles(pos, 0, 0);

            if (entity instanceof Angerable angerable) {
                angerable.setAngryAt(player.getUuid());
                angerable.setAngerTime(Integer.MAX_VALUE);
            }

            if (entity instanceof HostileEntity hostile) {
                hostile.setTarget(player);
            }

            world.spawnEntity(entity);
        }
    }

    private static <T extends MobEntity, P extends MobEntity> void spawnJockey(
            ServerPlayerEntity player,
            EntityType<T> entityType,
            EntityType<P> passengerType,
            int amount,
            boolean baby
    ) {
        BlockPos pos = player.getBlockPos();
        World world = player.world;

        for (int i = 0; i < amount; i++) {
            T mount = entityType.create(world);
            mount.refreshPositionAndAngles(pos, 0, 0);

            P passenger = passengerType.create(world);
            passenger.refreshPositionAndAngles(pos, 0, 0);

            if (mount instanceof Angerable angerableMount) {
                angerableMount.setAngryAt(player.getUuid());
                angerableMount.setAngerTime(Integer.MAX_VALUE);
            }

            if (passenger instanceof Angerable angerablePassenger) {
                angerablePassenger.setAngryAt(player.getUuid());
                angerablePassenger.setAngerTime(Integer.MAX_VALUE);
            }

            if (mount instanceof HostileEntity hostileMount) {
                hostileMount.setTarget(player);
            }

            if (passenger instanceof HostileEntity hostilePassenger) {
                hostilePassenger.setTarget(player);
            }

            if (baby) passenger.setBaby(true);

            StatusEffectInstance fireResistance = new StatusEffectInstance(
                    StatusEffects.FIRE_RESISTANCE,
                    Integer.MAX_VALUE,
                    0,
                    false,
                    false,
                    false
            );

            mount.addStatusEffect(fireResistance);
            passenger.addStatusEffect(fireResistance);

            world.spawnEntity(mount);
            world.spawnEntity(passenger);

            passenger.startRiding(mount);
        }
    }

    private static void revertServer(ServerPlayerEntity player, ChallengeType type) {
        if (type == ChallengeType.FOUR_HEARTS) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(20.0);
        }
        if (type == ChallengeType.SLOW) {
            player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).removeModifier(slowUUID);
        }
    }
}