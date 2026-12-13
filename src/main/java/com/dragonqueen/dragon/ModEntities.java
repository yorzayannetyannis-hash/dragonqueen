package com.dragonqueen.dragon;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Entités du mod. */
public final class ModEntities {
    private ModEntities() {}

    public static EntityType<PersonalDragon> PERSONAL_DRAGON;

    public static void register() {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath("dragonqueen", "personal_dragon"));
        PERSONAL_DRAGON = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                EntityType.Builder.of(PersonalDragon::new, MobCategory.CREATURE)
                        .sized(2.6f, 1.4f)
                        .build(key));
        FabricDefaultAttributeRegistry.register(PERSONAL_DRAGON, PersonalDragon.createAttributes());
    }
}
