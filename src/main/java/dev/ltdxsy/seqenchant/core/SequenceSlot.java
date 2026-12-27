package dev.ltdxsy.seqenchant.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 序列附魔槽：一件武器 1 个，内部按顺序容纳多个模板。
 */
public final class SequenceSlot {
    private final List<Template> templates = new ArrayList<>();

    public SequenceSlot add(Template template) {
        templates.add(Objects.requireNonNull(template, "template"));
        return this;
    }

    public SequenceSlot insert(int index, Template template) {
        templates.add(index, Objects.requireNonNull(template, "template"));
        return this;
    }

    public Template remove(int index) {
        return templates.remove(index);
    }

    /** 完全损坏的模板需用特定方法去除；此方法只允许移除 DESTROYED 状态的模板。 */
    public Template removeDestroyed(int index) {
        Template t = templates.get(index);
        if (t.state() != TemplateState.DESTROYED) {
            throw new IllegalStateException("only destroyed templates can be removed this way");
        }
        return templates.remove(index);
    }

    public SequenceSlot move(int from, int to) {
        Template t = templates.remove(from);
        templates.add(to, t);
        return this;
    }

    public List<Template> templates() {
        return Collections.unmodifiableList(templates);
    }

    public int size() {
        return templates.size();
    }
}
