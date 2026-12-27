package dev.ltdxsy.seqenchant.core;

import java.util.Objects;

/**
 * 触发条件组块。coefficient 为 0~1 的系数：触发条件越严苛，系数越小；
 * 它同时乘在效果量与所需费用上。
 */
public record TriggerBlock(String id, double coefficient) implements Block {
    public TriggerBlock {
        Objects.requireNonNull(id, "id");
        if (id.isBlank()) {
            throw new IllegalArgumentException("trigger id must not be blank");
        }
        if (!(coefficient >= 0) || coefficient > 1) {
            throw new IllegalArgumentException("trigger coefficient must be in [0, 1]");
        }
    }

    @Override
    public BlockType type() {
        return BlockType.TRIGGER;
    }
}
