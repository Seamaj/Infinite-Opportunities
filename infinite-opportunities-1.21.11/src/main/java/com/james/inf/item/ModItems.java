package com.james.inf.item;

import java.util.function.Function;

import com.james.inf.InfiniteOpportunities;
import com.james.inf.entity.ModEntities;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public class ModItems {
    public static final SpawnEggItem SPAWN_AMONGUS = registerItem(
        "among_us_spawn_egg",
        SpawnEggItem::new,
        new Item.Properties().spawnEgg(ModEntities.AMONG_US)
    );
    


    public static <GenericItem extends Item> GenericItem  registerItem(String name, Function<Item.Properties, GenericItem> itemFactory, Item.Properties settings) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, name));
        GenericItem item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }
    public static void registerMe() {
        System.out.println("Registering ModItems for " + com.james.inf.InfiniteOpportunities.MOD_ID);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
		.register((itemGroup) -> itemGroup.accept(ModItems.SPAWN_AMONGUS));
    }
}
