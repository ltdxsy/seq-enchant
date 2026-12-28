package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Context;
import dev.ltdxsy.seqenchant.core.Side;
import dev.ltdxsy.seqenchant.core.TriggerBlock;

import java.util.Set;
import java.util.function.Predicate;

/**
 * 触发条件判定：
 * - 事件型 id（无点号）：hit / crit / kill / hurt / sneak_attack / sprint_hit / falling，由调用方给出本次触发的事件集合；
 * - 状态型 id（带点号）：<A|V>.<状态>，如 A.poisoned、V.in_water。
 */
public final class TriggerEvaluator {
    /** low_hp 判定阈值：生命 < 上限的 30%。 */
    public static final double LOW_HP_FRACTION = 0.3;

    private TriggerEvaluator() {
    }

    public static Predicate<TriggerBlock> predicate(Set<String> firedEvents, Context ctx) {
        return tb -> fires(tb.id(), firedEvents, ctx);
    }

    public static boolean fires(String id, Set<String> firedEvents, Context ctx) {
        int dot = id.indexOf('.');
        if (dot < 0) {
            return firedEvents.contains(id);
        }
        Side side = Side.parse(id.substring(0, dot));
        if (side == null) {
            return false;
        }
        return stateFires(side, id.substring(dot + 1), ctx);
    }

    public static boolean stateFires(Side side, String state, Context ctx) {
        return switch (state) {
            case "low_hp" -> ctx.maxHp(side) > 0 && ctx.hp(side) < ctx.maxHp(side) * LOW_HP_FRACTION;
            case "full_hp" -> ctx.maxHp(side) > 0 && ctx.hp(side) >= ctx.maxHp(side);
            case "dead" -> ctx.hp(side) <= 0 && ctx.maxHp(side) > 0;
            case "poisoned", "burning", "in_water", "frozen", "sneaking", "on_ground" -> ctx.states(side).contains(state);
            default -> false;
        };
    }

    public static boolean isStateTrigger(String id) {
        return id.indexOf('.') >= 0;
    }
}
