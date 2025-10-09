package com.minimes.registry;

import com.minimes.MiniMes;
import com.minimes.block.entity.MiniMesBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Registers MiniMes block entity types.
 */
public final class MiniMesBlockEntityTypes {
    public static final BlockEntityType<MiniMesBlockEntity> MINIMES_BLOCK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            MiniMes.id("minimes_block"),
            FabricBlockEntityTypeBuilder.create(MiniMesBlockEntity::new, MiniMesBlocks.MINIMES_BLOCK).build());

    private MiniMesBlockEntityTypes() {
    }

    public static void init() {
        // Trigger static initialisation
    }
}
