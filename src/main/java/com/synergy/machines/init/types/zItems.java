package com.synergy.machines.init.types;

import static com.synergy.machines.Main.MODULE_ID;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class zItems {

    public static void register(IEventBus bus) {
        zItem.register(bus);
        zBlockItem.register(bus);
        zBucketItems.register(bus);
        zAddons.register(bus);
    }

    public static final DeferredRegister.Items zBucketItems = DeferredRegister.createItems(MODULE_ID);
    public static final DeferredRegister.Items zItem = DeferredRegister.createItems(MODULE_ID);
    public static final DeferredRegister.Items zBlockItem = DeferredRegister.createItems(MODULE_ID);
    public static final DeferredRegister.Items zAddons = DeferredRegister.createItems(MODULE_ID);

    public static final DeferredHolder<Item, Item> COBBLESTONE_GENERATOR_ADDON = zAddons.registerSimpleItem("cobblestone_generator_addon");
    public static final DeferredHolder<Item, Item> STONE_GENERATOR_ADDON = zAddons.registerSimpleItem("stone_generator_addon");
    public static final DeferredHolder<Item, Item> COBBLED_DEEPSLATE_GENERATOR_ADDON = zAddons.registerSimpleItem("cobbled_deepslate_generator_addon");
    public static final DeferredHolder<Item, Item> DEEPSLATE_GENERATOR_ADDON = zAddons.registerSimpleItem("deepslate_generator_addon");
    public static final DeferredHolder<Item, Item> NETHERRACK_GENERATOR_ADDON = zAddons.registerSimpleItem("netherrack_generator_addon");

    // TODO
    // wafer

}
