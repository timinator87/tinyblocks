package com.minimes.tile;

import com.minimes.util.BlockStateSerialization;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/** Represents a collection of MiniMe boxes that share the same block state and tint. */
public final class MiniMeTile {
    private final BlockState blockState;
    private final MiniMeTileColor color;
    private final EnumSet<MiniMeTileFlag> flags;
    private final List<MiniMeTileBox> boxes;

    public MiniMeTile(BlockState blockState, MiniMeTileColor color, EnumSet<MiniMeTileFlag> flags, Collection<MiniMeTileBox> boxes) {
        this.blockState = blockState;
        this.color = color;
        this.flags = flags.isEmpty() ? EnumSet.noneOf(MiniMeTileFlag.class) : EnumSet.copyOf(flags);
        this.boxes = new ArrayList<>(boxes);
    }

    public BlockState blockState() {
        return blockState;
    }

    public MiniMeTileColor color() {
        return color;
    }

    public EnumSet<MiniMeTileFlag> flags() {
        return flags.clone();
    }

    public List<MiniMeTileBox> boxes() {
        return List.copyOf(boxes);
    }

    public boolean isEmpty() {
        return boxes.isEmpty();
    }

    public boolean overlaps(MiniMeTile other) {
        for (MiniMeTileBox box : boxes) {
            if (other.overlaps(box)) {
                return true;
            }
        }
        return false;
    }

    public boolean overlaps(MiniMeTileBox box) {
        for (MiniMeTileBox entry : boxes) {
            if (entry.intersects(box)) {
                return true;
            }
        }
        return false;
    }

    public MiniMeTile subtracting(Collection<MiniMeTile> others) {
        List<MiniMeTileBox> fragments = new ArrayList<>(boxes);
        for (MiniMeTile other : others) {
            fragments = subtractBoxes(fragments, other.boxes);
            if (fragments.isEmpty()) {
                break;
            }
        }
        return new MiniMeTile(blockState, color, flags, fragments);
    }

    private static List<MiniMeTileBox> subtractBoxes(List<MiniMeTileBox> source, List<MiniMeTileBox> subtractors) {
        List<MiniMeTileBox> current = new ArrayList<>(source);
        for (MiniMeTileBox subtractor : subtractors) {
            List<MiniMeTileBox> next = new ArrayList<>();
            for (MiniMeTileBox fragment : current) {
                next.addAll(fragment.subtract(subtractor));
            }
            current = next;
            if (current.isEmpty()) {
                break;
            }
        }
        return current;
    }

    public MiniMeTile intersection(Collection<MiniMeTile> others) {
        List<MiniMeTileBox> intersections = new ArrayList<>();
        for (MiniMeTileBox box : boxes) {
            for (MiniMeTile other : others) {
                for (MiniMeTileBox otherBox : other.boxes) {
                    if (box.intersects(otherBox)) {
                        try {
                            intersections.add(box.intersection(otherBox));
                        } catch (IllegalArgumentException ignored) {
                            // Boxes did not intersect after all; skip.
                        }
                    }
                }
            }
        }
        return new MiniMeTile(blockState, color, flags, mergeAlignedBoxes(intersections));
    }

    public MiniMeTile merged() {
        return new MiniMeTile(blockState, color, flags, mergeAlignedBoxes(boxes));
    }

    public Optional<MiniMeTile> mergeWith(MiniMeTile other) {
        if (!hasSameAppearance(other)) {
            return Optional.empty();
        }
        List<MiniMeTileBox> combined = new ArrayList<>(boxes);
        combined.addAll(other.boxes);
        return Optional.of(new MiniMeTile(blockState, color, flags, mergeAlignedBoxes(combined)));
    }

    private boolean hasSameAppearance(MiniMeTile other) {
        return blockState.equals(other.blockState) && color.equals(other.color) && flags.equals(other.flags);
    }

    private static List<MiniMeTileBox> mergeAlignedBoxes(Collection<MiniMeTileBox> input) {
        List<MiniMeTileBox> mutable = new ArrayList<>(input);
        boolean merged;
        do {
            merged = false;
            outer:
            for (int i = 0; i < mutable.size(); i++) {
                MiniMeTileBox a = mutable.get(i);
                for (int j = i + 1; j < mutable.size(); j++) {
                    MiniMeTileBox b = mutable.get(j);
                    Optional<MiniMeTileBox> mergedBox = a.mergeIfAligned(b);
                    if (mergedBox.isPresent()) {
                        mutable.set(i, mergedBox.get());
                        mutable.remove(j);
                        merged = true;
                        break outer;
                    }
                }
            }
        } while (merged);
        return mutable;
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        NbtList boxList = new NbtList();
        for (MiniMeTileBox box : boxes) {
            boxList.add(new NbtIntArray(box.toArray()));
        }
        nbt.put("boxes", boxList);

        NbtCompound tileTag = new NbtCompound();
        tileTag.put("state", BlockStateSerialization.toTag(blockState));
        tileTag.put("color", color.toNbt());
        if (!flags.isEmpty()) {
            NbtList flagList = new NbtList();
            for (MiniMeTileFlag flag : flags) {
                flagList.add(NbtString.of(flag.name()));
            }
            tileTag.put("flags", flagList);
        }
        nbt.put("tile", tileTag);
        return nbt;
    }

    public static MiniMeTile fromNbt(NbtCompound nbt) {
        NbtCompound tileTag = nbt.getCompound("tile").orElseGet(NbtCompound::new);
        BlockState state = BlockStateSerialization.fromTag(tileTag.getCompound("state").orElseGet(NbtCompound::new));
        MiniMeTileColor color = tileTag.getCompound("color").map(MiniMeTileColor::fromNbt).orElse(MiniMeTileColor.WHITE);
        EnumSet<MiniMeTileFlag> flags = EnumSet.noneOf(MiniMeTileFlag.class);
        tileTag.getList("flags").ifPresent(list -> {
            for (NbtElement element : list) {
                if (element instanceof NbtString string) {
                    parseFlag(string.value()).ifPresent(flags::add);
                }
            }
        });
        List<MiniMeTileBox> boxes = new ArrayList<>();
        nbt.getList("boxes").ifPresent(list -> {
            for (NbtElement element : list) {
                if (element instanceof NbtIntArray array) {
                    boxes.add(MiniMeTileBox.fromArray(array.getIntArray()));
                }
            }
        });
        return new MiniMeTile(state, color, flags, boxes);
    }

    private static Optional<MiniMeTileFlag> parseFlag(String name) {
        try {
            return Optional.of(MiniMeTileFlag.valueOf(name));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
