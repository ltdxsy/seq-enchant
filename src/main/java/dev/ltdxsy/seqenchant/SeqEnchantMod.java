package dev.ltdxsy.seqenchant;

import dev.ltdxsy.seqenchant.registry.ModItems;
import dev.ltdxsy.seqenchant.ui.HitHandler;
import dev.ltdxsy.seqenchant.ui.SeqEnchantCommands;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SeqEnchantMod implements ModInitializer {
    public static final String MOD_ID = "seq-enchant";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.init();
        SeqEnchantCommands.register();
        HitHandler.register();
        LOGGER.info("{} initialized", MOD_ID);
    }
}
