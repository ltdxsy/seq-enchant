package dev.ltdxsy.seqenchant.registry;

import dev.ltdxsy.seqenchant.core.Block;
import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.Side;
import dev.ltdxsy.seqenchant.core.Target;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.TriggerBlock;
import dev.ltdxsy.seqenchant.core.ValueBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

/**
 * 组块物品的 NBT 读写（custom_data 的 seq_block 键）与显示文本。
 */
public final class BlockItemNbt {
    private static final String KEY = "seq_block";

    private BlockItemNbt() {
    }

    public static void set(ItemStack stack, Block block) {
        NbtCompound root = customRoot(stack);
        root.put(KEY, write(block));
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(root));
    }

    public static Block get(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (comp == null || comp.isEmpty()) {
            return null;
        }
        return comp.copyNbt().getCompound(KEY).map(BlockItemNbt::read).orElse(null);
    }

    public static Text describe(ItemStack stack) {
        Block b = get(stack);
        return b == null ? null : describe(b);
    }

    public static Text describe(Block b) {
        return switch (b) {
            case TriggerBlock t -> Text.literal("触发·" + t.id() + " (" + fmt(t.coefficient()) + ")").formatted(Formatting.YELLOW);
            case EffectBlock e -> Text.literal("效果·" + e.id() + " (" + fmt(e.coefficient()) + ")").formatted(Formatting.AQUA);
            case TargetBlock t -> Text.literal("目标·" + t.target().name()).formatted(Formatting.GREEN);
            case ValueBlock.Constant c -> Text.literal("数值·常量 " + fmt(c.amount())).formatted(Formatting.LIGHT_PURPLE);
            case ValueBlock.StateValue s -> Text.literal("数值·" + s.side().shortName() + "." + s.state()
                    + " (质量 " + fmt(s.quality()) + ")").formatted(Formatting.LIGHT_PURPLE);
        };
    }

    private static NbtCompound write(Block b) {
        NbtCompound n = new NbtCompound();
        switch (b) {
            case TriggerBlock t -> {
                n.putString("type", "trigger");
                n.putString("id", t.id());
                n.putDouble("coeff", t.coefficient());
            }
            case EffectBlock e -> {
                n.putString("type", "effect");
                n.putString("id", e.id());
                n.putDouble("coeff", e.coefficient());
            }
            case TargetBlock t -> {
                n.putString("type", "target");
                n.putString("target", t.target().name());
            }
            case ValueBlock.Constant c -> {
                n.putString("type", "value_const");
                n.putDouble("amount", c.amount());
            }
            case ValueBlock.StateValue s -> {
                n.putString("type", "value_state");
                n.putString("side", s.side().shortName());
                n.putString("state", s.state());
                n.putDouble("quality", s.quality());
            }
        }
        return n;
    }

    private static Block read(NbtCompound n) {
        return switch (n.getString("type", "")) {
            case "trigger" -> new TriggerBlock(n.getString("id", "hit"), n.getDouble("coeff", 1.0));
            case "effect" -> new EffectBlock(n.getString("id", "damage"), n.getDouble("coeff", 1.0));
            case "target" -> new TargetBlock(Target.valueOf(n.getString("target", "VICTIM")));
            case "value_const" -> ValueBlock.constant(n.getDouble("amount", 0.0));
            case "value_state" -> {
                Side side = Side.parse(n.getString("side", "A"));
                yield ValueBlock.stateValue(side == null ? Side.ATTACKER : side,
                        n.getString("state", "hp"), n.getDouble("quality", 10.0));
            }
            default -> null;
        };
    }

    private static NbtCompound customRoot(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        return comp == null ? new NbtCompound() : comp.copyNbt();
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
