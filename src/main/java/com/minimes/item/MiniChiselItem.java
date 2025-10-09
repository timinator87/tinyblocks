package com.minimes.item;

import com.minimes.block.MiniMesBlock;
import com.minimes.block.entity.MiniMesBlockEntity;
import com.minimes.block.entity.data.MiniMesBox;
import com.minimes.block.entity.data.MiniMesColor;
import com.minimes.block.entity.data.MiniMesTile;
import com.minimes.block.entity.data.MiniMesTileFlag;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

import java.util.List;
import java.util.EnumSet;

/**
 * Simplified placement tool for prototyping MiniMes tile editing.
 */
public class MiniChiselItem extends Item {
    public MiniChiselItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        if (!(world.getBlockState(pos).getBlock() instanceof MiniMesBlock)) {
            return ActionResult.PASS;
        }
        if (!(world.getBlockEntity(pos) instanceof MiniMesBlockEntity minimes)) {
            return ActionResult.PASS;
        }

        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        Vec3i grid = minimes.getGridSize();
        Vec3d local = context.getHitPos().subtract(pos.getX(), pos.getY(), pos.getZ());
        int cellX = MathHelper.clamp((int) Math.floor(local.x * grid.getX()), 0, grid.getX() - 1);
        int cellY = MathHelper.clamp((int) Math.floor(local.y * grid.getY()), 0, grid.getY() - 1);
        int cellZ = MathHelper.clamp((int) Math.floor(local.z * grid.getZ()), 0, grid.getZ() - 1);
        MiniMesBox target = new MiniMesBox(cellX, cellY, cellZ, cellX + 1, cellY + 1, cellZ + 1);

        PlayerEntity player = context.getPlayer();
        if (player != null && player.isSneaking()) {
            boolean removed = minimes.removeTile(target);
            if (removed) {
                world.playSound(null, pos, SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS, 0.4f, 1.2f);
            }
            return removed ? ActionResult.SUCCESS : ActionResult.PASS;
        }

        Block block = Blocks.WHITE_CONCRETE;
        if (player != null) {
            ItemStack otherHand = player.getStackInHand(context.getHand() == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
            if (otherHand.getItem() instanceof net.minecraft.item.BlockItem blockItem) {
                block = blockItem.getBlock();
            }
        }

        MiniMesTile tile = new MiniMesTile(List.of(target), block.getDefaultState(), MiniMesColor.WHITE, EnumSet.noneOf(MiniMesTileFlag.class));
        minimes.addTile(tile);
        world.playSound(null, pos, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.35f, 1.0f);
        return ActionResult.SUCCESS;
    }
}
