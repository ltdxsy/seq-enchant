package dev.ltdxsy.seqenchant.logic;

/**
 * 修复与质量升级的人为系数，集中放这里便于后续调整。
 * repairLossFraction：修复一次损失的质量比例（默认 5%）
 * upgradeGain：升级成功一次增加的质量
 * baseUpgradeSuccess：不追加材料时的升级成功率
 * extraMaterialBonus：每追加一份材料增加的成功率
 * maxUpgradeSuccess：成功率上限
 */
public record MaintenanceConfig(
        double repairLossFraction,
        double upgradeGain,
        double baseUpgradeSuccess,
        double extraMaterialBonus,
        double maxUpgradeSuccess
) {
    public static final MaintenanceConfig DEFAULT = new MaintenanceConfig(0.05, 1.0, 0.5, 0.1, 1.0);

    public MaintenanceConfig {
        if (!(repairLossFraction >= 0) || repairLossFraction >= 1) {
            throw new IllegalArgumentException("repairLossFraction must be in [0, 1)");
        }
        if (!(upgradeGain > 0) || Double.isInfinite(upgradeGain)) {
            throw new IllegalArgumentException("upgradeGain must be finite and > 0");
        }
        if (!(baseUpgradeSuccess >= 0) || baseUpgradeSuccess > 1) {
            throw new IllegalArgumentException("baseUpgradeSuccess must be in [0, 1]");
        }
        if (!(extraMaterialBonus >= 0) || Double.isInfinite(extraMaterialBonus)) {
            throw new IllegalArgumentException("extraMaterialBonus must be finite and >= 0");
        }
        if (!(maxUpgradeSuccess >= 0) || maxUpgradeSuccess > 1) {
            throw new IllegalArgumentException("maxUpgradeSuccess must be in [0, 1]");
        }
    }
}
