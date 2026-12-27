package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Template;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RemovalTest {
    private static final double EPS = 1e-9;

    @Test
    void costDependsOnQualityAndState() {
        Template t = new Template(10);
        assertEquals(11.0, Removal.cost(t, RemovalConfig.DEFAULT), EPS);
        t.markDamaged();
        assertEquals(13.75, Removal.cost(t, RemovalConfig.DEFAULT), EPS);
        t.markDestroyed();
        assertEquals(16.5, Removal.cost(t, RemovalConfig.DEFAULT), EPS);
    }

    @Test
    void customConfig() {
        RemovalConfig config = new RemovalConfig(2.0, 0.5, 1.0, 2.0, 3.0);
        Template t = new Template(10);
        assertEquals(7.0, Removal.cost(t, config), EPS);
        t.markDamaged();
        assertEquals(14.0, Removal.cost(t, config), EPS);
    }

    @Test
    void invalidConfigRejected() {
        assertThrows(IllegalArgumentException.class, () -> new RemovalConfig(-1, 1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new RemovalConfig(1, -1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new RemovalConfig(1, 1, 0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new RemovalConfig(1, 1, 1, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new RemovalConfig(1, 1, 1, 1, 0));
    }
}
