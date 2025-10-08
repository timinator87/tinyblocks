package dev.tinyblocks.minimes.net;

import dev.tinyblocks.minimes.MiniMes;
import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
import dev.tinyblocks.minimes.util.BoxInt;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

public final class C2SApplyEdit {
    public static final Identifier CHANNEL = MiniMes.id("apply_edit");

    private C2SApplyEdit() {
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(CHANNEL, (server, player, handler, buf, responseSender) -> {
            EditType type = buf.readEnumConstant(EditType.class);
            BlockPos pos = buf.readBlockPos();
            switch (type) {
                case ADD -> handleAdd(server, player, pos, readAdd(buf));
                case REMOVE -> handleRemove(server, player, pos, readBox(buf));
                case REPLACE_ALL -> handleReplace(server, player, pos, buf.readNbt());
            }
        });
    }

    private static List<TilePayload> readAdd(PacketByteBuf buf) {
        int count = buf.readVarInt();
        List<TilePayload> tiles = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            BlockState state = Block.getStateFromRawId(buf.readVarInt());
            int color = buf.readInt();
            BoxInt box = readBox(buf);
            tiles.add(new TilePayload(state, color, box));
        }
        return tiles;
    }

    private static void handleAdd(MinecraftServer server, ServerPlayerEntity player, BlockPos pos, List<TilePayload> tiles) {
        server.execute(() -> {
            if (!(player.getWorld().getBlockEntity(pos) instanceof MiniBlockEntity entity)) {
                return;
            }
            List<MiniBlockEntity.PendingTile> pending = new ArrayList<>(tiles.size());
            for (TilePayload payload : tiles) {
                pending.add(new MiniBlockEntity.PendingTile(payload.state(), payload.color(), payload.box()));
            }
            MiniBlockEntity.AddResult result = entity.addTiles(pending);
            if (!result.success()) {
                player.sendMessage(Text.literal("Mini block can hold at most " + MiniBlockEntity.MAX_TILES + " tiles."), true);
                MiniMes.LOGGER.warn("Rejected add edit at {} due to capacity", pos);
                return;
            }
            entity.getWorld().updateListeners(pos, entity.getCachedState(), entity.getCachedState(), Block.NOTIFY_ALL);
            broadcastAdd((ServerWorld) entity.getWorld(), entity, result, player);
        });
    }

    private static void handleRemove(MinecraftServer server, ServerPlayerEntity player, BlockPos pos, BoxInt box) {
        server.execute(() -> {
            if (!(player.getWorld().getBlockEntity(pos) instanceof MiniBlockEntity entity)) {
                return;
            }
            List<Integer> removed = entity.removeIntersecting(box);
            if (removed.isEmpty()) {
                return;
            }
            entity.getWorld().updateListeners(pos, entity.getCachedState(), entity.getCachedState(), Block.NOTIFY_ALL);
            broadcastRemove((ServerWorld) entity.getWorld(), entity.getPos(), removed, player);
        });
    }

    private static void handleReplace(MinecraftServer server, ServerPlayerEntity player, BlockPos pos, @Nullable NbtCompound nbt) {
        server.execute(() -> {
            if (!(player.getWorld().getBlockEntity(pos) instanceof MiniBlockEntity entity)) {
                return;
            }
            if (nbt == null) {
                entity.clearAll();
            } else {
                entity.readNbt(nbt);
                entity.markDirty();
            }
            entity.getWorld().updateListeners(pos, entity.getCachedState(), entity.getCachedState(), Block.NOTIFY_ALL);
            broadcastFull((ServerWorld) entity.getWorld(), entity.createNbt(), entity.getPos(), player);
        });
    }

    private static void broadcastAdd(ServerWorld world, MiniBlockEntity entity, MiniBlockEntity.AddResult result, ServerPlayerEntity source) {
        S2CDeltaAdd.send(world, entity.getPos(), result, source);
    }

    private static void broadcastRemove(ServerWorld world, BlockPos pos, List<Integer> indices, ServerPlayerEntity source) {
        S2CDeltaRemove.send(world, pos, indices, source);
    }

    private static void broadcastFull(ServerWorld world, NbtCompound nbt, BlockPos pos, ServerPlayerEntity source) {
        S2CSetAllTiles.send(world, pos, nbt, source);
    }

    private static BoxInt readBox(PacketByteBuf buf) {
        return new BoxInt(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    public static void writeAdd(PacketByteBuf buf, BlockPos pos, List<TilePayload> tiles) {
        buf.writeEnumConstant(EditType.ADD);
        buf.writeBlockPos(pos);
        buf.writeVarInt(tiles.size());
        for (TilePayload tile : tiles) {
            buf.writeVarInt(Block.getRawIdFromState(tile.state()));
            buf.writeInt(tile.color());
            writeBox(buf, tile.box());
        }
    }

    public static void writeRemove(PacketByteBuf buf, BlockPos pos, BoxInt box) {
        buf.writeEnumConstant(EditType.REMOVE);
        buf.writeBlockPos(pos);
        writeBox(buf, box);
    }

    private static void writeBox(PacketByteBuf buf, BoxInt box) {
        buf.writeVarInt(box.minX());
        buf.writeVarInt(box.minY());
        buf.writeVarInt(box.minZ());
        buf.writeVarInt(box.maxX());
        buf.writeVarInt(box.maxY());
        buf.writeVarInt(box.maxZ());
    }

    public record TilePayload(BlockState state, int color, BoxInt box) {
    }

    private enum EditType {
        ADD, REMOVE, REPLACE_ALL
    }
}
