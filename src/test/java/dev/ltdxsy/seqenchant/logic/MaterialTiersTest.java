package dev.ltdxsy.seqenchant.logic;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaterialTiersTest {
    @Test
    void picksHighestTierAtOrBelowQuality() {
        assertEquals("minecraft:iron_block", MaterialTiers.requiredFor(0, MaterialTiers.DEFAULT).materialId());
        assertEquals("minecraft:gold_block", MaterialTiers.requiredFor(15, MaterialTiers.DEFAULT).materialId());
        assertEquals("minecraft:diamond_block", MaterialTiers.requiredFor(25, MaterialTiers.DEFAULT).materialId());
        assertEquals("minecraft:netherite_ingot", MaterialTiers.requiredFor(35, MaterialTiers.DEFAULT).materialId());
        assertEquals("seq-enchant:template", MaterialTiers.requiredFor(45, MaterialTiers.DEFAULT).materialId());
        assertEquals("minecraft:heavy_core", MaterialTiers.requiredFor(55, MaterialTiers.DEFAULT).materialId());
        assertEquals("minecraft:conduit", MaterialTiers.requiredFor(65, MaterialTiers.DEFAULT).materialId());
        assertEquals("minecraft:nether_star", MaterialTiers.requiredFor(75, MaterialTiers.DEFAULT).materialId());
        assertEquals("minecraft:nether_star", MaterialTiers.requiredFor(1000, MaterialTiers.DEFAULT).materialId());
    }

    @Test
    void invalidInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> MaterialTiers.requiredFor(10, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new MaterialTier(" ", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new MaterialTier("x", -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new MaterialTier("x", 0, 0));
    }
}
