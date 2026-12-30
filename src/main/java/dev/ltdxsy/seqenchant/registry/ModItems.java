package dev.ltdxsy.seqenchant.registry;

import dev.ltdxsy.seqenchant.SeqEnchantMod;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final RegistryKey<Item> TEMPLATE_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SeqEnchantMod.MOD_ID, "template"));
    public static final RegistryKey<Item> TRIGGER_BLOCK_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SeqEnchantMod.MOD_ID, "trigger_block"));
    public static final RegistryKey<Item> EFFECT_BLOCK_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SeqEnchantMod.MOD_ID, "effect_block"));
    public static final RegistryKey<Item> TARGET_BLOCK_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SeqEnchantMod.MOD_ID, "target_block"));
    public static final RegistryKey<Item> VALUE_BLOCK_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SeqEnchantMod.MOD_ID, "value_block"));

    public static final Item TEMPLATE = Registry.register(
            Registries.ITEM,
            TEMPLATE_KEY,
            new Item(new Item.Settings().registryKey(TEMPLATE_KEY).maxCount(1))
    );
    public static final Item TRIGGER_BLOCK = Registry.register(
            Registries.ITEM,
            TRIGGER_BLOCK_KEY,
            new SequenceBlockItem(new Item.Settings().registryKey(TRIGGER_BLOCK_KEY))
    );
    public static final Item EFFECT_BLOCK = Registry.register(
            Registries.ITEM,
            EFFECT_BLOCK_KEY,
            new SequenceBlockItem(new Item.Settings().registryKey(EFFECT_BLOCK_KEY))
    );
    public static final Item TARGET_BLOCK = Registry.register(
            Registries.ITEM,
            TARGET_BLOCK_KEY,
            new SequenceBlockItem(new Item.Settings().registryKey(TARGET_BLOCK_KEY))
    );
    public static final Item VALUE_BLOCK = Registry.register(
            Registries.ITEM,
            VALUE_BLOCK_KEY,
            new SequenceBlockItem(new Item.Settings().registryKey(VALUE_BLOCK_KEY))
    );

    private ModItems() {
    }

    public static void init() {
    }
}
