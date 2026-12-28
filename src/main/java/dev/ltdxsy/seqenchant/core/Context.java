package dev.ltdxsy.seqenchant.core;

import java.util.Set;

/**
 * 求值上下文：一次询问期间可读到的目标状态。
 * A = 施术者，V = 受害者；states 里放布尔型状态（poisoned/burning/in_water/frozen/sneaking/on_ground）。
 */
public record Context(
        double attackerHp,
        double attackerMaxHp,
        double attackerExpLevel,
        double victimHp,
        double victimMaxHp,
        double attackDamage,
        double fallDistance,
        int attackerStatusCount,
        int victimStatusCount,
        Set<String> attackerStates,
        Set<String> victimStates,
        int offhandMaxStack
) {
    public static final Context ZERO = new Context(0, 0, 0, 0, 0, 0, 0, 0, 0, Set.of(), Set.of(), 0);

    public Context {
        if (attackerStates == null || victimStates == null) {
            throw new IllegalArgumentException("states must not be null");
        }
        attackerStates = Set.copyOf(attackerStates);
        victimStates = Set.copyOf(victimStates);
    }

    public double hp(Side side) {
        return side == Side.ATTACKER ? attackerHp : victimHp;
    }

    public double maxHp(Side side) {
        return side == Side.ATTACKER ? attackerMaxHp : victimMaxHp;
    }

    public double expLevel(Side side) {
        return side == Side.ATTACKER ? attackerExpLevel : 0.0;
    }

    public int statusCount(Side side) {
        return side == Side.ATTACKER ? attackerStatusCount : victimStatusCount;
    }

    public Set<String> states(Side side) {
        return side == Side.ATTACKER ? attackerStates : victimStates;
    }
}
