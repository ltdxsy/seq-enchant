package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Overload;

import java.util.Objects;

/**
 * 单模板结算公式（用户 2026-12-27 定）：
 * X = min{M, damageMultiplier × Q + destructionCapOffset, N}
 * （M 已有费用，Q 质量，N 所需费用；系数见 {@link SettlementConfig}）
 * 损坏：X <= Q 不损坏；Q < X <= damageMultiplier × Q 损坏；X > damageMultiplier × Q 完全损坏
 * 执行：X = N 且 X <= damageMultiplier × Q
 */
public final class Settlement {
    private Settlement() {
    }

    public static SettlementResult settle(double available, double needed, double quality) {
        return settle(available, needed, quality, SettlementConfig.DEFAULT);
    }

    public static SettlementResult settle(double available, double needed, double quality, SettlementConfig config) {
        Objects.requireNonNull(config, "config");
        if (!(available >= 0) || Double.isInfinite(available)) {
            throw new IllegalArgumentException("available must be finite and >= 0");
        }
        if (!(needed >= 0) || Double.isInfinite(needed)) {
            throw new IllegalArgumentException("needed must be finite and >= 0");
        }
        if (!(quality > 0) || Double.isInfinite(quality)) {
            throw new IllegalArgumentException("quality must be finite and > 0");
        }

        double destroyedThreshold = config.damageMultiplier() * quality;
        double consumed = Math.min(Math.min(available, destroyedThreshold + config.destructionCapOffset()), needed);

        Overload overload;
        if (consumed > destroyedThreshold) {
            overload = Overload.DESTROYED;
        } else if (consumed > quality) {
            overload = Overload.DAMAGED;
        } else {
            overload = Overload.NORMAL;
        }

        boolean executed = consumed == needed && consumed <= destroyedThreshold;
        return new SettlementResult(consumed, overload, executed);
    }
}
