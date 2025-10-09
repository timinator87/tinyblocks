package com.minimes.grid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Describes the grid configuration available to MiniMes blocks.
 */
public record MiniMesGridSettings(int defaultSize, int minSize, int count) {
    public static final MiniMesGridSettings DEFAULT = new MiniMesGridSettings(16, 1, 7);

    public List<Integer> availableSizes() {
        List<Integer> sizes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            sizes.add((int) (minSize * Math.pow(2, i)));
        }
        return Collections.unmodifiableList(sizes);
    }

    public int clamp(int value) {
        return availableSizes().stream().min((a, b) -> Integer.compare(Math.abs(a - value), Math.abs(b - value))).orElse(defaultSize);
    }

    public int merge(int a, int b) {
        return Math.min(a, b);
    }
}
