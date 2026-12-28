package dev.ltdxsy.seqenchant.core;

import java.util.Locale;

public enum Side {
    ATTACKER,
    VICTIM;

    public String shortName() {
        return this == ATTACKER ? "A" : "V";
    }

    /** 解析 "A"/"ATTACKER"、"V"/"VICTIM"；无法解析返回 null。 */
    public static Side parse(String raw) {
        String s = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        return switch (s) {
            case "A", "ATTACKER" -> ATTACKER;
            case "V", "VICTIM" -> VICTIM;
            default -> null;
        };
    }
}
