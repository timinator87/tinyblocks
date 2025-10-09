package com.minimes.block.entity.data;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.jetbrains.annotations.Nullable;

/**
 * Stores optional structure metadata captured by MiniMes recipes.
 */
public record MiniMesStructureMetadata(String name, String typeId, @Nullable String dataJson) {
    public void writeTo(WriteView view) {
        view.putString("name", name);
        view.putString("id", typeId);
        if (dataJson != null && !dataJson.isEmpty()) {
            view.putString("data", dataJson);
        }
    }

    public static MiniMesStructureMetadata from(ReadView view) {
        String name = view.getString("name", "");
        String typeId = view.getString("id", "");
        String json = view.getOptionalString("data").orElse(null);
        return new MiniMesStructureMetadata(name, typeId, json);
    }
}
