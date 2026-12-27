package dev.ltdxsy.seqenchant.logic;

import java.util.Objects;

/**
 * 修复/升级材料档位：质量达到 minQuality 时使用该材料，数量 count。
 */
public record MaterialTier(String materialId, double minQuality, int count) {
    public MaterialTier {
        Objects.requireNonNull(materialId, "materialId");
        if (materialId.isBlank()) {
            throw new IllegalArgumentException("materialId must not be blank");
        }
        if (!(minQuality >= 0) || Double.isInfinite(minQuality)) {
            throw new IllegalArgumentException("minQuality must be finite and >= 0");
        }
        if (count < 1) {
            throw new IllegalArgumentException("count must be >= 1");
        }
    }
}
