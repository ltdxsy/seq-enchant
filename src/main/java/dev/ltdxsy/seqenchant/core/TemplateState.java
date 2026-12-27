package dev.ltdxsy.seqenchant.core;

public enum TemplateState {
    NORMAL,
    /** 损坏：本次生效后停询该模板，直到修复 */
    DAMAGED,
    /** 完全损坏：本次不生效，仍占槽位，需特定方法去除 */
    DESTROYED
}
