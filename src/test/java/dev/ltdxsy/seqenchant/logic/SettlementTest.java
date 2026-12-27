package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Overload;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettlementTest {
    private static final double EPS = 1e-9;

    @Test
    void fullPaymentWithinQuality() {
        SettlementResult r = Settlement.settle(100, 5, 10);
        assertEquals(5, r.consumed(), EPS);
        assertEquals(Overload.NORMAL, r.overload());
        assertTrue(r.executed());
    }

    @Test
    void fullPaymentOverQualityIsDamagedAndExecutes() {
        SettlementResult r = Settlement.settle(100, 12, 10);
        assertEquals(12, r.consumed(), EPS);
        assertEquals(Overload.DAMAGED, r.overload());
        assertTrue(r.executed());
    }

    @Test
    void boundaryAtQualityAndOnePointFive() {
        assertEquals(Overload.NORMAL, Settlement.settle(100, 10, 10).overload());
        assertEquals(Overload.DAMAGED, Settlement.settle(100, 15, 10).overload());
        SettlementResult destroyed = Settlement.settle(100, 15.0001, 10);
        assertEquals(Overload.DESTROYED, destroyed.overload());
        assertFalse(destroyed.executed());
    }

    @Test
    void insufficientCostConsumesWhatIsAvailableAndDoesNotExecute() {
        SettlementResult r = Settlement.settle(3, 5, 10);
        assertEquals(3, r.consumed(), EPS);
        assertEquals(Overload.NORMAL, r.overload());
        assertFalse(r.executed());
    }

    @Test
    void insufficientCostCanStillDamage() {
        SettlementResult r = Settlement.settle(12, 20, 10);
        assertEquals(12, r.consumed(), EPS);
        assertEquals(Overload.DAMAGED, r.overload());
        assertFalse(r.executed());
    }

    @Test
    void consumedIsCappedAtOnePointFiveQualityPlusOne() {
        SettlementResult r = Settlement.settle(100, 100, 10);
        assertEquals(16, r.consumed(), EPS);
        assertEquals(Overload.DESTROYED, r.overload());
        assertFalse(r.executed());
    }

    @Test
    void zeroNeededCostExecutes() {
        SettlementResult r = Settlement.settle(10, 0, 10);
        assertEquals(0, r.consumed(), EPS);
        assertEquals(Overload.NORMAL, r.overload());
        assertTrue(r.executed());
    }

    @Test
    void defaultConfigIsOnePointFiveAndOne() {
        assertEquals(1.5, SettlementConfig.DEFAULT.damageMultiplier(), EPS);
        assertEquals(1.0, SettlementConfig.DEFAULT.destructionCapOffset(), EPS);
    }

    @Test
    void customConfigChangesBoundaries() {
        SettlementConfig config = new SettlementConfig(2.0, 0.5);
        assertEquals(Overload.NORMAL, Settlement.settle(100, 10, 10, config).overload());
        assertEquals(Overload.DAMAGED, Settlement.settle(100, 20, 10, config).overload());
        SettlementResult destroyed = Settlement.settle(100, 20.0001, 10, config);
        assertEquals(Overload.DESTROYED, destroyed.overload());
        assertFalse(destroyed.executed());
        SettlementResult capped = Settlement.settle(100, 100, 10, config);
        assertEquals(20.5, capped.consumed(), EPS);
        assertEquals(Overload.DESTROYED, capped.overload());
    }

    @Test
    void invalidConfigRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SettlementConfig(1.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new SettlementConfig(0.5, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new SettlementConfig(1.5, -0.1));
    }

    @Test
    void invalidInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(-1, 5, 10));
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(10, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(10, 5, 0));
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(10, 5, -5));
    }
}
