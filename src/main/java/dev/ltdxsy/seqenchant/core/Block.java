package dev.ltdxsy.seqenchant.core;

public sealed interface Block permits TriggerBlock, EffectBlock, TargetBlock, ValueBlock {
    BlockType type();
}
