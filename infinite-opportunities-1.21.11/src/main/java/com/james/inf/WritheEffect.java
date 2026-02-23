package com.james.inf;

import java.util.Set;

import com.james.inf.SetPlayerMotionS2CPayload;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.S2CConfigurationChannelEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Rotations;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;

public class WritheEffect extends MobEffect {
    protected WritheEffect() {
        super(MobEffectCategory.NEUTRAL, 0x800080); // Color code for the effect. Is Purplish black.
    }
    @Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		// In our case, we just make it return true so that it applies the effect every tick
		return true;
	}
    // Called when the effect is applied.
	@Override
	public boolean applyEffectTick(ServerLevel world, LivingEntity entity, int amplifier) {
		Vec3 motion = new Vec3(
				entity.getDeltaMovement().x + (Math.random() - 0.5) * (0.1 * amplifier),
                entity.getDeltaMovement().y + (Math.random() - 0.5) * (0.1 * amplifier),
                entity.getDeltaMovement().z + (Math.random() - 0.5) * (0.1 * amplifier));
		Vec3 currentMotion = entity.getDeltaMovement();
		if (entity instanceof Player) {
			if (world.isClientSide()) {
				((Player) entity).addDeltaMovement(motion);
			} else {
				SetPlayerMotionS2CPayload payload = new SetPlayerMotionS2CPayload(motion, currentMotion);
				ServerPlayNetworking.send((ServerPlayer) entity, payload);
			}
			
		} else {
			// Makes the player move erratically in random directions, like they are writhing.
            ((LivingEntity) entity).setDeltaMovement(motion);
		}

		return super.applyEffectTick(world, entity, amplifier);
	}

}

