package com.minimes.item;

import com.minimes.block.MiniMesBlock;
import com.minimes.block.entity.MiniMesBlockEntity;
import com.minimes.block.entity.data.MiniMesColor;
import com.minimes.block.entity.data.MiniMesTile;
import com.minimes.grid.MiniMesGridSettings;
import com.minimes.registry.MiniMesBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

import java.util.List;

/**
 * The Mini Hammer converts vanilla blocks into MiniMes tiles.
 */
public class MiniHammerItem extends Item {
    public MiniHammerItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (state.isAir() || state.getBlock() instanceof MiniMesBlock) {
            return ActionResult.PASS;
        }

        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        int grid = MiniMesGridSettings.DEFAULT.defaultSize();
        BlockState miniState = MiniMesBlocks.MINIMES_BLOCK.getDefaultState().with(MiniMesBlock.GRID, grid);
        BlockEntity originalBlockEntity = world.getBlockEntity(pos);

        PlayerEntity player = context.getPlayer();
        ServerWorld serverWorld = world instanceof ServerWorld sw ? sw : null;

        if (!world.setBlockState(pos, miniState, Block.NOTIFY_ALL)) {
            return ActionResult.PASS;
        }

        if (serverWorld != null && player != null && !player.isCreative()) {
            Block.dropStacks(state, serverWorld, pos, originalBlockEntity, player, context.getStack());
        }

        if (world.getBlockEntity(pos) instanceof MiniMesBlockEntity minimes) {
            minimes.replaceTiles(List.of(MiniMesTile.fullCube(state, MiniMesColor.WHITE, grid)), new Vec3i(grid, grid, grid));
        }

        return ActionResult.SUCCESS;
    }
}
