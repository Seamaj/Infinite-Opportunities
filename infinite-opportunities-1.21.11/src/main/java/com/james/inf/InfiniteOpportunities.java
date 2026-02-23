package com.james.inf;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import com.james.inf.infclient;
import com.james.inf.entity.ModEntities;
import com.james.inf.entity.custom.AmongModel;
import com.james.inf.entity.custom.AmongRenderer;
import com.james.inf.item.ModItems;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InfiniteOpportunities implements ModInitializer {
	public static final String MOD_ID = "inf";
	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(SetPlayerMotionS2CPayload.ID, SetPlayerMotionS2CPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(GiveRaveEffectPayload.ID, GiveRaveEffectPayload.CODEC);
		InfEffects.load();
		ModEntities.register();
		ModItems.registerMe();
		ServerPlayNetworking.registerGlobalReceiver(GiveRaveEffectPayload.ID, (payload, context) -> {
			Entity entity = context.player().level().getEntity(payload.entityId());
			if (entity instanceof LivingEntity livingEntity) {
				livingEntity.addEffect(new MobEffectInstance(InfEffects.RAVE, 1, 0));
	}});
			
			// This code runs as soon as Minecraft is in a mod-load-ready state.
			// However, some things (like resources) may still be uninitialized.
			// Proceed with mild caution.
		LOGGER.info("Hello Fabric world!");
	}
}