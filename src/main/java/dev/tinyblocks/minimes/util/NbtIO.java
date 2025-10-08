package dev.tinyblocks.minimes.util;

import java.util.ArrayList;
import java.util.List;

public final class NbtIO {
    private static final int ELEMENT_SIZE = 7;

    private NbtIO() {
    }

    public static int[] toTileArray(List<BoxTile> tiles) {
        int[] data = new int[tiles.size() * ELEMENT_SIZE];
        for (int i = 0; i < tiles.size(); i++) {
            BoxTile tile = tiles.get(i);
            int base = i * ELEMENT_SIZE;
            data[base] = tile.paletteIndex();
            data[base + 1] = tile.box().minX();
            data[base + 2] = tile.box().minY();
            data[base + 3] = tile.box().minZ();
            data[base + 4] = tile.box().maxX();
            data[base + 5] = tile.box().maxY();
            data[base + 6] = tile.box().maxZ();
        }
        return data;
    }

    public static List<BoxTile> fromTileArray(int[] data) {
        List<BoxTile> tiles = new ArrayList<>();
        for (int i = 0; i + ELEMENT_SIZE - 1 < data.length; i += ELEMENT_SIZE) {
            int paletteIndex = data[i];
            BoxInt box = new BoxInt(data[i + 1], data[i + 2], data[i + 3],
                    data[i + 4], data[i + 5], data[i + 6]);
            tiles.add(new BoxTile(paletteIndex, box));
        }
        return tiles;
    }
}
