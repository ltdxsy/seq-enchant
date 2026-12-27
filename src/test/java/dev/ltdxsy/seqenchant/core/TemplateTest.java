package dev.ltdxsy.seqenchant.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TemplateTest {
    private static final double EPS = 1e-9;

    @Test
    void emptyTemplateUsesDefaults() {
        Template t = new Template(10);
        assertEquals(0.0, t.effectAmount(), EPS);
        ResolvedTemplate r = t.resolve();
        assertTrue(r.trigger().isEmpty());
        assertTrue(r.effect().isEmpty());
        assertTrue(r.target().isEmpty());
        assertEquals(0.0, r.value(), EPS);
        assertTrue(r.skipped());
        assertFalse(r.hasEffect());
        assertFalse(r.hasTarget());
        assertEquals(Overload.NORMAL, t.overload());
    }

    @Test
    void effectAmountIsValueTimesCoefficient() {
        Template t = new Template(10).put(new EffectBlock("ignite", 1.5)).put(new ValueBlock(4));
        assertEquals(6.0, t.effectAmount(), EPS);
        assertEquals(6.0, t.resolve().effectAmount(), EPS);
    }

    @Test
    void effectWithoutValueIsZero() {
        Template t = new Template(10).put(new EffectBlock("ignite", 1.5));
        assertEquals(0.0, t.effectAmount(), EPS);
    }

    @Test
    void overloadBoundaries() {
        Template t = new Template(10).put(new EffectBlock("damage", 1.0));
        t.put(new ValueBlock(10));
        assertEquals(Overload.NORMAL, t.overload());
        t.put(new ValueBlock(10.0001));
        assertEquals(Overload.DAMAGED, t.overload());
        t.put(new ValueBlock(15));
        assertEquals(Overload.DAMAGED, t.overload());
        t.put(new ValueBlock(15.0001));
        assertEquals(Overload.DESTROYED, t.overload());
    }

    @Test
    void putReplacesSameType() {
        Template t = new Template(5).put(new TriggerBlock("hit")).put(new TriggerBlock("crit"));
        assertEquals("crit", t.trigger().orElseThrow().id());
    }

    @Test
    void clearRemovesBlock() {
        Template t = new Template(5).put(new TriggerBlock("hit")).put(new TargetBlock(Target.VICTIM));
        t.clear(BlockType.TRIGGER);
        assertTrue(t.trigger().isEmpty());
        assertTrue(t.target().isPresent());
    }

    @Test
    void resolvedCarriesTargetAndValue() {
        Template t = new Template(5)
                .put(new TriggerBlock("hit"))
                .put(new EffectBlock("ignite", 1.0))
                .put(new TargetBlock(Target.VICTIM))
                .put(new ValueBlock(3));
        ResolvedTemplate r = t.resolve();
        assertFalse(r.skipped());
        assertEquals(Target.VICTIM, r.target().orElseThrow().target());
        assertEquals(3.0, r.value(), EPS);
        assertEquals(5.0, r.quality(), EPS);
    }

    @Test
    void invalidInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Template(0));
        assertThrows(IllegalArgumentException.class, () -> new Template(-1));
        assertThrows(IllegalArgumentException.class, () -> new Template(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new ValueBlock(-0.1));
        assertThrows(IllegalArgumentException.class, () -> new ValueBlock(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new EffectBlock("x", 0));
        assertThrows(IllegalArgumentException.class, () -> new EffectBlock("x", -1));
        assertThrows(IllegalArgumentException.class, () -> new TriggerBlock(" "));
        assertThrows(NullPointerException.class, () -> new Template(5).put(null));
    }
}
