package dev.ltdxsy.seqenchant.logic;

/**
 * 去除模板（消耗经验量）的人为系数，集中放这里便于后续调整。
 * 消耗量 = (baseCost + perQuality × 质量) × 状态倍率
 */
public record RemovalConfig(
        double baseCost,
        double perQuality,
        double normalMultiplier,
        double damagedMultiplier,
        double destroyedMultiplier
) {
    public static final RemovalConfig DEFAULT = new RemovalConfig(1.0, 1.0, 1.0, 1.25, 1.5);

    public RemovalConfig {
        if (!(baseCost >= 0) || Double.isInfinite(baseCost)) {
            throw new IllegalArgumentException("baseCost must be finite and >= 0");
        }
        if (!(perQuality >= 0) || Double.isInfinite(perQuality)) {
            throw new IllegalArgumentException("perQuality must be finite and >= 0");
        }
        if (!(normalMultiplier > 0) || Double.isInfinite(normalMultiplier)) {
            throw new IllegalArgumentException("normalMultiplier must be finite and > 0");
        }
        if (!(damagedMultiplier > 0) || Double.isInfinite(damagedMultiplier)) {
            throw new IllegalArgumentException("damagedMultiplier must be finite and > 0");
        }
        if (!(destroyedMultiplier > 0) || Double.isInfinite(destroyedMultiplier)) {
            throw new IllegalArgumentException("destroyedMultiplier must be finite and > 0");
        }
    }
}
