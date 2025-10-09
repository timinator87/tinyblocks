package com.minimes.tile;

/**
 * Placement behaviour options inspired by the original LittleTiles toolset. They determine how
 * new MiniMe tiles interact with existing content in the same block space.
 */
public enum MiniMeTilePlacementMode {
    /** Only place the tile if it does not intersect with existing tiles. */
    STRICT,
    /** Add only the parts of the new tile that fit into empty space. */
    FILL,
    /** Remove overlapping tiles before adding the new tile. */
    OVERWRITE,
    /** Only place the overlapping portion of the new tile, replacing existing tiles. */
    REPLACE
}
