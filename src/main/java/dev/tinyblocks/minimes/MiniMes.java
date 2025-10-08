package dev.tinyblocks.minimes;

import dev.tinyblocks.minimes.block.MiniBlock;
import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
import dev.tinyblocks.minimes.item.MiniBlockItem;
import dev.tinyblocks.minimes.item.MiniChiselItem;
import dev.tinyblocks.minimes.net.NetInit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MiniMes implements ModInitializer {
    public static final String MOD_ID = "minimes";
    public static final Logger LOGGER = LoggerFactory.getLogger(MiniMes.class);

    public static final Block MINI_BLOCK = new MiniBlock(FabricBlockSettings.create().mapColor(MapColor.AIR)
            .nonOpaque().strength(1.0F).dropsNothing());
    public static final BlockEntityType<MiniBlockEntity> MINI_BLOCK_ENTITY =
            Registry.register(Registries.BLOCK_ENTITY_TYPE, id("mini_block"),
                    FabricBlockEntityTypeBuilder.create(MiniBlockEntity::new, MINI_BLOCK).build());

    public static final Item MINI_BLOCK_ITEM = new MiniBlockItem(MINI_BLOCK, new FabricItemSettings().maxCount(1));
    public static final Item MINI_CHISEL_ITEM = new MiniChiselItem(new FabricItemSettings().maxCount(1));

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Mini Mes");

        Registry.register(Registries.BLOCK, id("mini_block"), MINI_BLOCK);
        Registry.register(Registries.ITEM, id("mini_block"), MINI_BLOCK_ITEM);
        Registry.register(Registries.ITEM, id("mini_chisel"), MINI_CHISEL_ITEM);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(MINI_BLOCK_ITEM);
            entries.add(MINI_CHISEL_ITEM);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                MiniMesCommands.register(dispatcher));

        NetInit.init();
    }
}
