package dev.ltdxsy.seqenchant.logic;

/**
 * 修复与质量升级的人为系数，集中放这里便于后续调整。
 * repairLossFraction：修复一次损失的质量比例（默认 5%）
 * upgradeGainFraction：升级成功一次增加的质量比例（默认 50%，即质量 × 1.5）
 */
public record MaintenanceConfig(
        double repairLossFraction,
        double upgradeGainFraction
) {
    public static final MaintenanceConfig DEFAULT = new MaintenanceConfig(0.05, 0.5);

    public MaintenanceConfig {
        if (!(repairLossFraction >= 0) || repairLossFraction >= 1) {
            throw new IllegalArgumentException("repairLossFraction must be in [0, 1)");
        }
        if (!(upgradeGainFraction > 0) || Double.isInfinite(upgradeGainFraction)) {
            throw new IllegalArgumentException("upgradeGainFraction must be finite and > 0");
        }
    }
}
