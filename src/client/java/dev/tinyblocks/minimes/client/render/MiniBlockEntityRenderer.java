package dev.tinyblocks.minimes.client.render;

import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
import dev.tinyblocks.minimes.util.BoxInt;
import dev.tinyblocks.minimes.util.BoxTile;
import dev.tinyblocks.minimes.util.PaletteEntry;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.List;

import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;

public class MiniBlockEntityRenderer implements BlockEntityRenderer<MiniBlockEntity> {
    private final BlockRenderManager blockRenderManager;
    private final BlockColors blockColors;

    public MiniBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.blockRenderManager = MinecraftClient.getInstance().getBlockRenderManager();
        this.blockColors = MinecraftClient.getInstance().getBlockColors();
    }

    @Override
    public void render(MiniBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        if (entity.getWorld() == null) {
            return;
        }
        List<BoxTile> tiles = entity.getTiles();
        if (tiles.isEmpty()) {
            return;
        }
        Random random = Random.create();
        BlockPos origin = entity.getPos();
        int lightmap = WorldRenderer.getLightmapCoordinates(entity.getWorld(), origin);

        for (BoxTile tile : tiles) {
            if (tile.paletteIndex() < 0 || tile.paletteIndex() >= entity.getPalette().size()) {
                continue;
            }
            PaletteEntry entry = entity.getPalette().get(tile.paletteIndex());
            BlockState state = entry.state();
            BakedModel model = blockRenderManager.getModel(state);
            RenderLayer layer = RenderLayers.getBlockLayer(state);
            if (layer == null) {
                continue;
            }
            VertexConsumer consumer = vertexConsumers.getBuffer(layer);
            BoxInt box = tile.box();
            if (!box.isValid()) {
                continue;
            }
            double minX = box.minX() / (double) MiniBlockEntity.GRID;
            double minY = box.minY() / (double) MiniBlockEntity.GRID;
            double minZ = box.minZ() / (double) MiniBlockEntity.GRID;
            double sizeX = (box.maxX() - box.minX()) / (double) MiniBlockEntity.GRID;
            double sizeY = (box.maxY() - box.minY()) / (double) MiniBlockEntity.GRID;
            double sizeZ = (box.maxZ() - box.minZ()) / (double) MiniBlockEntity.GRID;

            matrices.push();
            matrices.translate(minX, minY, minZ);
            matrices.scale((float) sizeX, (float) sizeY, (float) sizeZ);

            long seed = state.getRenderingSeed(BlockPos.ORIGIN);
            renderModel(state, model, entity, matrices, consumer, lightmap, overlay, entry.colorRgba(), tile, tiles, random, seed);

            matrices.pop();
        }
    }

    private void renderModel(BlockState state, BakedModel model, MiniBlockEntity entity, MatrixStack matrices, VertexConsumer consumer, int light, int overlay, int paletteColor, BoxTile tile, List<BoxTile> tiles, Random random, long seed) {
        for (Direction direction : Direction.values()) {
            if (shouldCull(tile, tiles, direction)) {
                continue;
            }
            random.setSeed(seed);
            renderQuads(entity, matrices, consumer, model.getQuads(state, direction, random), paletteColor, light, overlay, state);
        }
        random.setSeed(seed);
        renderQuads(entity, matrices, consumer, model.getQuads(state, null, random), paletteColor, light, overlay, state);
    }

    private void renderQuads(MiniBlockEntity entity, MatrixStack matrices, VertexConsumer consumer, List<BakedQuad> quads, int paletteColor, int light, int overlay, BlockState state) {
        if (quads.isEmpty()) {
            return;
        }
        MatrixStack.Entry entry = matrices.peek();
        float paletteR = ((paletteColor >> 24) & 0xFF) / 255.0f;
        float paletteG = ((paletteColor >> 16) & 0xFF) / 255.0f;
        float paletteB = ((paletteColor >> 8) & 0xFF) / 255.0f;
        float paletteA = (paletteColor & 0xFF) / 255.0f;

        for (BakedQuad quad : quads) {
            int tint = 0xFFFFFF;
            if (quad.hasColor()) {
                tint = blockColors.getColor(state, entity.getWorld(), entity.getPos(), quad.getColorIndex());
                if (tint == -1) {
                    tint = 0xFFFFFF;
                }
            }
            float r = ((tint >> 16) & 0xFF) / 255.0f * paletteR * paletteA;
            float g = ((tint >> 8) & 0xFF) / 255.0f * paletteG * paletteA;
            float b = (tint & 0xFF) / 255.0f * paletteB * paletteA;
            consumer.quad(entry, quad, r, g, b, light, overlay);
        }
    }

    private boolean shouldCull(BoxTile tile, List<BoxTile> tiles, Direction direction) {
        BoxInt box = tile.box();
        for (BoxTile other : tiles) {
            if (other == tile || other.paletteIndex() != tile.paletteIndex()) {
                continue;
            }
            if (box.touchesFace(other.box(), direction)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean rendersOutsideBoundingBox(MiniBlockEntity blockEntity) {
        return true;
    }
}
