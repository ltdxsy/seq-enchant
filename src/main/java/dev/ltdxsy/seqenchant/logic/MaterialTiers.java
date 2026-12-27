package dev.ltdxsy.seqenchant.logic;

import java.util.List;
import java.util.Objects;

/**
 * 修复/升级材料档位表（占位值，待调）。
 * 用户暂定材料：铁块、金块、钻石块、下界合金锭/块、到达一定质量的模板、
 * 沉重核心（造重锤的材料）、潮涌核心、下界之星，以及一系列产能很低甚至无法量产的物品。
 */
public final class MaterialTiers {
    private MaterialTiers() {
    }

    public static final List<MaterialTier> DEFAULT = List.of(
            new MaterialTier("minecraft:iron_block", 0, 1),
            new MaterialTier("minecraft:gold_block", 10, 1),
            new MaterialTier("minecraft:diamond_block", 20, 1),
            new MaterialTier("minecraft:netherite_ingot", 30, 1),
            new MaterialTier("seq-enchant:template", 40, 1),
            new MaterialTier("minecraft:heavy_core", 50, 1),
            new MaterialTier("minecraft:conduit", 60, 1),
            new MaterialTier("minecraft:nether_star", 70, 1)
    );

    /** 取 minQuality <= quality 的最高档；低于所有档位时取最低档。 */
    public static MaterialTier requiredFor(double quality, List<MaterialTier> tiers) {
        Objects.requireNonNull(tiers, "tiers");
        if (tiers.isEmpty()) {
            throw new IllegalArgumentException("tiers must not be empty");
        }
        MaterialTier best = null;
        for (MaterialTier t : tiers) {
            if (t.minQuality() <= quality && (best == null || t.minQuality() > best.minQuality())) {
                best = t;
            }
        }
        if (best == null) {
            best = tiers.get(0);
            for (MaterialTier t : tiers) {
                if (t.minQuality() < best.minQuality()) {
                    best = t;
                }
            }
        }
        return best;
    }
}
