package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Overload;

/**
 * 单模板结算公式（用户 2026-12-27 定）：
 * X = min{M, 1.5Q + 1, N}（M 已有费用，Q 质量，N 所需费用）
 * 损坏：X <= Q 不损坏；Q < X <= 1.5Q 损坏；X > 1.5Q 完全损坏
 * 执行：X = N 且 X <= 1.5Q
 */
public final class Settlement {
    private Settlement() {
    }

    public static SettlementResult settle(double available, double needed, double quality) {
        if (!(available >= 0) || Double.isInfinite(available)) {
            throw new IllegalArgumentException("available must be finite and >= 0");
        }
        if (!(needed >= 0) || Double.isInfinite(needed)) {
            throw new IllegalArgumentException("needed must be finite and >= 0");
        }
        if (!(quality > 0) || Double.isInfinite(quality)) {
            throw new IllegalArgumentException("quality must be finite and > 0");
        }

        double consumed = Math.min(Math.min(available, 1.5 * quality + 1), needed);

        Overload overload;
        if (consumed > 1.5 * quality) {
            overload = Overload.DESTROYED;
        } else if (consumed > quality) {
            overload = Overload.DAMAGED;
        } else {
            overload = Overload.NORMAL;
        }

        boolean executed = consumed == needed && consumed <= 1.5 * quality;
        return new SettlementResult(consumed, overload, executed);
    }
}
