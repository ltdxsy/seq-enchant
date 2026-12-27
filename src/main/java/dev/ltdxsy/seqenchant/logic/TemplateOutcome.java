package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Overload;

/**
 * 一次询问中单个模板的结果。
 */
public record TemplateOutcome(int index, Kind kind, double consumed, Overload overload, boolean executed) {
    public enum Kind {
        /** 触发条件为空或不满足：跳过，不计费 */
        SKIPPED,
        /** 条件通过但无效果或无目标：不执行、不扣费 */
        NOOP,
        /** 模板处于损坏或完全损坏状态：停询 */
        DISABLED,
        /** 已按结算公式结算 */
        SETTLED
    }

    public static TemplateOutcome skipped(int index) {
        return new TemplateOutcome(index, Kind.SKIPPED, 0.0, Overload.NORMAL, false);
    }

    public static TemplateOutcome noop(int index) {
        return new TemplateOutcome(index, Kind.NOOP, 0.0, Overload.NORMAL, false);
    }

    public static TemplateOutcome disabled(int index) {
        return new TemplateOutcome(index, Kind.DISABLED, 0.0, Overload.NORMAL, false);
    }
}
