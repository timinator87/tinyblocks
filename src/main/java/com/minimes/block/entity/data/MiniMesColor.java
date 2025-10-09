package com.minimes.block.entity.data;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;

/**
 * Immutable RGBA colour representation for tiles.
 */
public record MiniMesColor(int red, int green, int blue, int alpha) {
    public static final MiniMesColor WHITE = new MiniMesColor(255, 255, 255, 255);

    public MiniMesColor {
        if (red < 0 || green < 0 || blue < 0 || alpha < 0) {
            throw new IllegalArgumentException("Colour channels cannot be negative");
        }
    }

    public void writeTo(WriteView view) {
        view.putInt("r", red);
        view.putInt("g", green);
        view.putInt("b", blue);
        view.putInt("a", alpha);
    }

    public static MiniMesColor from(ReadView view) {
        int r = clampChannel(view.getInt("r", 255));
        int g = clampChannel(view.getInt("g", 255));
        int b = clampChannel(view.getInt("b", 255));
        int a = clampChannel(view.getInt("a", 255));
        if (r == 0 && g == 0 && b == 0) {
            r = 1;
            g = 1;
            b = 1;
        }
        return new MiniMesColor(r, g, b, a);
    }

    private static int clampChannel(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
