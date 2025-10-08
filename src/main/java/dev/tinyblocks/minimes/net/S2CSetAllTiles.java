package dev.tinyblocks.minimes.net;

import dev.tinyblocks.minimes.MiniMes;
import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class S2CSetAllTiles {
    private static final Identifier CHANNEL = MiniMes.id("set_all_tiles");

    private S2CSetAllTiles() {
    }

    public static void send(ServerWorld world, BlockPos pos, NbtCompound nbt, @Nullable ServerPlayerEntity source) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeNbt(nbt);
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
            NbtCompound nbt = buf.readNbt();
            client.execute(() -> apply(client, pos, nbt));
        });
    }

    private static void apply(MinecraftClient client, BlockPos pos, NbtCompound nbt) {
        ClientWorld world = client.world;
        if (world == null) {
            return;
        }
        if (!(world.getBlockEntity(pos) instanceof MiniBlockEntity entity)) {
            return;
        }
        entity.readNbt(nbt);
        world.scheduleBlockRerenderIfNeeded(pos, entity.getCachedState(), entity.getCachedState());
    }
}
