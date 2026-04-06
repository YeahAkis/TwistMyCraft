package org.notionsmp.twistmycraft.challenge.framework;

import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.notionsmp.twistmycraft.challenge.Challenge;
import org.notionsmp.twistmycraft.challenge.ChallengeInstance;
import org.notionsmp.twistmycraft.challenge.ChallengeServerContext;

import java.util.List;

public abstract class SpawnChallenge extends Challenge {
    protected abstract void spawn(ServerPlayerEntity player);

    @Override
    public final void onServerStart(ChallengeServerContext context, ChallengeInstance instance) {
        for (ServerPlayerEntity player : context.getPlayers()) {
            spawn(player);
        }
    }

    protected final <T extends MobEntity> void spawnHostileEntities(ServerPlayerEntity player, EntityType<T> type, int count) {
        BlockPos pos = player.getBlockPos();
        World world = player.world;
        for (int i = 0; i < count; i++) {
            T entity = type.create(world);
            if (entity == null) {
                continue;
            }
            entity.refreshPositionAndAngles(pos, 0, 0);
            if (entity instanceof Angerable angerable) {
                angerable.setAngryAt(player.getUuid());
                angerable.setAngerTime(Integer.MAX_VALUE);
            }
            if (entity instanceof HostileEntity hostileEntity) {
                hostileEntity.setTarget(player);
            }
            world.spawnEntity(entity);
        }
    }

    protected final <T extends MobEntity, P extends MobEntity> void spawnJockey(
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
            if (mount == null || rider == null) {
                continue;
            }
            mount.refreshPositionAndAngles(pos, 0, 0);
            rider.refreshPositionAndAngles(pos, 0, 0);
            if (mount instanceof Angerable angerable) {
                angerable.setAngryAt(player.getUuid());
                angerable.setAngerTime(Integer.MAX_VALUE);
            }
            if (rider instanceof Angerable angerable) {
                angerable.setAngryAt(player.getUuid());
                angerable.setAngerTime(Integer.MAX_VALUE);
            }
            if (mount instanceof HostileEntity hostileEntity) {
                hostileEntity.setTarget(player);
            }
            if (rider instanceof HostileEntity hostileEntity) {
                hostileEntity.setTarget(player);
            }
            if (baby) {
                rider.setBaby(true);
            }

            if (rider.getEquippedStack(EquipmentSlot.MAINHAND).isEmpty()) {
                ItemStack weapon;
                if (world.random.nextBoolean()) {
                    weapon = new ItemStack(Items.BOW);
                    if (world.random.nextFloat() < 0.3f) {
                        weapon.addEnchantment(Enchantments.POWER, world.random.nextInt(3) + 1);
                        weapon.addEnchantment(Enchantments.PUNCH, world.random.nextInt(2));
                    }
                } else {
                    Item swordType = switch (world.random.nextInt(4)) {
                        case 0 -> Items.DIAMOND_SWORD;
                        case 1 -> Items.IRON_SWORD;
                        case 2 -> Items.GOLDEN_SWORD;
                        default -> Items.STONE_SWORD;
                    };
                    weapon = new ItemStack(swordType);
                    if (world.random.nextFloat() < 0.3f) {
                        weapon.addEnchantment(Enchantments.SHARPNESS, world.random.nextInt(3) + 1);
                    }
                }
                rider.equipStack(EquipmentSlot.MAINHAND, weapon);
            }

            StatusEffectInstance fireResistance = new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false, false);
            mount.addStatusEffect(fireResistance);
            rider.addStatusEffect(fireResistance);
            world.spawnEntity(mount);
            world.spawnEntity(rider);
            rider.startRiding(mount);
        }
    }

    protected final void barter(ServerPlayerEntity player, int amount) {
        ServerWorld world = player.getServerWorld();
        LootTable table = world.getServer().getLootManager().getTable(LootTables.PIGLIN_BARTERING_GAMEPLAY);
        for (int i = 0; i < amount; i++) {
            List<ItemStack> loot = table.generateLoot(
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
}
