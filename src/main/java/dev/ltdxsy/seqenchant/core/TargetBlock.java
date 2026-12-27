package dev.ltdxsy.seqenchant.core;

import java.util.Objects;

public record TargetBlock(Target target) implements Block {
    public TargetBlock {
        Objects.requireNonNull(target, "target");
    }

    @Override
    public BlockType type() {
        return BlockType.TARGET;
    }
}
