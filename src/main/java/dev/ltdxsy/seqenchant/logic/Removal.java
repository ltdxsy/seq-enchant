package dev.ltdxsy.seqenchant.logic;

import dev.ltdxsy.seqenchant.core.Template;

import java.util.Objects;

/**
 * 去除模板的经验消耗：按模板质量与损坏状态计算；非完全损坏的模板也可以去除。
 */
public final class Removal {
    private Removal() {
    }

    public static double cost(Template template, RemovalConfig config) {
        Objects.requireNonNull(template, "template");
        Objects.requireNonNull(config, "config");
        double base = config.baseCost() + config.perQuality() * template.quality();
        double multiplier = switch (template.state()) {
            case NORMAL -> config.normalMultiplier();
            case DAMAGED -> config.damagedMultiplier();
            case DESTROYED -> config.destroyedMultiplier();
        };
        return base * multiplier;
    }
}
