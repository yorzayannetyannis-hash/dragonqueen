package com.dragonqueen.item;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

/** Objets du mod. La Queen's Blade est une épée de netherite renforcée, réservée aux Dragons. */
public final class ModItems {
    private ModItems() {}

    public static Item QUEEN_BLADE;

    public static void register() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("dragonqueen", "queen_blade"));
        QUEEN_BLADE = Registry.register(BuiltInRegistries.ITEM, key,
                new Item(new Item.Properties().setId(key).sword(ToolMaterial.NETHERITE, 5.0f, -2.2f).rarity(Rarity.EPIC)));
    }
}
