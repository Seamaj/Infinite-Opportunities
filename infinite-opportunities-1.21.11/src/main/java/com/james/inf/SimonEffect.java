package com.james.inf;

import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.core.Rotations;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;

public class SimonEffect extends MobEffect {
	boolean invulnerable = true;
	boolean size = true;
	boolean interact = false;
	Brain brain;
    protected SimonEffect() {
        super(MobEffectCategory.HARMFUL, 0x000000); // Color code for the effect. Is black.
    }
    @Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		// In our case, we just make it return true so that it applies the effect every tick
		if (duration < 2) {
			invulnerable = false;
			size = false;
			interact = true;
		} else {
			invulnerable = true;
			size = true;
			interact = false;
		}
		return true;
	}
    // Called when the effect is applied.
	@Override
	public boolean applyEffectTick(ServerLevel world, LivingEntity entity, int amplifier) {
		if (entity instanceof LivingEntity) {
			((LivingEntity) entity).setInvulnerable(invulnerable);
			
		}

		return super.applyEffectTick(world, entity, amplifier);
	}

}

