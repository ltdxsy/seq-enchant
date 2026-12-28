package dev.ltdxsy.seqenchant.ui;

import dev.ltdxsy.seqenchant.core.Context;
import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.Target;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.ValueConfig;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

/**
 * 效果执行器。已实现的效果组块：
 * damage / ignite / knockback / heal / leech / lightning /
 * use_offhand / durability_armor / durability_mainhand / durability_offhand。
 */
public final class EffectExecutor {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private EffectExecutor() {
    }

    public static void apply(ServerWorld world, ServerPlayerEntity player, LivingEntity victim, Template template, Context ctx) {
        if (template.effect().isEmpty()) {
            return;
        }
        EffectBlock effect = template.effect().get();
        Target target = template.target().map(TargetBlock::target).orElse(Target.VICTIM);
        LivingEntity entity = switch (target) {
            case ATTACKER -> player;
            case VICTIM -> victim;
            case HIT_POINT, HIT_BLOCK, ITEM -> null;
        };
        double amount = template.effectAmount(ctx, ValueConfig.DEFAULT);
        switch (effect.id()) {
            case "damage" -> {
                if (entity != null) {
                    entity.damage(world, world.getDamageSources().playerAttack(player), (float) amount);
                }
            }
            case "ignite" -> {
                if (entity != null) {
                    entity.setOnFireForTicks((int) Math.round(amount * 20.0));
                }
            }
            case "knockback" -> {
                if (entity != null) {
                    Vec3d delta = entity.getEntityPos().subtract(player.getEntityPos());
                    if (delta.horizontalLengthSquared() > 1.0E-6) {
                        Vec3d dir = delta.normalize();
                        entity.takeKnockback(amount, dir.x, dir.z);
                    }
                }
            }
            case "heal" -> {
                if (entity != null) {
                    entity.heal((float) amount);
                }
            }
            case "leech" -> player.heal((float) (ctx.attackDamage() * amount));
            case "lightning" -> {
                if (entity != null) {
                    int count = (int) Math.round(amount);
                    for (int i = 0; i < count; i++) {
                        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world, SpawnReason.TRIGGERED);
                        if (bolt != null) {
                            bolt.refreshPositionAfterTeleport(entity.getEntityPos());
                            world.spawnEntity(bolt);
                        }
                    }
                }
            }
            case "use_offhand" -> {
                if (entity != null) {
                    ItemStack off = player.getOffHandStack();
                    if (!off.isEmpty()) {
                        ActionResult result = player.interact(entity, Hand.OFF_HAND);
                        if (!result.isAccepted()) {
                            off.useOnEntity(player, entity, Hand.OFF_HAND);
                        }
                    }
                }
            }
            case "durability_armor" -> {
                if (entity != null) {
                    for (EquipmentSlot slot : ARMOR_SLOTS) {
                        damageSlot(entity, slot, amount);
                    }
                }
            }
            case "durability_mainhand" -> {
                if (entity != null) {
                    damageSlot(entity, EquipmentSlot.MAINHAND, amount);
                }
            }
            case "durability_offhand" -> {
                if (entity != null) {
                    damageSlot(entity, EquipmentSlot.OFFHAND, amount);
                }
            }
            default -> {
            }
        }
    }

    private static void damageSlot(LivingEntity entity, EquipmentSlot slot, double amount) {
        int n = (int) Math.round(amount);
        if (n <= 0) {
            return;
        }
        ItemStack stack = entity.getEquippedStack(slot);
        if (stack.isEmpty() || !stack.isDamageable()) {
            return;
        }
        stack.damage(n, entity, slot);
    }
}
