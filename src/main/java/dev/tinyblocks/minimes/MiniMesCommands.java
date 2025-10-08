package dev.tinyblocks.minimes;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

import dev.tinyblocks.minimes.item.MiniChiselItem;
import net.minecraft.item.ItemStack;
import net.minecraft.command.argument.IdentifierArgumentType;

public final class MiniMesCommands {
    private MiniMesCommands() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("minimes")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("give_chisel")
                        .executes(context -> giveChisel(context.getSource())))
                .then(CommandManager.literal("set_filter")
                        .then(CommandManager.argument("block", IdentifierArgumentType.identifier())
                                .executes(context -> setFilter(context.getSource(), IdentifierArgumentType.getIdentifier(context, "block"))))));
    }

    private static int giveChisel(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ItemStack stack = new ItemStack(MiniMes.MINI_CHISEL_ITEM);
        MiniChiselItem.setFilterState(stack, Blocks.OAK_PLANKS.getDefaultState());
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
        source.sendFeedback(() -> Text.literal("Gave Mini Chisel."), false);
        return 1;
    }

    private static int setFilter(ServerCommandSource source, Identifier id) {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ItemStack stack = player.getMainHandStack();
        if (!(stack.getItem() instanceof MiniChiselItem)) {
            source.sendError(Text.literal("Hold a Mini Chisel to set its filter."));
            return 0;
        }
        Block block = Registries.BLOCK.getOrEmpty(id).orElse(null);
        if (block == null || block == Blocks.AIR) {
            source.sendError(Text.literal("Unknown block: " + id));
            return 0;
        }
        MiniChiselItem.setFilterState(stack, block.getDefaultState());
        source.sendFeedback(() -> Text.literal("Mini Chisel filter set to " + id.toString()), false);
        return 1;
    }
}
