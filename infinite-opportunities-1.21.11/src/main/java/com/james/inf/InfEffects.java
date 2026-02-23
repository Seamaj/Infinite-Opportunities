package com.james.inf;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public class InfEffects implements ModInitializer {
	public static final Holder<MobEffect> RAVE =
			Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "rave"), new RaveEffect());
    public static final Holder<MobEffect> WRITHE =
			Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "writhe"), new WritheEffect());
	public static final Holder<MobEffect> JONAH =
			Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "jonah"), new JonahEffect());
    public static final Holder<MobEffect> SIMON =
			Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "simon"), new SimonEffect());

    @Override
    public void onInitialize() {
        // ...
    }
    public static void load() {
        // ...
    }
}
