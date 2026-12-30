package dev.ltdxsy.seqenchant.mixin;

import dev.ltdxsy.seqenchant.core.Block;
import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TriggerBlock;
import dev.ltdxsy.seqenchant.core.ValueBlock;
import dev.ltdxsy.seqenchant.registry.BlockItemNbt;
import dev.ltdxsy.seqenchant.registry.ModItems;
import dev.ltdxsy.seqenchant.registry.TemplateNbt;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 铁砧融合：左槽模板 + 右槽组块 → 新模板（把组块装进对应框）。
 * 对应框已有组块时不能装入（不出结果）。
 */
@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin {
    @Shadow
    @Final
    protected Inventory input;

    @Shadow
    @Final
    protected CraftingResultInventory output;

    @Shadow
    @Final
    private Property levelCost;

    @Shadow
    private int repairItemUsage;

    @Inject(method = "updateResult", at = @At("RETURN"))
    private void seqEnchant$combineBlockIntoTemplate(CallbackInfo ci) {
        ItemStack base = input.getStack(0);
        ItemStack addition = input.getStack(1);
        if (base.isEmpty() || addition.isEmpty() || !base.isOf(ModItems.TEMPLATE)) {
            return;
        }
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
        output.setStack(0, result);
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
