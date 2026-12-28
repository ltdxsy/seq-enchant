package dev.ltdxsy.seqenchant.core;

import java.util.Optional;

/**
 * 询问时使用的模板视图：空框已按默认代入
 * （触发→不触发、效果→无效果、目标→无目标、数值→0）。
 */
public record ResolvedTemplate(
        Optional<TriggerBlock> trigger,
        Optional<EffectBlock> effect,
        Optional<TargetBlock> target,
        double value,
        double quality,
        double effectAmount,
        double neededCost
) {
    /** 触发条件为空 → 不触发 → 该模板被跳过。 */
    public boolean skipped() {
        return trigger.isEmpty();
    }

    public boolean hasEffect() {
        return effect.isPresent();
    }

    public boolean hasTarget() {
        return target.isPresent();
    }
}
