package org.notionsmp.twistmycraft.stream;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.notionsmp.twistmycraft.util.StoppableThread;

import java.util.EnumMap;
import java.util.Map;

public abstract class ChatCommandHandler extends StoppableThread {
    protected static final boolean DEBUG = Boolean.getBoolean("twistmycraft.debug");
    private static final double JUMP_LAUNCH_DELAY = 120.0;
    private static final double DIAMOND_DELAY = 60.0;
    private static final double EXPLODE_DELAY = 300.0;
    protected final MinecraftServer server;
    private final Map<CooldownType, Long> cooldowns = new EnumMap<>(CooldownType.class);

    protected ChatCommandHandler(MinecraftServer server) {
        super("TwistMyCraft-ChatCommands");
        this.server = server;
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
                        server.getPlayerManager().broadcast(Text.literal("[Stream Chat] " + command + " (" + String.format("%.1f", remaining) + "s left)"), false);
                    }
                    return;
                }

                cooldowns.put(type, now);
            }

            if (DEBUG) {
                server.getPlayerManager().broadcast(Text.literal("[Stream Chat] " + command), false);
            }

            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                switch (command) {
                    case "gold" -> {
                        ItemStack stack = new ItemStack(Items.GOLD_INGOT);
                        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Gift from Chat"));
                        p.giveItemStack(stack);
                    }
                    case "tax" -> {
                        var inv = p.getInventory();
                        for (int i = 0; i < inv.size(); i++) {
                            ItemStack stack = inv.getStack(i);
                            if (stack.getItem() == Items.GOLD_INGOT && stack.getCount() > 0) {
                                stack.decrement(1);
                                break;
                            }
                        }
                    }
                    case "hurt" -> {
                        if (p.getHealth() - 1 >= 2) {
                            p.damage(p.getWorld(), p.getDamageSources().generic(), 1.0F);
                        }
                    }
                    case "heal" -> {
                        if (p.getHealth() < p.getMaxHealth()) {
                            p.heal(1);
                        }
                    }
                    case "jump" -> {
                        p.addVelocity(0, 1.0, 0);
                    }
                    case "launch" -> {
                        p.addVelocity(0, 5.0, 0);
                    }
                    case "diamond" -> {
                        ItemStack stack = new ItemStack(Items.DIAMOND);
                        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Gift from Chat"));
                        p.giveItemStack(stack);
                    }
                    case "cobble", "cobblestone" -> {
                        ItemStack stack = new ItemStack(Items.COBBLESTONE, 64);
                        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Gift from Chat"));
                        p.giveItemStack(stack);
                    }
                    case "enderpearl" -> {
                        ItemStack stack = new ItemStack(Items.ENDER_PEARL);
                        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Gift from Chat"));
                        p.giveItemStack(stack);
                    }
                    case "xp" -> p.addExperience(50);
                    case "explode" -> {
                        CreeperEntity creeper = EntityType.CREEPER.create(p.getWorld(), SpawnReason.TRIGGERED);
                        if (creeper == null) return;

                        creeper.refreshPositionAndAngles(
                                p.getX(),
                                p.getY(),
                                p.getZ(),
                                0.0F,
                                0.0F
                        );

                        creeper.ignite();
                        creeper.setFuseSpeed(1);

                        p.getWorld().spawnEntity(creeper);
                    }
                    case "randomtp" -> p.requestTeleport(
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
