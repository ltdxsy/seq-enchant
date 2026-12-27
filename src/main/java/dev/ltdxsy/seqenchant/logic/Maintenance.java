package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TemplateState;

import java.util.Objects;

/**
 * 模板的修复与质量升级（纯逻辑；材料消耗由 MC 层负责）。
 */
public final class Maintenance {
    private Maintenance() {
    }

    /** 修复：仅对损坏模板有效；质量 × (1 - repairLossFraction)；状态回 NORMAL。返回修复后的质量。 */
    public static double repair(Template template, MaintenanceConfig config) {
        Objects.requireNonNull(template, "template");
        Objects.requireNonNull(config, "config");
        if (template.state() != TemplateState.DAMAGED) {
            throw new IllegalStateException("only damaged templates can be repaired");
        }
        double newQuality = template.quality() * (1.0 - config.repairLossFraction());
        template.setQuality(newQuality);
        template.markRepaired();
        return newQuality;
    }

    /** 升级成功率 = 1 - 1/(n + 1)，n = 总价值 / 升级所需价值（总价值 = 所需材料价值 + 额外投入价值）。 */
    public static double upgradeSuccessRate(double totalValue, double requiredValue) {
        if (!(totalValue >= 0) || Double.isInfinite(totalValue)) {
            throw new IllegalArgumentException("totalValue must be finite and >= 0");
        }
        if (!(requiredValue > 0) || Double.isInfinite(requiredValue)) {
            throw new IllegalArgumentException("requiredValue must be finite and > 0");
        }
        double n = totalValue / requiredValue;
        return 1.0 - 1.0 / (n + 1.0);
    }

    /**
     * 质量升级：仅对 NORMAL 模板有效；roll ∈ [0,1) 小于成功率则成功（质量 × (1 + upgradeGainFraction)），
     * 否则完全损坏。返回是否成功。
     */
    public static boolean upgrade(Template template, double totalValue, double requiredValue, double roll, MaintenanceConfig config) {
        Objects.requireNonNull(template, "template");
        Objects.requireNonNull(config, "config");
        if (template.state() != TemplateState.NORMAL) {
            throw new IllegalStateException("only normal templates can be upgraded");
        }
        if (!(roll >= 0) || roll >= 1) {
            throw new IllegalArgumentException("roll must be in [0, 1)");
        }
        double rate = upgradeSuccessRate(totalValue, requiredValue);
        if (roll < rate) {
            template.setQuality(template.quality() * (1.0 + config.upgradeGainFraction()));
            return true;
        }
        template.markDestroyed();
        return false;
    }
}
