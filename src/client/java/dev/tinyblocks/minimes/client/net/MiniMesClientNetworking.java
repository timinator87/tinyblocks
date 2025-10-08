package dev.tinyblocks.minimes.client.net;

import dev.tinyblocks.minimes.net.C2SApplyEdit;
import dev.tinyblocks.minimes.util.BoxInt;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public final class MiniMesClientNetworking {
    private MiniMesClientNetworking() {
    }

    public static void sendAdd(BlockPos pos, BlockState state, int color, BoxInt box) {
        PacketByteBuf buf = PacketByteBufs.create();
        C2SApplyEdit.writeAdd(buf, pos, List.of(new C2SApplyEdit.TilePayload(state, color, box)));
        ClientPlayNetworking.send(C2SApplyEdit.CHANNEL, buf);
    }

    public static void sendRemove(BlockPos pos, BoxInt box) {
        PacketByteBuf buf = PacketByteBufs.create();
        C2SApplyEdit.writeRemove(buf, pos, box);
        ClientPlayNetworking.send(C2SApplyEdit.CHANNEL, buf);
    }
}
