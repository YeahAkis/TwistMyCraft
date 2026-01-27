package org.notionsmp.twistmycraft.stream;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.MessageType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.LiteralText;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public abstract class ChatCommandHandler extends Thread {
    protected static final boolean DEBUG = Boolean.getBoolean("twistmycraft.debug");

    protected final MinecraftServer server;

    private static final double JUMP_LAUNCH_DELAY = 120.0;
    private static final double DIAMOND_DELAY = 60.0;
    private static final double EXPLODE_DELAY = 300.0;

    private final Map<CooldownType, Long> cooldowns = new EnumMap<>(CooldownType.class);

    protected ChatCommandHandler(MinecraftServer server) {
        this.server = server;
        setDaemon(true);
        long now = System.currentTimeMillis();
        for (CooldownType type : CooldownType.values()) {
            cooldowns.put(type, now);
        }
    }

    protected void handleMessage(String msg) {
        String command = msg.toLowerCase();

        server.execute(() -> {
            long now = System.currentTimeMillis();

            CooldownType type = switch (command) {
                case "jump", "launch" -> CooldownType.JUMP_LAUNCH;
                case "diamond" -> CooldownType.DIAMOND;
                case "explode" -> CooldownType.EXPLODE;
                default -> null;
            };

            if (type != null) {
                double delay = type.delaySeconds;
                long last = cooldowns.get(type);
                double remaining = delay - ((now - last) / 1000.0);

                if (remaining > 0) {
                    if (DEBUG) {
                        server.getPlayerManager().broadcastChatMessage(
                                new LiteralText("[Stream Chat] " + command + " (" + String.format("%.1f", remaining) + "s left)"),
                                MessageType.CHAT,
                                UUID.randomUUID()
                        );
                    }
                    return;
                }

                cooldowns.put(type, now);
            }

            if (DEBUG) {
                server.getPlayerManager().broadcastChatMessage(
                        new LiteralText("[Stream Chat] " + command),
                        MessageType.CHAT,
                        UUID.randomUUID()
                );
            }

            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                switch (command) {
                    case "gold" -> p.giveItemStack(
                            new ItemStack(Items.GOLD_INGOT).setCustomName(new LiteralText("Gift from Chat"))
                    );
                    case "tax" -> {
                        for (int i = 0; i < p.inventory.size(); i++) {
                            ItemStack stack = p.inventory.getStack(i);
                            if (stack.getItem() == Items.GOLD_INGOT && stack.getCount() > 0) {
                                stack.decrement(1);
                                break;
                            }
                        }
                    }
                    case "hurt" -> {
                        if (p.getHealth() - 1 >= 2) {
                            p.damage(DamageSource.GENERIC, 1);
                        }
                    }
                    case "heal" -> {
                        if (p.getHealth() < p.getMaxHealth()) {
                            p.heal(1);
                        }
                    }
                    case "jump" -> {
                        p.addVelocity(0, 1.0, 0);
                        p.velocityModified = true;
                    }
                    case "launch" -> {
                        p.addVelocity(0, 5.0, 0);
                        p.velocityModified = true;
                    }
                    case "diamond" -> p.giveItemStack(
                            new ItemStack(Items.DIAMOND).setCustomName(new LiteralText("Gift from Chat"))
                    );
                    case "cobble", "cobblestone" -> p.giveItemStack(
                            new ItemStack(Items.COBBLESTONE, 64).setCustomName(new LiteralText("Gift from Chat"))
                    );
                    case "enderpearl" -> p.giveItemStack(
                            new ItemStack(Items.ENDER_PEARL).setCustomName(new LiteralText("Gift from Chat"))
                    );
                    case "xp" -> p.addExperience(50);
                    case "explode" -> {
                        CreeperEntity creeper = EntityType.CREEPER.create(p.getEntityWorld());
                        if (creeper == null) return;

                        creeper.refreshPositionAndAngles(
                                p.getX(),
                                p.getY(),
                                p.getZ(),
                                0.0F,
                                0.0F
                        );

                        creeper.setIgnited();

                        CompoundTag tag = new CompoundTag();
                        creeper.writeCustomDataToTag(tag);
                        tag.putByte("ExplosionRadius", (byte) 1);
                        tag.putInt("Fuse", 1);
                        creeper.readCustomDataFromTag(tag);

                        p.getEntityWorld().spawnEntity(creeper);
                    }
                    case "randomtp" -> p.teleport(
                            p.getX() + (Math.random() * 20 - 10),
                            p.getY(),
                            p.getZ() + (Math.random() * 20 - 10)
                    );
                }
            }
        });
    }

    private enum CooldownType {
        JUMP_LAUNCH(JUMP_LAUNCH_DELAY),
        DIAMOND(DIAMOND_DELAY),
        EXPLODE(EXPLODE_DELAY);

        final double delaySeconds;

        CooldownType(double delaySeconds) {
            this.delaySeconds = delaySeconds;
        }
    }
}
