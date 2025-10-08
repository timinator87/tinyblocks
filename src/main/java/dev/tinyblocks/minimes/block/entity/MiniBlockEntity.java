package dev.tinyblocks.minimes.block.entity;

import dev.tinyblocks.minimes.MiniMes;
import dev.tinyblocks.minimes.util.BoxInt;
import dev.tinyblocks.minimes.util.BoxTile;
import dev.tinyblocks.minimes.util.NbtIO;
import dev.tinyblocks.minimes.util.Palette;
import dev.tinyblocks.minimes.util.PaletteEntry;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MiniBlockEntity extends BlockEntity {
    public static final int GRID = 16;
    public static final int MAX_TILES = 256;

    private final List<BoxTile> tiles = new ArrayList<>();
    private final Palette palette = new Palette();

    public MiniBlockEntity(BlockPos pos, BlockState state) {
        super(MiniMes.MINI_BLOCK_ENTITY, pos, state);
    }

    public List<BoxTile> getTiles() {
        return Collections.unmodifiableList(tiles);
    }

    public Palette getPalette() {
        return palette;
    }

    public boolean hasCapacity(int amount) {
        return tiles.size() + amount <= MAX_TILES;
    }

    public AddResult addTiles(List<PendingTile> pending) {
        if (!hasCapacity(pending.size())) {
            return AddResult.failure();
        }
        int paletteStart = palette.size();
        List<BoxTile> appended = new ArrayList<>(pending.size());
        for (PendingTile tile : pending) {
            int index = palette.getOrCreate(tile.state(), tile.color());
            appended.add(new BoxTile(index, tile.box()));
        }
        tiles.addAll(appended);
        List<PaletteEntry> paletteDelta = palette.entriesFrom(paletteStart);
        markDirty();
        return AddResult.success(appended, paletteDelta);
    }

    public List<Integer> removeIntersecting(BoxInt bounds) {
        List<Integer> removed = new ArrayList<>();
        for (int i = tiles.size() - 1; i >= 0; i--) {
            BoxTile tile = tiles.get(i);
            if (tile.box().intersects(bounds)) {
                tiles.remove(i);
                removed.add(i);
            }
        }
        Collections.reverse(removed);
        if (!removed.isEmpty()) {
            markDirty();
        }
        return removed;
    }

    public ItemStack createItemStack() {
        ItemStack stack = new ItemStack(MiniMes.MINI_BLOCK_ITEM);
        writeToItem(stack);
        return stack;
    }

    public void writeToItem(ItemStack stack) {
        NbtCompound compound = new NbtCompound();
        writeTiles(compound);
        if (!compound.isEmpty()) {
            stack.getOrCreateNbt().put("BlockEntityTag", compound);
        }
    }

    private void writeTiles(NbtCompound nbt) {
        nbt.putShort("g", (short) GRID);
        nbt.put("p", palette.toNbt());
        nbt.putIntArray("t", NbtIO.toTileArray(tiles));
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        writeTiles(nbt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        palette.clear();
        tiles.clear();
        if (nbt.contains("p", NbtElement.LIST_TYPE)) {
            palette.fromNbt(nbt.getList("p", NbtElement.COMPOUND_TYPE));
        }
        int[] tileData = nbt.getIntArray("t");
        tiles.addAll(NbtIO.fromTileArray(tileData));
    }

    public void appendTilesClient(List<PaletteEntry> paletteEntries, List<BoxTile> newTiles) {
        for (PaletteEntry entry : paletteEntries) {
            palette.appendEntry(entry);
        }
        tiles.addAll(newTiles);
    }

    public void removeTilesClient(List<Integer> indices) {
        for (int i = indices.size() - 1; i >= 0; i--) {
            int index = indices.get(i);
            if (index >= 0 && index < tiles.size()) {
                tiles.remove(index);
            }
        }
    }

    public void clearAll() {
        palette.clear();
        tiles.clear();
        markDirty();
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    public record PendingTile(BlockState state, int color, BoxInt box) {}

    public record AddResult(boolean success, List<BoxTile> appended, List<PaletteEntry> paletteDelta) {
        public static AddResult failure() {
            return new AddResult(false, List.of(), List.of());
        }

        public static AddResult success(List<BoxTile> appended, List<PaletteEntry> paletteDelta) {
            return new AddResult(true, appended, paletteDelta);
        }
    }
}
