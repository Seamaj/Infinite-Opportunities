package com.james.inf.entity;

import org.jetbrains.annotations.NotNull;

import com.james.inf.InfiniteOpportunities;
import com.james.inf.entity.custom.AmongUs;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final EntityType<@NotNull AmongUs> AMONG_US = Registry.register(
        BuiltInRegistries.ENTITY_TYPE, 
        Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "among_us"), 
        EntityType.Builder.of(AmongUs::new,MobCategory.MONSTER)
        .sized(1f, 1f)
        .build(ResourceKey.create(
                            Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "among_us")
                        ))
    );
    

    public static void register() {
            System.out.println("Registering ModEntities for " + InfiniteOpportunities.MOD_ID);
            FabricDefaultAttributeRegistry.register(AMONG_US, AmongUs.createAttributes());
    }
}
