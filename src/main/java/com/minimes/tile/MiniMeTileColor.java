package com.minimes.tile;

import net.minecraft.nbt.NbtCompound;

/**
 * Represents the RGBA tint applied to a MiniMe tile. Components are stored in the range 0-255
 * following LittleTiles' colour model.
 */
public record MiniMeTileColor(int red, int green, int blue, int alpha) {
    public static final MiniMeTileColor WHITE = new MiniMeTileColor(255, 255, 255, 255);

    public MiniMeTileColor {
        if (!isComponentValid(red) || !isComponentValid(green) || !isComponentValid(blue) || !isComponentValid(alpha)) {
            throw new IllegalArgumentException("Colour components must be in the range [0, 255]");
        }
    }

    private static boolean isComponentValid(int value) {
        return value >= 0 && value <= 255;
    }

    public static MiniMeTileColor clamp(int red, int green, int blue, int alpha) {
        return new MiniMeTileColor(Math.max(0, Math.min(255, red)), Math.max(0, Math.min(255, green)), Math.max(0, Math.min(255, blue)), Math.max(0, Math.min(255, alpha)));
    }

    public int[] toArray() {
        return new int[]{red, green, blue, alpha};
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("r", red);
        nbt.putInt("g", green);
        nbt.putInt("b", blue);
        nbt.putInt("a", alpha);
        return nbt;
    }

    public static MiniMeTileColor fromNbt(NbtCompound nbt) {
        int red = nbt.getInt("r").orElse(255);
        int green = nbt.getInt("g").orElse(255);
        int blue = nbt.getInt("b").orElse(255);
        int alpha = nbt.getInt("a").orElse(255);
        return clamp(red, green, blue, alpha);
    }
}
