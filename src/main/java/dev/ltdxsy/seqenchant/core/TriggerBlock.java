package dev.ltdxsy.seqenchant.core;

import java.util.Objects;

public record TriggerBlock(String id) implements Block {
    public TriggerBlock {
        Objects.requireNonNull(id, "id");
        if (id.isBlank()) {
            throw new IllegalArgumentException("trigger id must not be blank");
        }
    }

    @Override
    public BlockType type() {
        return BlockType.TRIGGER;
    }
}
