package dev.ltdxsy.seqenchant.logic;

/**
 * 结算公式里人为定的系数，集中放这里便于后续调整。
 * damageMultiplier：损坏判定系数（X > damageMultiplier × Q 判完全损坏）
 * destructionCapOffset：实际消耗上限 = damageMultiplier × Q + destructionCapOffset
 */
public record SettlementConfig(double damageMultiplier, double destructionCapOffset) {
    public static final SettlementConfig DEFAULT = new SettlementConfig(1.5, 1.0);

    public SettlementConfig {
        if (!(damageMultiplier > 1) || Double.isInfinite(damageMultiplier)) {
            throw new IllegalArgumentException("damageMultiplier must be finite and > 1");
        }
        if (!(destructionCapOffset >= 0) || Double.isInfinite(destructionCapOffset)) {
            throw new IllegalArgumentException("destructionCapOffset must be finite and >= 0");
        }
    }
}
