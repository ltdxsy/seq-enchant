package dev.ltdxsy.seqenchant.mixin;

import dev.ltdxsy.seqenchant.core.Block;
import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TriggerBlock;
import dev.ltdxsy.seqenchant.core.ValueBlock;
import dev.ltdxsy.seqenchant.registry.BlockItemNbt;
import dev.ltdxsy.seqenchant.registry.ModItems;
import dev.ltdxsy.seqenchant.registry.TemplateNbt;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 铁砧融合：左槽模板 + 右槽组块 → 新模板（把组块装进对应框）。
 * 对应框已有组块时不能装入（不出结果）。
 * 输入/输出槽用 ScreenHandler.getSlot（0/1 输入、2 输出），不 shadow 父类字段。
 */
@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin {
    @Shadow
    @Final
    private Property levelCost;

    @Shadow
    private int repairItemUsage;

    @Inject(method = "updateResult", at = @At("RETURN"))
    private void seqEnchant$combineBlockIntoTemplate(CallbackInfo ci) {
        ScreenHandler handler = (ScreenHandler) (Object) this;
        ItemStack base = handler.getSlot(0).getStack();
        ItemStack addition = handler.getSlot(1).getStack();
        if (base.isEmpty() || addition.isEmpty()) {
            return;
        }
        if (base.isOf(ModItems.TEMPLATE)) {
            combineBlockIntoTemplate(handler, base, addition);
            return;
        }
        attachTemplateToItem(handler, base, addition);
    }

    /** 左槽模板 + 右槽组块 → 装框后的新模板；对应框已有组块则不出结果。 */
    private void combineBlockIntoTemplate(ScreenHandler handler, ItemStack base, ItemStack addition) {
        Block block = BlockItemNbt.get(addition);
        if (block == null) {
            return;
        }
        Template template = TemplateNbt.getTemplate(base);
        if (template == null || !canPut(template, block)) {
            return;
        }
        template.put(block);
        ItemStack result = new ItemStack(ModItems.TEMPLATE);
        TemplateNbt.setTemplate(result, template);
        handler.getSlot(2).setStack(result);
        levelCost.set(1);
        repairItemUsage = 1;
    }

    /** 左槽武器/物品（单个、非模板/组块）+ 右槽模板 → 带序列附魔槽的物品（模板追加到槽末尾）。 */
    private void attachTemplateToItem(ScreenHandler handler, ItemStack base, ItemStack addition) {
        Template added = TemplateNbt.getTemplate(addition);
        if (added == null || base.getCount() != 1 || BlockItemNbt.get(base) != null) {
            return;
        }
        SequenceSlot slot = TemplateNbt.getSlot(base);
        slot.add(added);
        ItemStack result = base.copy();
        TemplateNbt.setSlot(result, slot);
        handler.getSlot(2).setStack(result);
        levelCost.set(1);
        repairItemUsage = 1;
    }

    private static boolean canPut(Template template, Block block) {
        return switch (block) {
            case TriggerBlock b -> template.trigger().isEmpty();
            case EffectBlock b -> template.effect().isEmpty();
            case TargetBlock b -> template.target().isEmpty();
            case ValueBlock b -> template.value().isEmpty();
        };
    }
}
