package dev.ltdxsy.seqenchant.ui;

import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TemplateState;
import dev.ltdxsy.seqenchant.core.ValueBlock;
import dev.ltdxsy.seqenchant.registry.TemplateNbt;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Locale;

/**
 * 客户端 tooltip：
 * - 模板物品：直接显示四框、质量、状态、效果量/费用；
 * - 带序列附魔槽的物品：显示槽内各模板。
 */
public final class SeqEnchantClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            Template template = TemplateNbt.getTemplate(stack);
            if (template != null) {
                addTemplateTooltip(lines, template, "");
                return;
            }
            SequenceSlot slot = TemplateNbt.getSlot(stack);
            if (slot.size() == 0) {
                return;
            }
            lines.add(Text.literal("序列附魔（" + slot.size() + " 个模板）").formatted(Formatting.LIGHT_PURPLE));
            for (int i = 0; i < slot.size(); i++) {
                addTemplateTooltip(lines, slot.templates().get(i), " #" + i + " ");
            }
        });
    }

    private static void addTemplateTooltip(List<Text> lines, Template t, String prefix) {
        Formatting c = color(t.state());
        lines.add(Text.literal(prefix + "触发=" + triggerText(t) + " 效果=" + effectText(t)).formatted(c));
        lines.add(Text.literal(prefix + "目标=" + targetText(t) + " 数值=" + valueText(t)).formatted(c));
        lines.add(Text.literal(prefix + "质量=" + fmt(t.quality()) + " 状态=" + t.state().name()).formatted(c));
        boolean variable = t.value().map(v -> v instanceof ValueBlock.StateValue).orElse(false);
        String amount = variable ? "随上下文" : fmt(t.effectAmount());
        String cost = variable ? "随上下文" : fmt(t.neededCost());
        lines.add(Text.literal(prefix + "效果量=" + amount + " 费用=" + cost).formatted(c));
    }

    private static Formatting color(TemplateState state) {
        return switch (state) {
            case NORMAL -> Formatting.GRAY;
            case DAMAGED -> Formatting.RED;
            case DESTROYED -> Formatting.DARK_RED;
        };
    }

    private static String triggerText(Template t) {
        return t.trigger().map(b -> b.id() + "(" + fmt(b.coefficient()) + ")").orElse("空");
    }

    private static String effectText(Template t) {
        return t.effect().map(b -> b.id() + "(" + fmt(b.coefficient()) + ")").orElse("空");
    }

    private static String targetText(Template t) {
        return t.target().map(b -> b.target().name()).orElse("空");
    }

    private static String valueText(Template t) {
        return t.value().map(SeqEnchantClient::describeValue).orElse("0");
    }

    private static String describeValue(ValueBlock b) {
        if (b instanceof ValueBlock.Constant c) {
            return fmt(c.amount());
        }
        ValueBlock.StateValue s = (ValueBlock.StateValue) b;
        return s.side().shortName() + "." + s.state() + "(质量 " + fmt(s.quality()) + ")";
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
