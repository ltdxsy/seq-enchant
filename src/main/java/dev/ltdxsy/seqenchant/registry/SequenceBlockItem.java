package dev.ltdxsy.seqenchant.registry;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * 组块物品（触发条件 / 效果 / 目标 / 数值四类共用），具体内容存在 custom_data 的 seq_block 里，
 * 名称按内容显示。
 */
public final class SequenceBlockItem extends Item {
    public SequenceBlockItem(Settings settings) {
        super(settings);
    }

    @Override
    public Text getName(ItemStack stack) {
        Text described = BlockItemNbt.describe(stack);
        return described != null ? described : super.getName(stack);
    }
}
