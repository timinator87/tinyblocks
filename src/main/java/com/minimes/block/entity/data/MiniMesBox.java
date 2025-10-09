package com.minimes.block.entity.data;

import net.minecraft.nbt.NbtIntArray;

/**
 * Represents an axis aligned cuboid in grid space.
 */
public record MiniMesBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public MiniMesBox {
        if (maxX <= minX || maxY <= minY || maxZ <= minZ) {
            throw new IllegalArgumentException("Invalid box dimensions");
        }
    }

    public int[] toArray() {
        return new int[]{minX, minY, minZ, maxX, maxY, maxZ};
    }

    public NbtIntArray toNbt() {
        return new NbtIntArray(toArray());
    }

    public static MiniMesBox fromArray(int[] data) {
        if (data.length != 6) {
            throw new IllegalArgumentException("Box arrays must contain six integers");
        }
        return new MiniMesBox(data[0], data[1], data[2], data[3], data[4], data[5]);
    }
}
