package dev.ltdxsy.seqenchant.core;

import java.util.Objects;
import java.util.Optional;

/**
 * 模板：四个框（触发条件/效果/目标/数值，每框至多 1 个对应型组块）+ 质量。
 * 同一框再放一块为覆盖。
 */
public final class Template {
    private double quality;
    private TemplateState state = TemplateState.NORMAL;
    private TriggerBlock trigger;
    private EffectBlock effect;
    private TargetBlock target;
    private ValueBlock value;

    public Template(double quality) {
        setQuality(quality);
    }

    public double quality() {
        return quality;
    }

    public void setQuality(double quality) {
        if (!(quality > 0) || Double.isInfinite(quality)) {
            throw new IllegalArgumentException("quality must be finite and > 0");
        }
        this.quality = quality;
    }

    public TemplateState state() {
        return state;
    }

    /** 只有 NORMAL 状态的模板会被询问。 */
    public boolean queryable() {
        return state == TemplateState.NORMAL;
    }

    public void markDamaged() {
        if (state == TemplateState.NORMAL) {
            state = TemplateState.DAMAGED;
        }
    }

    public void markDestroyed() {
        state = TemplateState.DESTROYED;
    }

    public void markRepaired() {
        if (state == TemplateState.DAMAGED) {
            state = TemplateState.NORMAL;
        }
    }

    /** 按组块类型放入对应框；同类型已有则覆盖。 */
    public Template put(Block block) {
        Objects.requireNonNull(block, "block");
        switch (block) {
            case TriggerBlock t -> trigger = t;
            case EffectBlock e -> effect = e;
            case TargetBlock t -> target = t;
            case ValueBlock v -> value = v;
        }
        return this;
    }

    public Template clear(BlockType type) {
        Objects.requireNonNull(type, "type");
        switch (type) {
            case TRIGGER -> trigger = null;
            case EFFECT -> effect = null;
            case TARGET -> target = null;
            case VALUE -> value = null;
        }
        return this;
    }

    public Optional<TriggerBlock> trigger() {
        return Optional.ofNullable(trigger);
    }

    public Optional<EffectBlock> effect() {
        return Optional.ofNullable(effect);
    }

    public Optional<TargetBlock> target() {
        return Optional.ofNullable(target);
    }

    public Optional<ValueBlock> value() {
        return Optional.ofNullable(value);
    }

    /** 效果量 A = 数值 × 效果组块系数；缺效果或缺数值时为 0。use_offhand / give_item_mainhand / give_item_offhand 再乘 64 / 副手物品最大堆叠数。 */
    public double effectAmount(Context ctx, ValueConfig config) {
        if (effect == null || value == null) {
            return 0.0;
        }
        double amount = value.resolve(ctx, config) * effect.coefficient();
        if (ctx.offhandMaxStack() > 0 && offhandScaled(effect.id())) {
            amount *= config.maxStackBase() / ctx.offhandMaxStack();
        }
        return amount;
    }

    private static boolean offhandScaled(String effectId) {
        return "use_offhand".equals(effectId) || "give_item_mainhand".equals(effectId) || "give_item_offhand".equals(effectId);
    }

    /** 无上下文版本（常量数值时结果准确；状态变量按零上下文求值）。 */
    public double effectAmount() {
        return effectAmount(Context.ZERO, ValueConfig.DEFAULT);
    }

    /** 所需费用 N = 效果量 × 触发条件系数。 */
    public double neededCost(Context ctx, ValueConfig config) {
        double triggerCoefficient = trigger == null ? 1.0 : trigger.coefficient();
        return effectAmount(ctx, config) * triggerCoefficient;
    }

    public double neededCost() {
        return neededCost(Context.ZERO, ValueConfig.DEFAULT);
    }

    /** 询问视图：空框按默认代入。 */
    public ResolvedTemplate resolve(Context ctx, ValueConfig config) {
        return new ResolvedTemplate(
                trigger(),
                effect(),
                target(),
                value == null ? 0.0 : value.resolve(ctx, config),
                quality,
                effectAmount(ctx, config),
                neededCost(ctx, config)
        );
    }

    public ResolvedTemplate resolve() {
        return resolve(Context.ZERO, ValueConfig.DEFAULT);
    }
}
