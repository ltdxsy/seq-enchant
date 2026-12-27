package dev.ltdxsy.seqenchant.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SequenceSlotTest {
    private static Template withTrigger(String trigger) {
        return new Template(5).put(new TriggerBlock(trigger, 1.0));
    }

    private static List<String> triggers(SequenceSlot slot) {
        return slot.templates().stream()
                .map(t -> t.trigger().orElseThrow().id())
                .toList();
    }

    @Test
    void orderPreserved() {
        SequenceSlot slot = new SequenceSlot()
                .add(withTrigger("a"))
                .add(withTrigger("b"))
                .add(withTrigger("c"));
        assertEquals(List.of("a", "b", "c"), triggers(slot));
    }

    @Test
    void insertAtPosition() {
        SequenceSlot slot = new SequenceSlot()
                .add(withTrigger("a"))
                .add(withTrigger("c"))
                .insert(1, withTrigger("b"));
        assertEquals(List.of("a", "b", "c"), triggers(slot));
    }

    @Test
    void moveReorders() {
        SequenceSlot slot = new SequenceSlot()
                .add(withTrigger("a"))
                .add(withTrigger("b"))
                .add(withTrigger("c"))
                .move(0, 2);
        assertEquals(List.of("b", "c", "a"), triggers(slot));
    }

    @Test
    void removeReturnsTemplate() {
        SequenceSlot slot = new SequenceSlot()
                .add(withTrigger("a"))
                .add(withTrigger("b"));
        Template removed = slot.remove(0);
        assertEquals("a", removed.trigger().orElseThrow().id());
        assertEquals(List.of("b"), triggers(slot));
        assertEquals(1, slot.size());
    }

    @Test
    void viewIsUnmodifiable() {
        SequenceSlot slot = new SequenceSlot().add(withTrigger("a"));
        assertThrows(UnsupportedOperationException.class, () -> slot.templates().add(withTrigger("b")));
    }

    @Test
    void removeDestroyedOnlyRemovesDestroyed() {
        Template normal = withTrigger("a");
        Template destroyed = withTrigger("b");
        destroyed.markDestroyed();
        SequenceSlot slot = new SequenceSlot().add(normal).add(destroyed);
        assertThrows(IllegalStateException.class, () -> slot.removeDestroyed(0));
        Template removed = slot.removeDestroyed(1);
        assertEquals(TemplateState.DESTROYED, removed.state());
        assertEquals(1, slot.size());
    }

    @Test
    void slotAllowsMultipleEffectBlocks() {
        SequenceSlot slot = new SequenceSlot()
                .add(new Template(5).put(new EffectBlock("ignite", 1.0)))
                .add(new Template(5).put(new EffectBlock("knockback", 1.0)));
        assertEquals(2, slot.size());
        assertEquals("ignite", slot.templates().get(0).effect().orElseThrow().id());
        assertEquals("knockback", slot.templates().get(1).effect().orElseThrow().id());
    }
}
