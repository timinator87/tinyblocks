package com.minimes.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

import java.util.Map;
import java.util.Optional;

/** Utility helpers for storing block states in NBT without relying on codecs. */
public final class BlockStateSerialization {
    private BlockStateSerialization() {
    }

    public static NbtCompound toTag(BlockState state) {
        NbtCompound tag = new NbtCompound();
        tag.putString("Name", Registries.BLOCK.getId(state.getBlock()).toString());
        NbtCompound properties = new NbtCompound();
        for (Map.Entry<Property<?>, Comparable<?>> entry : state.getEntries().entrySet()) {
            Property<?> property = entry.getKey();
            Comparable<?> value = entry.getValue();
            properties.putString(property.getName(), valueToString(property, value));
        }
        if (!properties.isEmpty()) {
            tag.put("Properties", properties);
        }
        return tag;
    }

    public static BlockState fromTag(NbtCompound tag) {
        String name = tag.getString("Name").orElseThrow(() -> new IllegalArgumentException("Missing block identifier"));
        Identifier id = Identifier.tryParse(name);
        if (id == null) {
            throw new IllegalArgumentException("Invalid block identifier: " + name);
        }
        Block block = Registries.BLOCK.get(id);
        BlockState state = block.getDefaultState();
        Optional<NbtCompound> maybeProperties = tag.getCompound("Properties");
        if (maybeProperties.isPresent()) {
            NbtCompound properties = maybeProperties.get();
            for (String key : properties.getKeys()) {
                Property<?> property = block.getStateManager().getProperty(key);
                if (property != null) {
                    Optional<String> maybeValue = properties.getString(key);
                    if (maybeValue.isPresent()) {
                        String value = maybeValue.get();
                        state = apply(state, property, value);
                    }
                }
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState apply(BlockState state, Property<T> property, String valueString) {
        return property.parse(valueString).map(value -> state.with(property, value)).orElse(state);
    }

    private static <T extends Comparable<T>> String valueToString(Property<T> property, Comparable<?> value) {
        T typedValue = property.getType().cast(value);
        return property.name(typedValue);
    }
}
