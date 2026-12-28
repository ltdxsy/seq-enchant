package dev.ltdxsy.seqenchant.core;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValueConfigTest {
    private static final double EPS = 1e-9;
    private static final Context CTX = new Context(
            20, 20, 30,
            15, 20,
            5, 3,
            0, 2,
            Set.of(),
            Set.of(), 0);

    @Test
    void defaultBaseScales() {
        assertEquals(0.1, ValueConfig.DEFAULT.baseScale().get("hp"), EPS);
        assertEquals(1.0, ValueConfig.DEFAULT.baseScale().get("exp_level"), EPS);
        assertEquals(10.0, ValueConfig.DEFAULT.qualityDivisor(), EPS);
        assertTrue(ValueConfig.DEFAULT.knows("max_hp"));
        assertFalse(ValueConfig.DEFAULT.knows("nope"));
    }

    @Test
    void stateValuesResolveWithQuality() {
        assertEquals(1.5, ValueConfig.DEFAULT.resolve(Side.VICTIM, "hp", 10, CTX), EPS);
        assertEquals(3.0, ValueConfig.DEFAULT.resolve(Side.VICTIM, "hp", 20, CTX), EPS);
        assertEquals(2.0, ValueConfig.DEFAULT.resolve(Side.VICTIM, "max_hp", 10, CTX), EPS);
        assertEquals(0.5, ValueConfig.DEFAULT.resolve(Side.VICTIM, "missing_hp", 10, CTX), EPS);
        assertEquals(30.0, ValueConfig.DEFAULT.resolve(Side.ATTACKER, "exp_level", 10, CTX), EPS);
        assertEquals(5.0, ValueConfig.DEFAULT.resolve(Side.ATTACKER, "attack_damage", 10, CTX), EPS);
        assertEquals(3.0, ValueConfig.DEFAULT.resolve(Side.ATTACKER, "fall_distance", 10, CTX), EPS);
        assertEquals(2.0, ValueConfig.DEFAULT.resolve(Side.VICTIM, "status_count", 10, CTX), EPS);
        assertEquals(0.0, ValueConfig.DEFAULT.resolve(Side.VICTIM, "nope", 10, CTX), EPS);
    }

    @Test
    void invalidConfigRejected() {
        assertThrows(NullPointerException.class, () -> new ValueConfig(null, 10, 64));
        assertThrows(IllegalArgumentException.class, () -> new ValueConfig(Map.of(), 0, 64));
        assertThrows(IllegalArgumentException.class, () -> new ValueConfig(Map.of(), -1, 64));
        assertThrows(IllegalArgumentException.class, () -> new ValueConfig(Map.of(), 10, 0));
        assertThrows(IllegalArgumentException.class, () -> new ValueConfig(Map.of(), 10, -1));
    }
}
