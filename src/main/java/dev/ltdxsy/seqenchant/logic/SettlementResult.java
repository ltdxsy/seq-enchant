package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Overload;

/**
 * 结算结果：实际消耗、损坏档位、是否执行效果。
 */
public record SettlementResult(double consumed, Overload overload, boolean executed) {
}
