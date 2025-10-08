package dev.tinyblocks.minimes.net;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.api.EnvType;

public final class NetInit {
    private NetInit() {
    }

    public static void init() {
        C2SApplyEdit.register();
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            S2CSetAllTiles.registerClient();
            S2CDeltaAdd.registerClient();
            S2CDeltaRemove.registerClient();
        }
    }
}
