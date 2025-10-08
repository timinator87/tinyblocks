package dev.tinyblocks.minimes.util;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

public class Palette {
    private final List<PaletteEntry> entries = new ArrayList<>();
    private final Map<Key, Integer> lookup = new HashMap<>();

    public void clear() {
        entries.clear();
        lookup.clear();
    }

    public int size() {
        return entries.size();
    }

    public PaletteEntry get(int index) {
        return entries.get(index);
    }

    public int getOrCreate(BlockState state, int color) {
        Key key = new Key(state, color);
        Integer existing = lookup.get(key);
        if (existing != null) {
            return existing;
        }
        PaletteEntry entry = new PaletteEntry(state, color);
        return appendEntry(entry);
    }

    public List<PaletteEntry> entriesFrom(int start) {
        if (start >= entries.size()) {
            return List.of();
        }
        return List.copyOf(entries.subList(start, entries.size()));
    }

    public List<PaletteEntry> entries() {
        return List.copyOf(entries);
    }

    public void copyFrom(Palette other) {
        clear();
        for (PaletteEntry entry : other.entries) {
            appendEntry(entry);
        }
    }

    public NbtList toNbt() {
        NbtList list = new NbtList();
        for (PaletteEntry entry : entries) {
            list.add(writeEntry(entry));
        }
        return list;
    }

    public void fromNbt(NbtList list) {
        clear();
        for (int i = 0; i < list.size(); i++) {
            PaletteEntry entry = readEntry(list.getCompound(i));
            appendEntry(entry);
        }
    }

    public int appendEntry(PaletteEntry entry) {
        int index = entries.size();
        entries.add(entry);
        lookup.put(new Key(entry.state(), entry.colorRgba()), index);
        return index;
    }

    public static NbtCompound writeEntry(PaletteEntry entry) {
        NbtCompound compound = new NbtCompound();
        compound.put("state", NbtHelper.fromBlockState(entry.state()));
        compound.putByteArray("rgba", colorToBytes(entry.colorRgba()));
        return compound;
    }

    public static PaletteEntry readEntry(@Nullable NbtCompound compound) {
        if (compound == null || !compound.contains("state")) {
            return new PaletteEntry(Blocks.AIR.getDefaultState(), 0xFFFFFFFF);
        }
        BlockState state = NbtHelper.toBlockState(compound.getCompound("state"));
        int color = bytesToColor(compound.getByteArray("rgba"));
        return new PaletteEntry(state, color);
    }

    private static byte[] colorToBytes(int color) {
        return new byte[]{
                (byte) ((color >> 24) & 0xFF),
                (byte) ((color >> 16) & 0xFF),
                (byte) ((color >> 8) & 0xFF),
                (byte) (color & 0xFF)
        };
    }

    private static int bytesToColor(byte[] bytes) {
        if (bytes.length < 4) {
            return 0xFFFFFFFF;
        }
        return ((bytes[0] & 0xFF) << 24)
                | ((bytes[1] & 0xFF) << 16)
                | ((bytes[2] & 0xFF) << 8)
                | (bytes[3] & 0xFF);
    }

    private record Key(BlockState state, int color) {
    }
}
