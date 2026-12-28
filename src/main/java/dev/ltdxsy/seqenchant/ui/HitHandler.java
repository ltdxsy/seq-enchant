package dev.ltdxsy.seqenchant.ui;

import dev.ltdxsy.seqenchant.core.Context;
import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.ValueConfig;
import dev.ltdxsy.seqenchant.logic.QueryRunner;
import dev.ltdxsy.seqenchant.logic.TemplateOutcome;
import dev.ltdxsy.seqenchant.logic.TriggerEvaluator;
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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 命中钩子：玩家命中实体（或玩家受击）后，按「先盔甲后手持」顺序询问带序列附魔槽的物品，
 * 按结算结果执行效果、扣经验等级、写回模板状态。
 * 事件型触发：hit / crit / kill / hurt / sneak_attack / sprint_hit / falling；
 * 状态型触发：<A|V>.<状态>（由 TriggerEvaluator 判定）。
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
        if (!(victim.getEntityWorld() instanceof ServerWorld world)) {
            return;
        }
        Entity attacker = source.getAttacker();
        if (attacker instanceof ServerPlayerEntity player) {
            Set<String> events = new HashSet<>();
            events.add("hit");
            if (isCrit(player)) {
                events.add("crit");
            }
            if (victim.isDead() || victim.getHealth() <= 0.0F) {
                events.add("kill");
            }
            if (player.isSneaking()) {
                events.add("sneak_attack");
            }
            if (player.isSprinting()) {
                events.add("sprint_hit");
            }
            if (player.fallDistance > 0.0F && !player.isOnGround()) {
                events.add("falling");
            }
            runPass(world, player, victim, events, buildContext(player, victim, taken));
        } else if (victim instanceof ServerPlayerEntity player && attacker instanceof LivingEntity mob) {
            runPass(world, player, mob, Set.of("hurt"), buildContext(player, mob, taken));
        }
    }

    private static void runPass(ServerWorld world, ServerPlayerEntity player, LivingEntity victim,
                                Set<String> events, Context ctx) {
        running = true;
        try {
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
                List<TemplateOutcome> outcomes = QueryRunner.run(
                        slot, pool, TriggerEvaluator.predicate(events, ctx), ctx, ValueConfig.DEFAULT);
                for (TemplateOutcome o : outcomes) {
                    if (o.kind() == TemplateOutcome.Kind.SETTLED && o.executed()) {
                        Template t = slot.templates().get(o.index());
                        EffectExecutor.apply(world, player, victim, t, ctx);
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

    private static Context buildContext(ServerPlayerEntity player, LivingEntity other, float attackDamage) {
        ItemStack offhand = player.getOffHandStack();
        int offhandMaxStack = offhand.isEmpty() ? 64 : offhand.getMaxCount();
        return new Context(
                player.getHealth(), player.getMaxHealth(), player.experienceLevel,
                other.getHealth(), other.getMaxHealth(),
                attackDamage, player.fallDistance,
                player.getStatusEffects().size(), other.getStatusEffects().size(),
                states(player), states(other), offhandMaxStack
        );
    }

    private static Set<String> states(LivingEntity e) {
        Set<String> s = new HashSet<>();
        if (e.isSneaking()) {
            s.add("sneaking");
        }
        if (e.isOnGround()) {
            s.add("on_ground");
        }
        if (e.isTouchingWaterOrRain()) {
            s.add("in_water");
        }
        if (e.isOnFire()) {
            s.add("burning");
        }
        if (e.hasStatusEffect(StatusEffects.POISON)) {
            s.add("poisoned");
        }
        if (e.getFrozenTicks() > 0) {
            s.add("frozen");
        }
        return s;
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
