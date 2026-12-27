package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TemplateState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaintenanceTest {
    private static final double EPS = 1e-9;

    @Test
    void repairLosesFivePercentAndRestoresState() {
        Template t = new Template(10);
        t.markDamaged();
        double q = Maintenance.repair(t, MaintenanceConfig.DEFAULT);
        assertEquals(9.5, q, EPS);
        assertEquals(9.5, t.quality(), EPS);
        assertEquals(TemplateState.NORMAL, t.state());
        assertTrue(t.queryable());
    }

    @Test
    void repairRequiresDamaged() {
        Template normal = new Template(10);
        assertThrows(IllegalStateException.class, () -> Maintenance.repair(normal, MaintenanceConfig.DEFAULT));
        Template destroyed = new Template(10);
        destroyed.markDestroyed();
        assertThrows(IllegalStateException.class, () -> Maintenance.repair(destroyed, MaintenanceConfig.DEFAULT));
    }

    @Test
    void repeatedRepairLosesAgain() {
        Template t = new Template(10);
        t.markDamaged();
        Maintenance.repair(t, MaintenanceConfig.DEFAULT);
        t.markDamaged();
        Maintenance.repair(t, MaintenanceConfig.DEFAULT);
        assertEquals(9.025, t.quality(), EPS);
    }

    @Test
    void upgradeSuccessAddsGain() {
        Template t = new Template(10);
        boolean ok = Maintenance.upgrade(t, 0, 0.49, MaintenanceConfig.DEFAULT);
        assertTrue(ok);
        assertEquals(11.0, t.quality(), EPS);
        assertEquals(TemplateState.NORMAL, t.state());
    }

    @Test
    void upgradeFailureDestroys() {
        Template t = new Template(10);
        boolean ok = Maintenance.upgrade(t, 0, 0.5, MaintenanceConfig.DEFAULT);
        assertFalse(ok);
        assertEquals(TemplateState.DESTROYED, t.state());
        assertEquals(10.0, t.quality(), EPS);
    }

    @Test
    void extraMaterialsRaiseSuccessRate() {
        assertEquals(0.5, Maintenance.upgradeSuccessRate(0, MaintenanceConfig.DEFAULT), EPS);
        assertEquals(0.8, Maintenance.upgradeSuccessRate(3, MaintenanceConfig.DEFAULT), EPS);
        assertEquals(1.0, Maintenance.upgradeSuccessRate(10, MaintenanceConfig.DEFAULT), EPS);
    }

    @Test
    void upgradeRequiresNormal() {
        Template damaged = new Template(10);
        damaged.markDamaged();
        assertThrows(IllegalStateException.class, () -> Maintenance.upgrade(damaged, 0, 0.0, MaintenanceConfig.DEFAULT));
        Template destroyed = new Template(10);
        destroyed.markDestroyed();
        assertThrows(IllegalStateException.class, () -> Maintenance.upgrade(destroyed, 0, 0.0, MaintenanceConfig.DEFAULT));
    }

    @Test
    void invalidRollRejected() {
        Template t = new Template(10);
        assertThrows(IllegalArgumentException.class, () -> Maintenance.upgrade(t, 0, -0.1, MaintenanceConfig.DEFAULT));
        assertThrows(IllegalArgumentException.class, () -> Maintenance.upgrade(t, 0, 1.0, MaintenanceConfig.DEFAULT));
        assertThrows(IllegalArgumentException.class, () -> Maintenance.upgradeSuccessRate(-1, MaintenanceConfig.DEFAULT));
    }

    @Test
    void invalidConfigRejected() {
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(1.0, 1.0, 0.5, 0.1, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(0.05, 0.0, 0.5, 0.1, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(0.05, 1.0, 1.5, 0.1, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(0.05, 1.0, 0.5, -0.1, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(0.05, 1.0, 0.5, 0.1, 1.5));
    }
}
