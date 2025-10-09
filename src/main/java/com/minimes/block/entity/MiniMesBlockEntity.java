package com.minimes.block.entity;

import com.minimes.MiniMesMod;
import com.minimes.block.MiniMesBlock;
import com.minimes.tile.MiniMeTile;
import com.minimes.tile.MiniMeTilePlacementMode;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Stores the MiniMe tiles that occupy a block position. Each instance is responsible for
 * serialising the contained tiles and keeping the active grid size in sync across clients.
 */
public class MiniMesBlockEntity extends BlockEntity {
    public static final int DEFAULT_GRID_SIZE = 16;
    public static BlockEntityType<MiniMesBlockEntity> TYPE;

    private int gridSize = DEFAULT_GRID_SIZE;
    private final List<MiniMeTile> tiles = new ArrayList<>();
    private @Nullable NbtCompound structureData;

    public MiniMesBlockEntity(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
    }

    public static void register() {
        TYPE = Registry.register(Registries.BLOCK_ENTITY_TYPE, MiniMesMod.id("minimes_block"), FabricBlockEntityTypeBuilder.create(MiniMesBlockEntity::new, MiniMesBlock.BLOCK).build());
    }

    public int getGridSize() {
        return gridSize;
    }

    public void setGridSize(int gridSize) {
        if (gridSize <= 0) {
            throw new IllegalArgumentException("Grid size must be positive");
        }
        if (this.gridSize != gridSize) {
            this.gridSize = gridSize;
            markForSync();
        }
    }

    public List<MiniMeTile> getTiles() {
        return List.copyOf(tiles);
    }

    public boolean addTile(MiniMeTile tile, MiniMeTilePlacementMode mode) {
        boolean changed = false;
        switch (mode) {
            case STRICT -> {
                if (tiles.stream().noneMatch(tile::overlaps)) {
                    tiles.add(tile);
                    changed = true;
                }
            }
            case FILL -> {
                MiniMeTile trimmed = tile.subtracting(tiles);
                if (!trimmed.isEmpty()) {
                    tiles.add(trimmed);
                    changed = true;
                }
            }
            case OVERWRITE -> {
                Iterator<MiniMeTile> iterator = tiles.iterator();
                while (iterator.hasNext()) {
                    MiniMeTile existing = iterator.next();
                    if (tile.overlaps(existing)) {
                        iterator.remove();
                        changed = true;
                    }
                }
                tiles.add(tile);
                changed = true;
            }
            case REPLACE -> {
                MiniMeTile trimmed = tile.intersection(tiles);
                if (!trimmed.isEmpty()) {
                    Iterator<MiniMeTile> iterator = tiles.iterator();
                    while (iterator.hasNext()) {
                        MiniMeTile existing = iterator.next();
                        if (trimmed.overlaps(existing)) {
                            iterator.remove();
                        }
                    }
                    tiles.add(trimmed);
                    changed = true;
                }
            }
        }

        if (changed) {
            markForSync();
        }
        return changed;
    }

    public void combineConnectedTiles() {
        boolean changed = false;
        List<MiniMeTile> merged = new ArrayList<>(tiles.size());
        for (MiniMeTile tile : tiles) {
            MiniMeTile simplified = tile.merged();
            boolean appended = false;
            for (int i = 0; i < merged.size(); i++) {
                MiniMeTile candidate = merged.get(i);
                Optional<MiniMeTile> combination = candidate.mergeWith(simplified);
                if (combination.isPresent()) {
                    merged.set(i, combination.get());
                    appended = true;
                    changed = true;
                    break;
                }
            }
            if (!appended) {
                merged.add(simplified);
                if (simplified != tile) {
                    changed = true;
                }
            }
        }

        if (changed) {
            tiles.clear();
            tiles.addAll(merged);
            markForSync();
        }
    }

    public void clearTiles() {
        if (!tiles.isEmpty()) {
            tiles.clear();
            markForSync();
        }
    }

    public void setStructureData(@Nullable NbtCompound structureData) {
        this.structureData = structureData == null ? null : structureData.copy();
        markForSync();
    }

    public Optional<NbtCompound> getStructureData() {
        return Optional.ofNullable(structureData).map(NbtCompound::copy);
    }

    public MutableText describeContents() {
        return Text.translatable("message.minimes.contents", tiles.size(), gridSize);
    }

    @Override
    protected void writeData(WriteView view) {
        view.put("payload", NbtCompound.CODEC, createDataTag());
    }

    @Override
    protected void readData(ReadView view) {
        view.read("payload", NbtCompound.CODEC).ifPresent(this::readFromDataTag);
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    private void markForSync() {
        if (world != null) {
            markDirty();
            world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    private NbtCompound createDataTag() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("gridSize", gridSize);
        NbtList tileList = new NbtList();
        for (MiniMeTile tile : tiles) {
            tileList.add(tile.toNbt());
        }
        nbt.put("tiles", tileList);
        nbt.putInt("count", tiles.size());
        if (structureData != null) {
            nbt.put("structure", structureData.copy());
        }
        nbt.putIntArray("size", new int[]{gridSize, gridSize, gridSize});
        nbt.putIntArray("min", new int[]{0, 0, 0});
        return nbt;
    }

    private void readFromDataTag(NbtCompound nbt) {
        int storedSize = nbt.getInt("gridSize", DEFAULT_GRID_SIZE);
        gridSize = Math.max(1, storedSize);
        tiles.clear();
        NbtList list = nbt.getListOrEmpty("tiles");
        for (NbtElement element : list) {
            if (element instanceof NbtCompound tileTag) {
                tiles.add(MiniMeTile.fromNbt(tileTag));
            }
        }
        structureData = nbt.getCompound("structure").map(NbtCompound::copy).orElse(null);
    }
}
