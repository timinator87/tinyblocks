package dev.tinyblocks.minimes.util;

import net.minecraft.util.math.Direction;

public record BoxInt(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public boolean isValid() {
        return maxX > minX && maxY > minY && maxZ > minZ;
    }

    public boolean intersects(BoxInt other) {
        return this.maxX > other.minX && this.minX < other.maxX
                && this.maxY > other.minY && this.minY < other.maxY
                && this.maxZ > other.minZ && this.minZ < other.maxZ;
    }

    public boolean touchesFace(BoxInt other, Direction direction) {
        return switch (direction) {
            case DOWN -> this.minY == other.maxY && coversHorizontal(other);
            case UP -> this.maxY == other.minY && coversHorizontal(other);
            case NORTH -> this.minZ == other.maxZ && coversVertical(other, AxisPair.XY);
            case SOUTH -> this.maxZ == other.minZ && coversVertical(other, AxisPair.XY);
            case WEST -> this.minX == other.maxX && coversVertical(other, AxisPair.YZ);
            case EAST -> this.maxX == other.minX && coversVertical(other, AxisPair.YZ);
        };
    }

    private boolean coversHorizontal(BoxInt other) {
        return other.minX <= this.minX && other.maxX >= this.maxX
                && other.minZ <= this.minZ && other.maxZ >= this.maxZ;
    }

    private boolean coversVertical(BoxInt other, AxisPair pair) {
        return switch (pair) {
            case XY -> other.minX <= this.minX && other.maxX >= this.maxX
                    && other.minY <= this.minY && other.maxY >= this.maxY;
            case YZ -> other.minY <= this.minY && other.maxY >= this.maxY
                    && other.minZ <= this.minZ && other.maxZ >= this.maxZ;
        };
    }

    private enum AxisPair { XY, YZ }
}
