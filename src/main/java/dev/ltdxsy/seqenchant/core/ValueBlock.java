package dev.ltdxsy.seqenchant.core;

import java.util.Objects;

/**
 * 数值组块：常量，或带质量的状态变量（质量决定缩放系数）。
 */
public sealed interface ValueBlock extends Block permits ValueBlock.Constant, ValueBlock.StateValue {
    double resolve(Context ctx, ValueConfig config);

    @Override
    default BlockType type() {
        return BlockType.VALUE;
    }

    static ValueBlock constant(double amount) {
        return new Constant(amount);
    }

    static ValueBlock stateValue(Side side, String state, double quality) {
        return new StateValue(side, state, quality);
    }

    record Constant(double amount) implements ValueBlock {
        public Constant {
            if (!(amount >= 0) || Double.isInfinite(amount)) {
                throw new IllegalArgumentException("amount must be finite and >= 0");
            }
        }

        @Override
        public double resolve(Context ctx, ValueConfig config) {
            return amount;
        }
    }

    record StateValue(Side side, String state, double quality) implements ValueBlock {
        public StateValue {
            Objects.requireNonNull(side, "side");
            Objects.requireNonNull(state, "state");
            if (state.isBlank()) {
                throw new IllegalArgumentException("state must not be blank");
            }
            if (!(quality > 0) || Double.isInfinite(quality)) {
                throw new IllegalArgumentException("quality must be finite and > 0");
            }
        }

        @Override
        public double resolve(Context ctx, ValueConfig config) {
            return config.resolve(side, state, quality, ctx);
        }
    }
}
