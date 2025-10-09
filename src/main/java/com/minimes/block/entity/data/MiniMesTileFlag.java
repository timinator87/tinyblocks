package com.minimes.block.entity.data;

/**
 * Metadata flags applied to MiniMes tiles.
 */
public enum MiniMesTileFlag {
    INVISIBLE,
    WATERLOGGED;

    public String serializedName() {
        return name().toLowerCase();
    }

    public static MiniMesTileFlag fromString(String name) {
        for (MiniMesTileFlag flag : values()) {
            if (flag.serializedName().equalsIgnoreCase(name)) {
                return flag;
            }
        }
        throw new IllegalArgumentException("Unknown tile flag: " + name);
    }
}
