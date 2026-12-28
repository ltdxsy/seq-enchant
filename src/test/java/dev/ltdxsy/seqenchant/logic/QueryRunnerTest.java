package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Context;
import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.Overload;
import dev.ltdxsy.seqenchant.core.Side;
import dev.ltdxsy.seqenchant.core.ValueConfig;
import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.Target;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TemplateState;
import dev.ltdxsy.seqenchant.core.TriggerBlock;
import dev.ltdxsy.seqenchant.core.ValueBlock;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryRunnerTest {
    private static final double EPS = 1e-9;
    private static final Predicate<TriggerBlock> HIT_FIRES = tb -> tb.id().equals("hit");

    private static Template template(String trigger, double triggerCoef, String effect, double effectCoef,
                                     Target target, double value, double quality) {
        Template t = new Template(quality);
        if (trigger != null) {
            t.put(new TriggerBlock(trigger, triggerCoef));
        }
        if (effect != null) {
            t.put(new EffectBlock(effect, effectCoef));
        }
        if (target != null) {
            t.put(new TargetBlock(target));
        }
        if (value >= 0) {
            t.put(ValueBlock.constant(value));
        }
        return t;
    }

    @Test
    void walksInOrderAndDeductsSharedPool() {
        SequenceSlot slot = new SequenceSlot()
                .add(template("hit", 1.0, "ignite", 1.0, Target.VICTIM, 4, 10))
                .add(template("hit", 1.0, "ignite", 1.0, Target.VICTIM, 6, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(2, out.size());
        assertEquals(TemplateOutcome.Kind.SETTLED, out.get(0).kind());
        assertEquals(4, out.get(0).consumed(), EPS);
        assertTrue(out.get(0).executed());
        assertEquals(6, out.get(1).consumed(), EPS);
        assertTrue(out.get(1).executed());
    }

    @Test
    void skipsWhenTriggerDoesNotFire() {
        SequenceSlot slot = new SequenceSlot()
                .add(template("crit", 0.5, "ignite", 1.0, Target.VICTIM, 4, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(TemplateOutcome.Kind.SKIPPED, out.get(0).kind());
        assertEquals(0, out.get(0).consumed(), EPS);
        assertFalse(out.get(0).executed());
    }

    @Test
    void skipsEmptyTrigger() {
        SequenceSlot slot = new SequenceSlot()
                .add(template(null, 1.0, "ignite", 1.0, Target.VICTIM, 4, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(TemplateOutcome.Kind.SKIPPED, out.get(0).kind());
    }

    @Test
    void noopWhenNoEffectOrNoTarget() {
        SequenceSlot slot = new SequenceSlot()
                .add(template("hit", 1.0, "ignite", 1.0, null, 4, 10))
                .add(template("hit", 1.0, null, 1.0, Target.VICTIM, 4, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(TemplateOutcome.Kind.NOOP, out.get(0).kind());
        assertEquals(TemplateOutcome.Kind.NOOP, out.get(1).kind());
        assertEquals(0, out.get(0).consumed(), EPS);
        assertEquals(0, out.get(1).consumed(), EPS);
    }

    @Test
    void damagedTemplateStillExecutes() {
        SequenceSlot slot = new SequenceSlot()
                .add(template("hit", 1.0, "damage", 1.0, Target.VICTIM, 12, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(Overload.DAMAGED, out.get(0).overload());
        assertTrue(out.get(0).executed());
        assertEquals(12, out.get(0).consumed(), EPS);
    }

    @Test
    void destroyedTemplateDoesNotExecute() {
        SequenceSlot slot = new SequenceSlot()
                .add(template("hit", 1.0, "damage", 1.0, Target.VICTIM, 16, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(Overload.DESTROYED, out.get(0).overload());
        assertFalse(out.get(0).executed());
        assertEquals(16, out.get(0).consumed(), EPS);
    }

    @Test
    void poolExhaustionStopsLaterTemplates() {
        SequenceSlot slot = new SequenceSlot()
                .add(template("hit", 1.0, "ignite", 1.0, Target.VICTIM, 8, 10))
                .add(template("hit", 1.0, "ignite", 1.0, Target.VICTIM, 4, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 5, HIT_FIRES);
        assertEquals(5, out.get(0).consumed(), EPS);
        assertEquals(Overload.NORMAL, out.get(0).overload());
        assertFalse(out.get(0).executed());
        assertEquals(0, out.get(1).consumed(), EPS);
        assertFalse(out.get(1).executed());
    }

    @Test
    void triggerCoefficientScalesNeededCost() {
        SequenceSlot slot = new SequenceSlot()
                .add(template("crit", 0.5, "ignite", 2.0, Target.VICTIM, 4, 10));
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, tb -> tb.id().equals("crit"));
        assertEquals(4, out.get(0).consumed(), EPS);
        assertTrue(out.get(0).executed());
    }

    @Test
    void damagedTemplateIsSkippedOnNextRun() {
        Template t = template("hit", 1.0, "damage", 1.0, Target.VICTIM, 12, 10);
        SequenceSlot slot = new SequenceSlot().add(t);
        List<TemplateOutcome> first = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(Overload.DAMAGED, first.get(0).overload());
        assertTrue(first.get(0).executed());
        assertEquals(TemplateState.DAMAGED, t.state());
        List<TemplateOutcome> second = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(TemplateOutcome.Kind.DISABLED, second.get(0).kind());
        assertEquals(0, second.get(0).consumed(), EPS);
    }

    @Test
    void destroyedTemplateIsSkippedOnNextRun() {
        Template t = template("hit", 1.0, "damage", 1.0, Target.VICTIM, 16, 10);
        SequenceSlot slot = new SequenceSlot().add(t);
        List<TemplateOutcome> first = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(Overload.DESTROYED, first.get(0).overload());
        assertFalse(first.get(0).executed());
        assertEquals(TemplateState.DESTROYED, t.state());
        List<TemplateOutcome> second = QueryRunner.run(slot, 100, HIT_FIRES);
        assertEquals(TemplateOutcome.Kind.DISABLED, second.get(0).kind());
    }

    @Test
    void stateTriggerAndVariableValue() {
        Template t = new Template(10)
                .put(new TriggerBlock("V.poisoned", 1.0))
                .put(new EffectBlock("ignite", 1.0))
                .put(new TargetBlock(Target.VICTIM))
                .put(ValueBlock.stateValue(Side.VICTIM, "max_hp", 10.0));
        SequenceSlot slot = new SequenceSlot().add(t);
        Context poisoned = new Context(20, 20, 0, 10, 20, 0, 0, 0, 0, java.util.Set.of(), java.util.Set.of("poisoned"), 0);
        Context healthy = new Context(20, 20, 0, 10, 20, 0, 0, 0, 0, java.util.Set.of(), java.util.Set.of(), 0);
        List<TemplateOutcome> out = QueryRunner.run(slot, 100, TriggerEvaluator.predicate(java.util.Set.of("hit"), poisoned), poisoned, ValueConfig.DEFAULT);
        assertEquals(TemplateOutcome.Kind.SETTLED, out.get(0).kind());
        assertEquals(2.0, out.get(0).consumed(), EPS);
        assertTrue(out.get(0).executed());
        List<TemplateOutcome> out2 = QueryRunner.run(slot, 100, TriggerEvaluator.predicate(java.util.Set.of("hit"), healthy), healthy, ValueConfig.DEFAULT);
        assertEquals(TemplateOutcome.Kind.SKIPPED, out2.get(0).kind());
    }

    @Test
    void invalidPoolRejected() {
        SequenceSlot slot = new SequenceSlot();
        assertThrows(IllegalArgumentException.class, () -> QueryRunner.run(slot, -1, HIT_FIRES));
    }
}
