package com.james.inf.entity.custom;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class AmongRenderState extends LivingEntityRenderState {
    public final AnimationState idleState = new AnimationState();
	public final AnimationState walkState = new AnimationState();    

}
