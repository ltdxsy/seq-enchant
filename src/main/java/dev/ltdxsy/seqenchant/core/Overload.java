package dev.ltdxsy.seqenchant.core;

public enum Overload {
    /** 效果量 <= 质量 */
    NORMAL,
    /** 质量 < 效果量 <= 1.5 * 质量：损坏，本次生效 */
    DAMAGED,
    /** 效果量 > 1.5 * 质量：完全损坏，本次不生效 */
    DESTROYED
}
