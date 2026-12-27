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
    void upgradeSuccessAddsHalfQuality() {
        Template t = new Template(10);
        boolean ok = Maintenance.upgrade(t, 100, 100, 0.49, MaintenanceConfig.DEFAULT);
        assertTrue(ok);
        assertEquals(15.0, t.quality(), EPS);
        assertEquals(TemplateState.NORMAL, t.state());
    }

    @Test
    void upgradeFailureDestroys() {
        Template t = new Template(10);
        boolean ok = Maintenance.upgrade(t, 50, 100, 0.5, MaintenanceConfig.DEFAULT);
        assertFalse(ok);
        assertEquals(TemplateState.DESTROYED, t.state());
        assertEquals(10.0, t.quality(), EPS);
    }

    @Test
    void successRateIsOneMinusOneOverNPlusOne() {
        assertEquals(0.0, Maintenance.upgradeSuccessRate(0, 100), EPS);
        assertEquals(0.5, Maintenance.upgradeSuccessRate(100, 100), EPS);
        assertEquals(2.0 / 3.0, Maintenance.upgradeSuccessRate(200, 100), EPS);
        assertEquals(0.8, Maintenance.upgradeSuccessRate(400, 100), EPS);
    }

    @Test
    void upgradeRequiresNormal() {
        Template damaged = new Template(10);
        damaged.markDamaged();
        assertThrows(IllegalStateException.class, () -> Maintenance.upgrade(damaged, 100, 100, 0.0, MaintenanceConfig.DEFAULT));
        Template destroyed = new Template(10);
        destroyed.markDestroyed();
        assertThrows(IllegalStateException.class, () -> Maintenance.upgrade(destroyed, 100, 100, 0.0, MaintenanceConfig.DEFAULT));
    }

    @Test
    void invalidRollRejected() {
        Template t = new Template(10);
        assertThrows(IllegalArgumentException.class, () -> Maintenance.upgrade(t, 100, 100, -0.1, MaintenanceConfig.DEFAULT));
        assertThrows(IllegalArgumentException.class, () -> Maintenance.upgrade(t, 100, 100, 1.0, MaintenanceConfig.DEFAULT));
        assertThrows(IllegalArgumentException.class, () -> Maintenance.upgradeSuccessRate(-1, 100));
        assertThrows(IllegalArgumentException.class, () -> Maintenance.upgradeSuccessRate(10, 0));
    }

    @Test
    void invalidConfigRejected() {
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(1.0, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(0.05, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new MaintenanceConfig(0.05, -0.5));
    }
}
