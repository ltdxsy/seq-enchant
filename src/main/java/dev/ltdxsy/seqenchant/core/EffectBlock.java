package dev.ltdxsy.seqenchant.core;

import java.util.Objects;

/**
 * 效果组块。coefficient 把数值组块的量换算成效果量（与质量同单位）。
 */
public record EffectBlock(String id, double coefficient) implements Block {
    public EffectBlock {
        Objects.requireNonNull(id, "id");
        if (id.isBlank()) {
            throw new IllegalArgumentException("effect id must not be blank");
        }
        if (!(coefficient > 0) || Double.isInfinite(coefficient)) {
            throw new IllegalArgumentException("coefficient must be finite and > 0");
        }
    }

    @Override
    public BlockType type() {
        return BlockType.EFFECT;
    }
}
