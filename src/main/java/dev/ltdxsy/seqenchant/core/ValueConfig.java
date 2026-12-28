package dev.ltdxsy.seqenchant.core;

import java.util.Map;
import java.util.Objects;

/**
 * 状态变量数值组块的缩放配置（占位值，待调）。
 * 数值 = 状态原始值 × baseScale(状态) × (质量 / qualityDivisor)。
 */
public record ValueConfig(Map<String, Double> baseScale, double qualityDivisor, double maxStackBase) {
    public static final ValueConfig DEFAULT = new ValueConfig(Map.of(
            "hp", 0.1,
            "max_hp", 0.1,
            "missing_hp", 0.1,
            "exp_level", 1.0,
            "attack_damage", 1.0,
            "fall_distance", 1.0,
            "status_count", 1.0
    ), 10.0, 64.0);

    public ValueConfig {
        Objects.requireNonNull(baseScale, "baseScale");
        if (!(qualityDivisor > 0) || Double.isInfinite(qualityDivisor)) {
            throw new IllegalArgumentException("qualityDivisor must be finite and > 0");
        }
        if (!(maxStackBase > 0) || Double.isInfinite(maxStackBase)) {
            throw new IllegalArgumentException("maxStackBase must be finite and > 0");
        }
    }

    public boolean knows(String state) {
        return baseScale.containsKey(state);
    }

    public double scale(String state, double quality) {
        return baseScale.getOrDefault(state, 1.0) * (quality / qualityDivisor);
    }

    public double resolve(Side side, String state, double quality, Context ctx) {
        double raw = switch (state) {
            case "hp" -> ctx.hp(side);
            case "max_hp" -> ctx.maxHp(side);
            case "missing_hp" -> ctx.maxHp(side) - ctx.hp(side);
            case "exp_level" -> ctx.expLevel(side);
            case "attack_damage" -> ctx.attackDamage();
            case "fall_distance" -> ctx.fallDistance();
            case "status_count" -> ctx.statusCount(side);
            default -> 0.0;
        };
        return Math.max(0.0, raw) * scale(state, quality);
    }
}
