package dev.tinyblocks.minimes.client;

import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
import dev.tinyblocks.minimes.item.MiniChiselItem;
import dev.tinyblocks.minimes.item.MiniChiselItem.Mode;
import dev.tinyblocks.minimes.util.BoxInt;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class MiniChiselClient {
    private MiniChiselClient() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(MiniChiselClient::onClientTick);
        WorldRenderEvents.AFTER_ENTITIES.register(MiniChiselClient::renderPreview);
    }

    private static void onClientTick(MinecraftClient client) {
        MiniChiselItem.ClientState state = MiniChiselItem.getClientState();
        if (client.player == null) {
            state.setPreview(null);
            return;
        }
        ItemStack held = client.player.getMainHandStack();
        if (!(held.getItem() instanceof MiniChiselItem) || !state.hasAnchor()) {
            state.setPreview(null);
            return;
        }
        HitResult hitResult = client.crosshairTarget;
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            state.setPreview(null);
            return;
        }
        if (!blockHit.getBlockPos().equals(state.anchorPos())) {
            state.setPreview(null);
            return;
        }
        Vec3d local = blockHit.getPos().subtract(Vec3d.of(blockHit.getBlockPos()));
        int gx = MiniChiselItem.toGridCoordinate(local.x);
        int gy = MiniChiselItem.toGridCoordinate(local.y);
        int gz = MiniChiselItem.toGridCoordinate(local.z);
        BoxInt box = state.buildBox(gx, gy, gz);
        state.setPreview(box.isValid() ? box : null);
    }

    private static void renderPreview(WorldRenderContext context) {
        MiniChiselItem.ClientState state = MiniChiselItem.getClientState();
        BoxInt preview = state.preview();
        BlockPos anchorPos = state.anchorPos();
        if (preview == null || anchorPos == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        ItemStack held = client.player.getMainHandStack();
        if (!(held.getItem() instanceof MiniChiselItem)) {
            return;
        }
        Mode mode = MiniChiselItem.getMode(held);
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        Vec3d cameraPos = context.camera().getPos();
        matrices.translate(anchorPos.getX() - cameraPos.x, anchorPos.getY() - cameraPos.y, anchorPos.getZ() - cameraPos.z);
        double minX = preview.minX() / (double) MiniBlockEntity.GRID;
        double minY = preview.minY() / (double) MiniBlockEntity.GRID;
        double minZ = preview.minZ() / (double) MiniBlockEntity.GRID;
        double maxX = preview.maxX() / (double) MiniBlockEntity.GRID;
        double maxY = preview.maxY() / (double) MiniBlockEntity.GRID;
        double maxZ = preview.maxZ() / (double) MiniBlockEntity.GRID;
        if (context.consumers() == null) {
            matrices.pop();
            return;
        }
        VertexConsumer consumer = context.consumers().getBuffer(RenderLayer.getLines());
        float r = mode == Mode.ADD ? 0.2f : 0.8f;
        float g = mode == Mode.ADD ? 0.8f : 0.2f;
        float b = 0.2f;
        WorldRenderer.drawBox(matrices, consumer, minX, minY, minZ, maxX, maxY, maxZ, r, g, b, 1.0f);
        matrices.pop();
    }
}
