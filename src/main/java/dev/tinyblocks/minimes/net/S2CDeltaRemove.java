package dev.tinyblocks.minimes.net;

import dev.tinyblocks.minimes.MiniMes;
import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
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

public final class S2CDeltaRemove {
    private static final Identifier CHANNEL = MiniMes.id("delta_remove");

    private S2CDeltaRemove() {
    }

    public static void send(ServerWorld world, BlockPos pos, List<Integer> indices, @Nullable ServerPlayerEntity source) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeVarInt(indices.size());
        for (int index : indices) {
            buf.writeVarInt(index);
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
            int count = buf.readVarInt();
            List<Integer> indices = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                indices.add(buf.readVarInt());
            }
            client.execute(() -> apply(client, pos, indices));
        });
    }

    private static void apply(MinecraftClient client, BlockPos pos, List<Integer> indices) {
        ClientWorld world = client.world;
        if (world == null) {
            return;
        }
        if (!(world.getBlockEntity(pos) instanceof MiniBlockEntity entity)) {
            return;
        }
        entity.removeTilesClient(indices);
        world.scheduleBlockRerenderIfNeeded(pos, entity.getCachedState(), entity.getCachedState());
    }
}
