package dev.ltdxsy.seqenchant.registry;

import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.Side;
import dev.ltdxsy.seqenchant.core.Target;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TriggerBlock;
import dev.ltdxsy.seqenchant.core.ValueBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

/**
 * 模板与序列附魔槽的 NBT 读写（存在物品的 minecraft:custom_data 里）。
 * 键：seq_template（模板）、seq_slot（模板列表）。
 */
public final class TemplateNbt {
    private static final String TEMPLATE_KEY = "seq_template";
    private static final String SLOT_KEY = "seq_slot";

    private TemplateNbt() {
    }

    public static NbtCompound writeTemplate(Template t) {
        NbtCompound n = new NbtCompound();
        n.putDouble("quality", t.quality());
        n.putString("state", t.state().name());
        t.trigger().ifPresent(b -> {
            n.putString("trigger_id", b.id());
            n.putDouble("trigger_coeff", b.coefficient());
        });
        t.effect().ifPresent(b -> {
            n.putString("effect_id", b.id());
            n.putDouble("effect_coeff", b.coefficient());
        });
        t.target().ifPresent(b -> n.putString("target", b.target().name()));
        t.value().ifPresent(b -> {
            if (b instanceof ValueBlock.Constant c) {
                n.putDouble("value", c.amount());
            } else if (b instanceof ValueBlock.StateValue s) {
                n.putString("value_side", s.side().shortName());
                n.putString("value_state", s.state());
                n.putDouble("value_quality", s.quality());
            }
        });
        return n;
    }

    public static Template readTemplate(NbtCompound n) {
        Template t = new Template(n.getDouble("quality", 10.0));
        if (n.contains("trigger_id")) {
            t.put(new TriggerBlock(n.getString("trigger_id", "hit"), n.getDouble("trigger_coeff", 1.0)));
        }
        if (n.contains("effect_id")) {
            t.put(new EffectBlock(n.getString("effect_id", "damage"), n.getDouble("effect_coeff", 1.0)));
        }
        if (n.contains("target")) {
            t.put(new TargetBlock(Target.valueOf(n.getString("target", "VICTIM"))));
        }
        if (n.contains("value_state")) {
            Side side = Side.parse(n.getString("value_side", "A"));
            t.put(ValueBlock.stateValue(
                    side == null ? Side.ATTACKER : side,
                    n.getString("value_state", "hp"),
                    n.getDouble("value_quality", 10.0)));
        } else if (n.contains("value")) {
            t.put(ValueBlock.constant(n.getDouble("value", 0.0)));
        }
        switch (n.getString("state", "NORMAL")) {
            case "DAMAGED" -> t.markDamaged();
            case "DESTROYED" -> t.markDestroyed();
            default -> {
            }
        }
        return t;
    }

    public static Template getTemplate(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (comp == null || comp.isEmpty()) {
            return null;
        }
        return comp.copyNbt().getCompound(TEMPLATE_KEY).map(TemplateNbt::readTemplate).orElse(null);
    }

    public static void setTemplate(ItemStack stack, Template template) {
        NbtCompound root = customRoot(stack);
        root.put(TEMPLATE_KEY, writeTemplate(template));
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(root));
    }

    public static SequenceSlot getSlot(ItemStack stack) {
        SequenceSlot slot = new SequenceSlot();
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (comp == null || comp.isEmpty()) {
            return slot;
        }
        comp.copyNbt().getList(SLOT_KEY).ifPresent(list -> {
            for (int i = 0; i < list.size(); i++) {
                slot.add(readTemplate(list.getCompoundOrEmpty(i)));
            }
        });
        return slot;
    }

    public static void setSlot(ItemStack stack, SequenceSlot slot) {
        NbtCompound root = customRoot(stack);
        NbtList list = new NbtList();
        for (Template t : slot.templates()) {
            list.add(writeTemplate(t));
        }
        root.put(SLOT_KEY, list);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(root));
        if (slot.templates().isEmpty()) {
            stack.remove(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
        } else {
            stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
    }

    private static NbtCompound customRoot(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        return comp == null ? new NbtCompound() : comp.copyNbt();
    }
}
