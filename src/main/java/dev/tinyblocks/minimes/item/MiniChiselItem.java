package dev.tinyblocks.minimes.item;

import dev.tinyblocks.minimes.block.MiniBlock;
import dev.tinyblocks.minimes.block.entity.MiniBlockEntity;
import dev.tinyblocks.minimes.client.net.MiniMesClientNetworking;
import dev.tinyblocks.minimes.util.BoxInt;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class MiniChiselItem extends Item {
    private static final String KEY_FILTER = "filter_state";
    private static final String KEY_MODE = "mode";
    private static final int DEFAULT_COLOR = 0xFFFFFFFF;

    private static final ClientState CLIENT_STATE = new ClientState();

    public MiniChiselItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            if (!world.isClient) {
                Mode next = getMode(stack).toggle();
                setMode(stack, next);
                user.sendMessage(Text.translatable("item.minimes.mini_chisel.mode", next.getDisplayName()), true);
            }
            return TypedActionResult.success(stack, world.isClient);
        }
        return TypedActionResult.pass(stack);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        if (!(world.getBlockState(pos).getBlock() instanceof MiniBlock)) {
            return ActionResult.PASS;
        }

        if (world.isClient) {
            BlockHitResult hitResult = context.getHitResult();
            Vec3d local = hitResult.getPos().subtract(Vec3d.of(pos));
            int gx = toGridCoordinate(local.x);
            int gy = toGridCoordinate(local.y);
            int gz = toGridCoordinate(local.z);

            ClientState state = CLIENT_STATE;
            if (!state.hasAnchor() || !state.anchorPos().equals(pos)) {
                state.setAnchor(pos, gx, gy, gz);
            } else {
                BoxInt box = state.buildBox(gx, gy, gz);
                if (box.isValid()) {
                    Mode mode = getMode(context.getStack());
                    if (mode == Mode.ADD) {
                        BlockState filter = getFilterState(context.getStack());
                        MiniMesClientNetworking.sendAdd(pos, filter, DEFAULT_COLOR, box);
                    } else {
                        MiniMesClientNetworking.sendRemove(pos, box);
                    }
                }
                state.clear();
            }
        }

        return ActionResult.success(world.isClient);
    }

    public static Mode getMode(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains(KEY_MODE, NbtElement.STRING_TYPE)) {
            try {
                return Mode.valueOf(nbt.getString(KEY_MODE));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return Mode.ADD;
    }

    public static void setMode(ItemStack stack, Mode mode) {
        stack.getOrCreateNbt().putString(KEY_MODE, mode.name());
    }

    public static BlockState getFilterState(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains(KEY_FILTER, NbtElement.COMPOUND_TYPE)) {
            try {
                return NbtHelper.toBlockState(nbt.getCompound(KEY_FILTER));
            } catch (Exception ignored) {
            }
        }
        BlockState fallback = Blocks.OAK_PLANKS.getDefaultState();
        setFilterState(stack, fallback);
        return fallback;
    }

    public static void setFilterState(ItemStack stack, BlockState state) {
        stack.getOrCreateNbt().put(KEY_FILTER, NbtHelper.fromBlockState(state));
    }

    public static ClientState getClientState() {
        return CLIENT_STATE;
    }

    public static int toGridCoordinate(double value) {
        return MathHelper.clamp((int) Math.floor(value * MiniBlockEntity.GRID), 0, MiniBlockEntity.GRID - 1);
    }

    public enum Mode {
        ADD(Text.translatable("item.minimes.mini_chisel.mode.add")),
        REMOVE(Text.translatable("item.minimes.mini_chisel.mode.remove"));

        private final Text displayName;

        Mode(Text displayName) {
            this.displayName = displayName;
        }

        public Mode toggle() {
            return this == ADD ? REMOVE : ADD;
        }

        public Text getDisplayName() {
            return displayName;
        }
    }

    public static class ClientState {
        private BlockPos anchorPos;
        private int anchorX;
        private int anchorY;
        private int anchorZ;
        private BoxInt preview;

        public boolean hasAnchor() {
            return anchorPos != null;
        }

        public void setAnchor(BlockPos pos, int x, int y, int z) {
            this.anchorPos = pos.toImmutable();
            this.anchorX = x;
            this.anchorY = y;
            this.anchorZ = z;
            this.preview = null;
        }

        public void clear() {
            this.anchorPos = null;
            this.preview = null;
        }

        public BlockPos anchorPos() {
            return anchorPos;
        }

        public BoxInt buildBox(int x, int y, int z) {
            int minX = Math.min(anchorX, x);
            int minY = Math.min(anchorY, y);
            int minZ = Math.min(anchorZ, z);
            int maxX = Math.max(anchorX, x) + 1;
            int maxY = Math.max(anchorY, y) + 1;
            int maxZ = Math.max(anchorZ, z) + 1;
            maxX = Math.min(maxX, MiniBlockEntity.GRID);
            maxY = Math.min(maxY, MiniBlockEntity.GRID);
            maxZ = Math.min(maxZ, MiniBlockEntity.GRID);
            return new BoxInt(minX, minY, minZ, maxX, maxY, maxZ);
        }

        public void setPreview(@Nullable BoxInt box) {
            this.preview = box;
        }

        @Nullable
        public BoxInt preview() {
            return preview;
        }
    }
}
