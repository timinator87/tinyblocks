package com.minimes.item;

import com.minimes.block.entity.MiniMesBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Debug-oriented wrench that provides lightweight inspection utilities.
 */
public class MiniWrenchItem extends Item {
    public MiniWrenchItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }
        BlockPos pos = context.getBlockPos();
        BlockEntity entity = world.getBlockEntity(pos);
        if (entity instanceof MiniMesBlockEntity minimes) {
            int tileCount = minimes.streamBoxes().mapToInt(box -> 1).sum();
            if (context.getPlayer() != null) {
                context.getPlayer().sendMessage(Text.translatable("item.minimes.mini_wrench.inspect", tileCount).formatted(Formatting.AQUA), true);
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }
}
