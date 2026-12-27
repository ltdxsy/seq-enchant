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

    public static final Item TEMPLATE = Registry.register(
            Registries.ITEM,
            TEMPLATE_KEY,
            new Item(new Item.Settings().registryKey(TEMPLATE_KEY).maxCount(1))
    );

    private ModItems() {
    }

    public static void init() {
    }
}
