package com.minimes.registry;

import com.minimes.MiniMes;
import com.minimes.block.MiniMesBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.MapColor;
import net.minecraft.block.AbstractBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registers MiniMes blocks.
 */
public final class MiniMesBlocks {
    public static final MiniMesBlock MINIMES_BLOCK = register("minimes_block", new MiniMesBlock(AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(2.0F).nonOpaque()));

    private MiniMesBlocks() {
    }

    public static void init() {
        // Trigger static initialisation
    }

    private static MiniMesBlock register(String name, MiniMesBlock block) {
        Identifier id = MiniMes.id(name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(block));
        return block;
    }
}
