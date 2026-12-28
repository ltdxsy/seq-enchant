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

import java.util.Locale;

/**
 * 客户端：在物品 tooltip 上显示序列附魔槽里的模板与状态。
 */
public final class SeqEnchantClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            SequenceSlot slot = TemplateNbt.getSlot(stack);
            if (slot.size() == 0) {
                return;
            }
            lines.add(Text.literal("序列附魔（" + slot.size() + " 个模板）").formatted(Formatting.LIGHT_PURPLE));
            for (int i = 0; i < slot.size(); i++) {
                Template t = slot.templates().get(i);
                lines.add(Text.literal(" #" + i + " " + summary(t)).formatted(color(t.state())));
            }
        });
    }

    private static Formatting color(TemplateState state) {
        return switch (state) {
            case NORMAL -> Formatting.GRAY;
            case DAMAGED -> Formatting.RED;
            case DESTROYED -> Formatting.DARK_RED;
        };
    }

    private static String summary(Template t) {
        return "触发=" + t.trigger().map(b -> b.id() + "(" + fmt(b.coefficient()) + ")").orElse("空")
                + " 效果=" + t.effect().map(b -> b.id() + "(" + fmt(b.coefficient()) + ")").orElse("空")
                + " 目标=" + t.target().map(b -> b.target().name()).orElse("空")
                + " 数值=" + t.value().map(SeqEnchantClient::describeValue).orElse("0")
                + " 质量=" + fmt(t.quality())
                + " [" + t.state().name() + "]";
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
