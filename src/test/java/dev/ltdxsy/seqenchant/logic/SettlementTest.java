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
    void invalidInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(-1, 5, 10));
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(10, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(10, 5, 0));
        assertThrows(IllegalArgumentException.class, () -> Settlement.settle(10, 5, -5));
    }
}
