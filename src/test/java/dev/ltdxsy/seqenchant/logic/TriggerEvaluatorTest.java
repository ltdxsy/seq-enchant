package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Context;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriggerEvaluatorTest {
    private static final Context CTX = new Context(
            20, 20, 30,
            6, 20,
            5, 0,
            0, 0,
            Set.of("sneaking"),
            Set.of("poisoned", "in_water"), 0);

    @Test
    void eventTriggersUseFiredEventsSet() {
        assertTrue(TriggerEvaluator.fires("hit", Set.of("hit", "crit"), CTX));
        assertFalse(TriggerEvaluator.fires("kill", Set.of("hit", "crit"), CTX));
    }

    @Test
    void stateTriggersUseMatchingSideStates() {
        assertTrue(TriggerEvaluator.fires("V.poisoned", Set.of(), CTX));
        assertTrue(TriggerEvaluator.fires("V.in_water", Set.of(), CTX));
        assertFalse(TriggerEvaluator.fires("A.poisoned", Set.of(), CTX));
        assertTrue(TriggerEvaluator.fires("A.sneaking", Set.of(), CTX));
        assertFalse(TriggerEvaluator.fires("V.sneaking", Set.of(), CTX));
        assertTrue(TriggerEvaluator.fires("VICTIM.poisoned", Set.of(), CTX));
    }

    @Test
    void lowHpBoundary() {
        Context c = new Context(5, 20, 0, 5, 20, 0, 0, 0, 0, Set.of(), Set.of(), 0);
        assertTrue(TriggerEvaluator.fires("A.low_hp", Set.of(), c));
        assertFalse(TriggerEvaluator.fires("A.low_hp", Set.of(), CTX));
        assertFalse(TriggerEvaluator.fires("A.full_hp", Set.of(), c));
        assertTrue(TriggerEvaluator.fires("A.full_hp", Set.of(), new Context(20, 20, 0, 0, 0, 0, 0, 0, 0, Set.of(), Set.of(), 0)));
    }

    @Test
    void unknownIdsDoNotFire() {
        assertFalse(TriggerEvaluator.fires("nope", Set.of("hit"), CTX));
        assertFalse(TriggerEvaluator.fires("V.nope", Set.of(), CTX));
        assertFalse(TriggerEvaluator.fires("X.poisoned", Set.of(), CTX));
    }

    @Test
    void isStateTriggerDetectsDot() {
        assertTrue(TriggerEvaluator.isStateTrigger("A.poisoned"));
        assertFalse(TriggerEvaluator.isStateTrigger("hit"));
    }
}
