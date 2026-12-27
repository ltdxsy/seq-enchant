package dev.ltdxsy.seqenchant.core;

/**
 * 数值组块。单位由效果组块决定（秒/点/米…）。
 */
public record ValueBlock(double amount) implements Block {
    public ValueBlock {
        if (!(amount >= 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("amount must be finite and >= 0");
        }
    }

    @Override
    public BlockType type() {
        return BlockType.VALUE;
    }
}
