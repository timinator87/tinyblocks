package dev.tinyblocks.minimes.net;

import dev.tinyblocks.minimes.MiniMes;
import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
import dev.tinyblocks.minimes.util.BoxTile;
import dev.tinyblocks.minimes.util.NbtIO;
import dev.tinyblocks.minimes.util.Palette;
import dev.tinyblocks.minimes.util.PaletteEntry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

public final class S2CDeltaAdd {
    private static final Identifier CHANNEL = MiniMes.id("delta_add");

    private S2CDeltaAdd() {
    }

    public static void send(ServerWorld world, BlockPos pos, MiniBlockEntity.AddResult result, @Nullable ServerPlayerEntity source) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeVarInt(result.paletteDelta().size());
        for (PaletteEntry entry : result.paletteDelta()) {
            buf.writeNbt(Palette.writeEntry(entry));
        }
        int[] tileArray = NbtIO.toTileArray(result.appended());
        buf.writeVarInt(tileArray.length);
        for (int value : tileArray) {
            buf.writeVarInt(value);
        }
        for (ServerPlayerEntity player : PlayerLookup.tracking(world, pos)) {
            if (player == source) {
                continue;
            }
            ServerPlayNetworking.send(player, CHANNEL, buf.copy());
        }
        if (source != null) {
            ServerPlayNetworking.send(source, CHANNEL, buf);
        }
    }

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(CHANNEL, (client, handler, buf, responseSender) -> {
            BlockPos pos = buf.readBlockPos();
            int paletteCount = buf.readVarInt();
            List<PaletteEntry> paletteEntries = new ArrayList<>(paletteCount);
            for (int i = 0; i < paletteCount; i++) {
                paletteEntries.add(Palette.readEntry(buf.readNbt()));
            }
            int tileLength = buf.readVarInt();
            int[] tileArray = new int[tileLength];
            for (int i = 0; i < tileLength; i++) {
                tileArray[i] = buf.readVarInt();
            }
            List<BoxTile> tiles = NbtIO.fromTileArray(tileArray);
            client.execute(() -> apply(client, pos, paletteEntries, tiles));
        });
    }

    private static void apply(MinecraftClient client, BlockPos pos, List<PaletteEntry> paletteEntries, List<BoxTile> tiles) {
        ClientWorld world = client.world;
        if (world == null) {
            return;
        }
        if (!(world.getBlockEntity(pos) instanceof MiniBlockEntity entity)) {
            return;
        }
        entity.appendTilesClient(paletteEntries, tiles);
        world.scheduleBlockRerenderIfNeeded(pos, entity.getCachedState(), entity.getCachedState());
    }
}
