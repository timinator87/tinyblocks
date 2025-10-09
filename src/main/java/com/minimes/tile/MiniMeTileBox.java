package com.minimes.tile;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIntArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Axis-aligned bounding box representing the smallest unit stored for a MiniMe tile.
 * Coordinates are expressed in the active grid's integer space and follow the LittleTiles
 * convention where the maximum coordinates are exclusive.
 */
public record MiniMeTileBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public MiniMeTileBox {
        if (minX >= maxX || minY >= maxY || minZ >= maxZ) {
            throw new IllegalArgumentException("Invalid MiniMe box - minimum bounds must be strictly smaller than maximum bounds");
        }
    }

    public static MiniMeTileBox fromArray(int[] array) {
        if (array.length != 6) {
            throw new IllegalArgumentException("MiniMe box arrays must contain exactly six integers");
        }
        return new MiniMeTileBox(array[0], array[1], array[2], array[3], array[4], array[5]);
    }

    public int[] toArray() {
        return new int[]{minX, minY, minZ, maxX, maxY, maxZ};
    }

    public boolean intersects(MiniMeTileBox other) {
        return maxX > other.minX && minX < other.maxX && maxY > other.minY && minY < other.maxY && maxZ > other.minZ && minZ < other.maxZ;
    }

    public boolean touches(MiniMeTileBox other) {
        return maxX >= other.minX && minX <= other.maxX && maxY >= other.minY && minY <= other.maxY && maxZ >= other.minZ && minZ <= other.maxZ;
    }

    public Optional<MiniMeTileBox> mergeIfAligned(MiniMeTileBox other) {
        if (minY == other.minY && maxY == other.maxY && minZ == other.minZ && maxZ == other.maxZ) {
            if (maxX == other.minX || other.maxX == minX) {
                return Optional.of(new MiniMeTileBox(Math.min(minX, other.minX), minY, minZ, Math.max(maxX, other.maxX), maxY, maxZ));
            }
        }
        if (minX == other.minX && maxX == other.maxX && minZ == other.minZ && maxZ == other.maxZ) {
            if (maxY == other.minY || other.maxY == minY) {
                return Optional.of(new MiniMeTileBox(minX, Math.min(minY, other.minY), minZ, maxX, Math.max(maxY, other.maxY), maxZ));
            }
        }
        if (minX == other.minX && maxX == other.maxX && minY == other.minY && maxY == other.maxY) {
            if (maxZ == other.minZ || other.maxZ == minZ) {
                return Optional.of(new MiniMeTileBox(minX, minY, Math.min(minZ, other.minZ), maxX, maxY, Math.max(maxZ, other.maxZ)));
            }
        }
        return Optional.empty();
    }

    public List<MiniMeTileBox> subtract(MiniMeTileBox other) {
        List<MiniMeTileBox> result = new ArrayList<>();
        if (!intersects(other)) {
            result.add(this);
            return result;
        }

        int ixMin = Math.max(minX, other.minX);
        int iyMin = Math.max(minY, other.minY);
        int izMin = Math.max(minZ, other.minZ);
        int ixMax = Math.min(maxX, other.maxX);
        int iyMax = Math.min(maxY, other.maxY);
        int izMax = Math.min(maxZ, other.maxZ);

        if (minX < ixMin) {
            result.add(new MiniMeTileBox(minX, minY, minZ, ixMin, maxY, maxZ));
        }
        if (ixMax < maxX) {
            result.add(new MiniMeTileBox(ixMax, minY, minZ, maxX, maxY, maxZ));
        }

        int rxMin = Math.max(minX, ixMin);
        int rxMax = Math.min(maxX, ixMax);
        if (rxMin < rxMax) {
            if (minY < iyMin) {
                result.add(new MiniMeTileBox(rxMin, minY, minZ, rxMax, iyMin, maxZ));
            }
            if (iyMax < maxY) {
                result.add(new MiniMeTileBox(rxMin, iyMax, minZ, rxMax, maxY, maxZ));
            }

            int ryMin = Math.max(minY, iyMin);
            int ryMax = Math.min(maxY, iyMax);
            if (ryMin < ryMax) {
                if (minZ < izMin) {
                    result.add(new MiniMeTileBox(rxMin, ryMin, minZ, rxMax, ryMax, izMin));
                }
                if (izMax < maxZ) {
                    result.add(new MiniMeTileBox(rxMin, ryMin, izMax, rxMax, ryMax, maxZ));
                }
            }
        }

        return result;
    }

    public MiniMeTileBox intersection(MiniMeTileBox other) {
        int ixMin = Math.max(minX, other.minX);
        int iyMin = Math.max(minY, other.minY);
        int izMin = Math.max(minZ, other.minZ);
        int ixMax = Math.min(maxX, other.maxX);
        int iyMax = Math.min(maxY, other.maxY);
        int izMax = Math.min(maxZ, other.maxZ);
        if (ixMin >= ixMax || iyMin >= iyMax || izMin >= izMax) {
            throw new IllegalArgumentException("Boxes do not intersect");
        }
        return new MiniMeTileBox(ixMin, iyMin, izMin, ixMax, iyMax, izMax);
    }

    public NbtIntArray toNbt() {
        return new NbtIntArray(toArray());
    }
}
