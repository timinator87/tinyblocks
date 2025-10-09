package com.minimes.registry;

import com.minimes.MiniMes;
import com.minimes.item.MiniChiselItem;
import com.minimes.item.MiniHammerItem;
import com.minimes.item.MiniWrenchItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

/**
 * Registers MiniMes items and the creative tab.
 */
public final class MiniMesItems {
    public static final Item MINI_HAMMER = register("mini_hammer", new MiniHammerItem(new Item.Settings().maxCount(1)));
    public static final Item MINI_CHISEL = register("mini_chisel", new MiniChiselItem(new Item.Settings().maxCount(1)));
    public static final Item MINI_WRENCH = register("mini_wrench", new MiniWrenchItem(new Item.Settings().maxCount(1)));

    public static final RegistryKey<ItemGroup> ITEM_GROUP_KEY = RegistryKey.of(RegistryKeys.ITEM_GROUP, MiniMes.id("main"));

    private MiniMesItems() {
    }

    public static void init() {
        Registry.register(Registries.ITEM_GROUP, ITEM_GROUP_KEY, FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.minimes.main"))
                .icon(() -> new ItemStack(MiniMesBlocks.MINIMES_BLOCK))
                .entries((context, entries) -> {
                    entries.add(MiniMesBlocks.MINIMES_BLOCK);
                    entries.add(MINI_HAMMER);
                    entries.add(MINI_CHISEL);
                    entries.add(MINI_WRENCH);
                })
                .build());
    }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, MiniMes.id(name), item);
    }
}
