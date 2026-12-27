package dev.ltdxsy.seqenchant.ui;

import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TriggerBlock;
import dev.ltdxsy.seqenchant.logic.QueryRunner;
import dev.ltdxsy.seqenchant.logic.TemplateOutcome;
import dev.ltdxsy.seqenchant.registry.TemplateNbt;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.List;
import java.util.function.Predicate;

/**
 * 命中钩子：玩家命中实体后，按「先盔甲后手持」顺序询问带序列附魔槽的物品，
 * 按结算结果执行效果、扣经验等级、写回模板状态。
 * 目前支持的触发条件 id：hit / crit / kill。
 */
public final class HitHandler {
    /** 防重入：damage 效果会造成新的 AFTER_DAMAGE 事件。 */
    private static boolean running = false;

    private HitHandler() {
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(HitHandler::afterDamage);
    }

    private static void afterDamage(LivingEntity victim, DamageSource source, float base, float taken, boolean blocked) {
        if (running || blocked || taken <= 0.0F) {
            return;
        }
        Entity attacker = source.getAttacker();
        if (!(attacker instanceof ServerPlayerEntity player)) {
            return;
        }
        if (!(victim.getEntityWorld() instanceof ServerWorld world)) {
            return;
        }
        running = true;
        try {
            boolean crit = isCrit(player);
            boolean kill = victim.isDead() || victim.getHealth() <= 0.0F;
            Predicate<TriggerBlock> fires = tb -> switch (tb.id()) {
                case "hit" -> true;
                case "crit" -> crit;
                case "kill" -> kill;
                default -> false;
            };

            double pool = player.experienceLevel;
            double spent = 0.0;
            for (ItemStack stack : triggerOrder(player)) {
                if (stack.isEmpty()) {
                    continue;
                }
                SequenceSlot slot = TemplateNbt.getSlot(stack);
                if (slot.size() == 0) {
                    continue;
                }
                List<TemplateOutcome> outcomes = QueryRunner.run(slot, pool, fires);
                for (TemplateOutcome o : outcomes) {
                    if (o.kind() == TemplateOutcome.Kind.SETTLED && o.executed()) {
                        Template t = slot.templates().get(o.index());
                        EffectExecutor.apply(world, player, victim, t);
                    }
                }
                double consumed = outcomes.stream()
                        .filter(o -> o.kind() == TemplateOutcome.Kind.SETTLED)
                        .mapToDouble(TemplateOutcome::consumed)
                        .sum();
                pool = Math.max(0.0, pool - consumed);
                spent += consumed;
                TemplateNbt.setSlot(stack, slot);
            }
            int levels = (int) Math.ceil(spent);
            if (levels > 0) {
                player.addExperienceLevels(-levels);
            }
        } finally {
            running = false;
        }
    }

    private static List<ItemStack> triggerOrder(ServerPlayerEntity player) {
        return List.of(
                player.getEquippedStack(EquipmentSlot.HEAD),
                player.getEquippedStack(EquipmentSlot.CHEST),
                player.getEquippedStack(EquipmentSlot.LEGS),
                player.getEquippedStack(EquipmentSlot.FEET),
                player.getMainHandStack(),
                player.getOffHandStack()
        );
    }

    private static boolean isCrit(PlayerEntity player) {
        return player.fallDistance > 0.0F
                && !player.isOnGround()
                && !player.isClimbing()
                && !player.isTouchingWater()
                && !player.isSprinting()
                && !player.hasStatusEffect(StatusEffects.BLINDNESS);
    }
}
