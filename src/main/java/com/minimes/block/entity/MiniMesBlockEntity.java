package com.minimes.block.entity;

import com.minimes.block.MiniMesBlock;
import com.minimes.block.entity.data.MiniMesBox;
import com.minimes.block.entity.data.MiniMesStructureMetadata;
import com.minimes.block.entity.data.MiniMesTile;
import com.minimes.grid.MiniMesGridSettings;
import com.minimes.registry.MiniMesBlockEntityTypes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Stores the MiniMes tile data for a single Minecraft block space.
 */
public class MiniMesBlockEntity extends BlockEntity {
    private final List<MiniMesTile> tiles = new ArrayList<>();
    private Vec3i gridSize = new Vec3i(MiniMesGridSettings.DEFAULT.defaultSize(), MiniMesGridSettings.DEFAULT.defaultSize(), MiniMesGridSettings.DEFAULT.defaultSize());
    private MiniMesStructureMetadata structureMetadata;
    private VoxelShape outlineShape = VoxelShapes.empty();
    private VoxelShape collisionShape = VoxelShapes.empty();
    private boolean dirtyShapes = true;

    public MiniMesBlockEntity(BlockPos pos, BlockState state) {
        super(MiniMesBlockEntityTypes.MINIMES_BLOCK_ENTITY, pos, state);
    }

    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    public Vec3i getGridSize() {
        return gridSize;
    }

    public Stream<MiniMesBox> streamBoxes() {
        return tiles.stream().flatMap(tile -> tile.boxes().stream());
    }

    public List<MiniMesTile> getTiles() {
        return List.copyOf(tiles);
    }

    public void replaceTiles(Collection<MiniMesTile> newTiles, Vec3i gridSize) {
        this.tiles.clear();
        this.tiles.addAll(newTiles);
        this.gridSize = sanitizeGrid(gridSize);
        this.dirtyShapes = true;
        markDirtyAndSync();
    }

    public void addTile(MiniMesTile tile) {
        this.tiles.add(tile);
        this.dirtyShapes = true;
        markDirtyAndSync();
    }

    public boolean removeTile(MiniMesBox target) {
        boolean changed = false;
        Iterator<MiniMesTile> iterator = tiles.iterator();
        while (iterator.hasNext()) {
            MiniMesTile tile = iterator.next();
            if (tile.contains(target)) {
                iterator.remove();
                changed = true;
            }
        }
        if (changed) {
            this.dirtyShapes = true;
            markDirtyAndSync();
        }
        return changed;
    }

    public void setStructureMetadata(@Nullable MiniMesStructureMetadata metadata) {
        this.structureMetadata = metadata;
        markDirtyAndSync();
    }

    public Optional<MiniMesStructureMetadata> getStructureMetadata() {
        return Optional.ofNullable(structureMetadata);
    }

    public VoxelShape getOutlineShape() {
        ensureShapes();
        return outlineShape;
    }

    public VoxelShape getCollisionShape() {
        ensureShapes();
        return collisionShape;
    }

    private void ensureShapes() {
        if (!dirtyShapes) {
            return;
        }
        VoxelShape outline = VoxelShapes.empty();
        VoxelShape collision = VoxelShapes.empty();
        double scaleX = 1.0 / gridSize.getX();
        double scaleY = 1.0 / gridSize.getY();
        double scaleZ = 1.0 / gridSize.getZ();
        for (MiniMesTile tile : tiles) {
            for (MiniMesBox box : tile.boxes()) {
                VoxelShape shape = VoxelShapes.cuboid(box.minX() * scaleX, box.minY() * scaleY, box.minZ() * scaleZ, box.maxX() * scaleX, box.maxY() * scaleY, box.maxZ() * scaleZ);
                outline = VoxelShapes.union(outline, shape);
                if (!tile.isInvisible()) {
                    collision = VoxelShapes.union(collision, shape);
                }
            }
        }
        this.outlineShape = outline.isEmpty() ? VoxelShapes.empty() : outline.simplify();
        this.collisionShape = collision.isEmpty() ? VoxelShapes.empty() : collision.simplify();
        this.dirtyShapes = false;
    }

    public Box toLocalBox(MiniMesBox box) {
        double scaleX = 1.0 / gridSize.getX();
        double scaleY = 1.0 / gridSize.getY();
        double scaleZ = 1.0 / gridSize.getZ();
        return new Box(box.minX() * scaleX, box.minY() * scaleY, box.minZ() * scaleZ, box.maxX() * scaleX, box.maxY() * scaleY, box.maxZ() * scaleZ);
    }

    public void updateGridFromState(BlockState state) {
        if (state.contains(MiniMesBlock.GRID)) {
            int grid = state.get(MiniMesBlock.GRID);
            this.gridSize = sanitizeGrid(new Vec3i(grid, grid, grid));
            this.dirtyShapes = true;
        }
    }

    @Override
    protected void writeData(WriteView view) {
        view.putInt("Count", tiles.size());
        view.putIntArray("Min", new int[]{0, 0, 0});
        view.putIntArray("Size", new int[]{gridSize.getX(), gridSize.getY(), gridSize.getZ()});
        WriteView.ListView tileList = view.getList("Tiles");
        for (MiniMesTile tile : tiles) {
            tile.writeTo(tileList.add());
        }
        if (structureMetadata != null) {
            structureMetadata.writeTo(view.get("Structure"));
        }
    }

    @Override
    protected void readData(ReadView view) {
        this.tiles.clear();
        view.getOptionalListReadView("Tiles").ifPresent(list ->
                list.stream().forEach(tileView -> MiniMesTile.from(tileView).ifPresent(tiles::add)));
        int[] size = view.getOptionalIntArray("Size").orElseGet(() -> new int[]{gridSize.getX(), gridSize.getY(), gridSize.getZ()});
        if (size.length == 3) {
            this.gridSize = sanitizeGrid(new Vec3i(size[0], size[1], size[2]));
        }
        this.structureMetadata = view.getOptionalReadView("Structure").map(MiniMesStructureMetadata::from).orElse(null);
        this.dirtyShapes = true;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    public void markDirtyAndSync() {
        markDirty();
        if (world == null) {
            return;
        }
        if (!world.isClient()) {
            BlockState state = getCachedState();
            if (state.contains(MiniMesBlock.GRID) && state.get(MiniMesBlock.GRID) != gridSize.getX()) {
                world.setBlockState(pos, state.with(MiniMesBlock.GRID, gridSize.getX()), Block.NOTIFY_LISTENERS);
            }
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.getChunkManager().markForUpdate(getPos());
            }
            world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    private Vec3i sanitizeGrid(Vec3i candidate) {
        int x = Math.max(1, candidate.getX());
        int y = Math.max(1, candidate.getY());
        int z = Math.max(1, candidate.getZ());
        return new Vec3i(x, y, z);
    }
}
