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
    }

    @Test
    void effectAmountIsValueTimesCoefficient() {
        Template t = new Template(10).put(new EffectBlock("ignite", 1.5)).put(ValueBlock.constant(4));
        assertEquals(6.0, t.effectAmount(), EPS);
        assertEquals(6.0, t.resolve().effectAmount(), EPS);
    }

    @Test
    void effectWithoutValueIsZero() {
        Template t = new Template(10).put(new EffectBlock("ignite", 1.5));
        assertEquals(0.0, t.effectAmount(), EPS);
    }

    @Test
    void triggerCoefficientScalesNeededCost() {
        Template t = new Template(10)
                .put(new TriggerBlock("crit", 0.5))
                .put(new EffectBlock("ignite", 2.0))
                .put(ValueBlock.constant(4));
        assertEquals(8.0, t.effectAmount(), EPS);
        assertEquals(4.0, t.neededCost(), EPS);
    }

    @Test
    void putReplacesSameType() {
        Template t = new Template(5).put(new TriggerBlock("hit", 1.0)).put(new TriggerBlock("crit", 0.5));
        assertEquals("crit", t.trigger().orElseThrow().id());
    }

    @Test
    void clearRemovesBlock() {
        Template t = new Template(5).put(new TriggerBlock("hit", 1.0)).put(new TargetBlock(Target.VICTIM));
        t.clear(BlockType.TRIGGER);
        assertTrue(t.trigger().isEmpty());
        assertTrue(t.target().isPresent());
    }

    @Test
    void resolvedCarriesTargetAndValue() {
        Template t = new Template(5)
                .put(new TriggerBlock("hit", 1.0))
                .put(new EffectBlock("ignite", 1.0))
                .put(new TargetBlock(Target.VICTIM))
                .put(ValueBlock.constant(3));
        ResolvedTemplate r = t.resolve();
        assertFalse(r.skipped());
        assertEquals(Target.VICTIM, r.target().orElseThrow().target());
        assertEquals(3.0, r.value(), EPS);
        assertEquals(5.0, r.quality(), EPS);
    }

    @Test
    void stateValueResolvesWithContextAndQuality() {
        Context ctx = new Context(20, 20, 30, 15, 20, 5, 0, 0, 0, java.util.Set.of(), java.util.Set.of(), 0);
        Template t = new Template(10)
                .put(new TriggerBlock("hit", 1.0))
                .put(new EffectBlock("ignite", 1.0))
                .put(ValueBlock.stateValue(Side.VICTIM, "hp", 10.0));
        assertEquals(1.5, t.effectAmount(ctx, ValueConfig.DEFAULT), EPS);
        t.put(ValueBlock.stateValue(Side.VICTIM, "max_hp", 10.0));
        assertEquals(2.0, t.effectAmount(ctx, ValueConfig.DEFAULT), EPS);
        t.put(ValueBlock.stateValue(Side.VICTIM, "missing_hp", 20.0));
        assertEquals(1.0, t.effectAmount(ctx, ValueConfig.DEFAULT), EPS);
        t.put(ValueBlock.stateValue(Side.ATTACKER, "exp_level", 10.0));
        assertEquals(30.0, t.effectAmount(ctx, ValueConfig.DEFAULT), EPS);
    }

    @Test
    void invalidStateValueRejected() {
        assertThrows(IllegalArgumentException.class, () -> ValueBlock.stateValue(Side.VICTIM, "hp", 0));
        assertThrows(IllegalArgumentException.class, () -> ValueBlock.stateValue(Side.VICTIM, " ", 10));
        assertThrows(NullPointerException.class, () -> ValueBlock.stateValue(null, "hp", 10));
    }

    @Test
    void stateTransitions() {
        Template t = new Template(5);
        assertEquals(TemplateState.NORMAL, t.state());
        assertTrue(t.queryable());
        t.markDamaged();
        assertEquals(TemplateState.DAMAGED, t.state());
        assertFalse(t.queryable());
        t.markRepaired();
        assertEquals(TemplateState.NORMAL, t.state());
        t.markDestroyed();
        assertEquals(TemplateState.DESTROYED, t.state());
        t.markDamaged();
        assertEquals(TemplateState.DESTROYED, t.state());
    }

    @Test
    void offhandEffectsScaleWithMaxStack() {
        Context fullStack = new Context(0, 0, 0, 0, 0, 0, 0, 0, 0, java.util.Set.of(), java.util.Set.of(), 64);
        Context sixteen = new Context(0, 0, 0, 0, 0, 0, 0, 0, 0, java.util.Set.of(), java.util.Set.of(), 16);
        Context unstackable = new Context(0, 0, 0, 0, 0, 0, 0, 0, 0, java.util.Set.of(), java.util.Set.of(), 1);
        Template t = new Template(10)
                .put(new TriggerBlock("hit", 1.0))
                .put(new EffectBlock("use_offhand", 1.0))
                .put(ValueBlock.constant(1));
        assertEquals(1.0, t.effectAmount(fullStack, ValueConfig.DEFAULT), EPS);
        assertEquals(4.0, t.effectAmount(sixteen, ValueConfig.DEFAULT), EPS);
        assertEquals(64.0, t.effectAmount(unstackable, ValueConfig.DEFAULT), EPS);
        assertEquals(64.0, t.neededCost(unstackable, ValueConfig.DEFAULT), EPS);

        Template give = new Template(10)
                .put(new TriggerBlock("hit", 1.0))
                .put(new EffectBlock("give_item_mainhand", 1.0))
                .put(ValueBlock.constant(1));
        assertEquals(64.0, give.effectAmount(unstackable, ValueConfig.DEFAULT), EPS);

        Template giveOff = new Template(10)
                .put(new TriggerBlock("hit", 1.0))
                .put(new EffectBlock("give_item_offhand", 1.0))
                .put(ValueBlock.constant(1));
        assertEquals(64.0, giveOff.effectAmount(unstackable, ValueConfig.DEFAULT), EPS);

        Template damage = new Template(10)
                .put(new TriggerBlock("hit", 1.0))
                .put(new EffectBlock("damage", 1.0))
                .put(ValueBlock.constant(1));
        assertEquals(1.0, damage.effectAmount(unstackable, ValueConfig.DEFAULT), EPS);
    }

    @Test
    void invalidInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Template(0));
        assertThrows(IllegalArgumentException.class, () -> new Template(-1));
        assertThrows(IllegalArgumentException.class, () -> new Template(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> ValueBlock.constant(-0.1));
        assertThrows(IllegalArgumentException.class, () -> ValueBlock.constant(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new EffectBlock("x", 0));
        assertThrows(IllegalArgumentException.class, () -> new EffectBlock("x", -1));
        assertThrows(IllegalArgumentException.class, () -> new TriggerBlock(" ", 1.0));
        assertThrows(IllegalArgumentException.class, () -> new TriggerBlock("x", 1.5));
        assertThrows(IllegalArgumentException.class, () -> new TriggerBlock("x", -0.1));
        assertThrows(NullPointerException.class, () -> new Template(5).put(null));
    }
}
