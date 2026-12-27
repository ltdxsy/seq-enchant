package dev.ltdxsy.seqenchant.ui;

import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.Target;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * 效果执行器：按效果组块 id 执行 damage / ignite / knockback / heal。
 */
public final class EffectExecutor {
    private EffectExecutor() {
    }

    public static void apply(ServerWorld world, ServerPlayerEntity player, LivingEntity victim, Template template) {
        if (template.effect().isEmpty()) {
            return;
        }
        EffectBlock effect = template.effect().get();
        Target target = template.target().map(TargetBlock::target).orElse(Target.VICTIM);
        LivingEntity entity = switch (target) {
            case ATTACKER -> player;
            case VICTIM -> victim;
            case HIT_POINT, ITEM -> null;
        };
        if (entity == null) {
            return;
        }
        double amount = template.effectAmount();
        switch (effect.id()) {
            case "damage" -> entity.damage(world, world.getDamageSources().playerAttack(player), (float) amount);
            case "ignite" -> entity.setOnFireForTicks((int) Math.round(amount * 20.0));
            case "knockback" -> {
                Vec3d delta = entity.getEntityPos().subtract(player.getEntityPos());
                if (delta.horizontalLengthSquared() > 1.0E-6) {
                    Vec3d dir = delta.normalize();
                    entity.takeKnockback(amount, dir.x, dir.z);
                }
            }
            case "heal" -> entity.heal((float) amount);
            default -> {
            }
        }
    }
}
