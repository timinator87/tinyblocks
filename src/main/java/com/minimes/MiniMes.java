package com.minimes;

import com.minimes.registry.MiniMesBlockEntityTypes;
import com.minimes.registry.MiniMesBlocks;
import com.minimes.registry.MiniMesItems;
import com.minimes.registry.MiniMesNetworking;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the MiniMes mod. This class wires together the core registries
 * and exposes a convenient identifier helper for the rest of the code base.
 */
public final class MiniMes implements ModInitializer {
    public static final String MOD_ID = "minimes";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        MiniMesBlocks.init();
        MiniMesItems.init();
        MiniMesBlockEntityTypes.init();
        MiniMesNetworking.init();

        LOGGER.info("Loaded MiniMes core systems");
    }
}
