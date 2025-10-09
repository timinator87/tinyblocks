package com.minimes.block;

import com.minimes.MiniMesMod;
import com.minimes.block.entity.MiniMesBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Primary block that stores MiniMe voxel subdivisions inside its associated block entity.
 */
public class MiniMesBlock extends BlockWithEntity {
    public static final MiniMesBlock BLOCK = new MiniMesBlock(Settings.create()
        .strength(2.0f, 6.0f)
        .sounds(BlockSoundGroup.STONE)
        .nonOpaque());
    public static final MapCodec<MiniMesBlock> CODEC = MapCodec.unit(() -> BLOCK);

    private MiniMesBlock(Settings settings) {
        super(settings);
    }

    public static void register() {
        MiniMesMod.registerBlockWithItem("minimes_block", BLOCK, new Item.Settings());
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Nullable
    @Override
    public MiniMesBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new MiniMesBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof MiniMesBlockEntity miniMes) {
                player.sendMessage(miniMes.describeContents(), false);
            }
        }
        return ActionResult.SUCCESS;
    }
}
