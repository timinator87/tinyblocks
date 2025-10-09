package com.minimes.registry;

import com.minimes.MiniMes;

/**
 * Placeholder networking bootstrap. Real packets will be added as the toolchain grows.
 */
public final class MiniMesNetworking {
    private MiniMesNetworking() {
    }

    public static void init() {
        // Reserved for future packet registrations.
        MiniMes.LOGGER.debug("MiniMes networking initialised (no packets registered yet)");
    }
}
