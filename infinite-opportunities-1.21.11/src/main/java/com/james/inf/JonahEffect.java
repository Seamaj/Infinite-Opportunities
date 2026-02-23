package com.james.inf;

import net.minecraft.core.Rotations;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;

public class JonahEffect extends MobEffect {
    protected JonahEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x98D982); // Color code for the effect. Is Blueberry blue.
    }
    @Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		// In our case, we just make it return true so that it applies the effect every tick
		return true;
	}
    // Called when the effect is applied.
	@Override
	public boolean applyEffectTick(ServerLevel world, LivingEntity entity, int amplifier) {
		((LivingEntity) entity).forceSetRotation(0.1f * amplifier,true,0,true);
		

		return super.applyEffectTick(world, entity, amplifier);
	}

}

