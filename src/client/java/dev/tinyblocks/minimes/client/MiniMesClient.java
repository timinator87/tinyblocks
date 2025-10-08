package dev.tinyblocks.minimes.client;

import dev.tinyblocks.minimes.MiniMes;
import dev.tinyblocks.minimes.client.render.MiniBlockEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public final class MiniMesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(MiniMes.MINI_BLOCK_ENTITY, MiniBlockEntityRenderer::new);
        MiniChiselClient.init();
    }
}
