package com.minimes;

import com.minimes.block.MiniMesBlock;
import com.minimes.block.entity.MiniMesBlockEntity;
import net.fabricmc.api.ModInitializer;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the MiniMes mod. This class wires together the server side
 * registration for the MiniMes block and its block entity type.
 */
public final class MiniMesMod implements ModInitializer {
    public static final String MOD_ID = "minimes";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Utility method for creating identifiers within the MiniMes namespace. */
    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        MiniMesBlock.register();
        MiniMesBlockEntity.register();

        LOGGER.info("MiniMes initialized: ready to store voxel subdivisions.");
    }

    /**
     * Registers a block together with its item form using the supplied path and
     * settings. Helper used by the block bootstrap.
     */
    public static Block registerBlockWithItem(String path, Block block, Item.Settings settings) {
        Identifier identifier = id(path);
        Registry.register(Registries.BLOCK, identifier, block);
        Registry.register(Registries.ITEM, identifier, new BlockItem(block, settings));
        return block;
    }

    private MiniMesMod() {
    }
}
