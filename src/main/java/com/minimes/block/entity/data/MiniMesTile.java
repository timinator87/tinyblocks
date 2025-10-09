package com.minimes.block.entity.data;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * Represents the renderable data of a MiniMes tile, including the block state,
 * colour data and metadata flags.
 */
public final class MiniMesTile {
    private final List<MiniMesBox> boxes;
    private final BlockState blockState;
    private final MiniMesColor color;
    private final EnumSet<MiniMesTileFlag> flags;

    public MiniMesTile(List<MiniMesBox> boxes, BlockState blockState, MiniMesColor color, EnumSet<MiniMesTileFlag> flags) {
        if (boxes.isEmpty()) {
            throw new IllegalArgumentException("A tile must contain at least one box");
        }
        this.boxes = List.copyOf(boxes);
        this.blockState = blockState;
        this.color = color;
        this.flags = flags.clone();
    }

    public List<MiniMesBox> boxes() {
        return boxes;
    }

    public BlockState blockState() {
        return blockState;
    }

    public MiniMesColor color() {
        return color;
    }

    public EnumSet<MiniMesTileFlag> flags() {
        return flags.clone();
    }

    public boolean isInvisible() {
        return flags.contains(MiniMesTileFlag.INVISIBLE);
    }

    public boolean contains(MiniMesBox target) {
        return boxes.contains(target);
    }

    public void writeTo(WriteView view) {
        view.put("tile", BlockState.CODEC, blockState);
        color.writeTo(view.get("color"));
        WriteView.ListView boxesList = view.getList("boxes");
        for (MiniMesBox box : boxes) {
            WriteView boxView = boxesList.add();
            boxView.putInt("minX", box.minX());
            boxView.putInt("minY", box.minY());
            boxView.putInt("minZ", box.minZ());
            boxView.putInt("maxX", box.maxX());
            boxView.putInt("maxY", box.maxY());
            boxView.putInt("maxZ", box.maxZ());
        }
        WriteView.ListView flagsList = view.getList("flags");
        for (MiniMesTileFlag flag : flags) {
            flagsList.add().putString("name", flag.serializedName());
        }
    }

    public static Optional<MiniMesTile> from(ReadView view) {
        List<MiniMesBox> boxes = new ArrayList<>();
        view.getOptionalListReadView("boxes").ifPresent(list ->
                list.stream().forEach(boxView -> {
                    int minX = boxView.getInt("minX", 0);
                    int minY = boxView.getInt("minY", 0);
                    int minZ = boxView.getInt("minZ", 0);
                    int maxX = boxView.getInt("maxX", minX + 1);
                    int maxY = boxView.getInt("maxY", minY + 1);
                    int maxZ = boxView.getInt("maxZ", minZ + 1);
                    try {
                        boxes.add(new MiniMesBox(minX, minY, minZ, maxX, maxY, maxZ));
                    } catch (IllegalArgumentException ignored) {
                    }
                }));
        BlockState state = view.read("tile", BlockState.CODEC).orElse(Blocks.AIR.getDefaultState());
        MiniMesColor color = view.getOptionalReadView("color").map(MiniMesColor::from).orElse(MiniMesColor.WHITE);
        EnumSet<MiniMesTileFlag> flags = EnumSet.noneOf(MiniMesTileFlag.class);
        view.getOptionalListReadView("flags").ifPresent(list ->
                list.stream().forEach(flagView -> flagView.getOptionalString("name").ifPresent(value -> addFlag(flags, value))));
        if (boxes.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new MiniMesTile(boxes, state, color, flags));
    }

    private static void addFlag(EnumSet<MiniMesTileFlag> flags, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        flags.add(MiniMesTileFlag.fromString(value));
    }

    public static MiniMesTile fullCube(BlockState state, MiniMesColor color, int gridSize) {
        return new MiniMesTile(List.of(new MiniMesBox(0, 0, 0, gridSize, gridSize, gridSize)), state, color, EnumSet.noneOf(MiniMesTileFlag.class));
    }
}
