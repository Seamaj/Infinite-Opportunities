package com.james.inf.entity.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.silverfish.SilverfishModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class AmongRenderer extends MobRenderer<AmongUs, AmongRenderState, AmongModel>  {
    private static final Identifier AMONG_LOCATION = Identifier.withDefaultNamespace("textures/entity/amongus/among_texture.png");
    public AmongRenderer(EntityRendererProvider.Context context) {
		super(context, new AmongModel(context.bakeLayer(AmongModel.LAYER_LOCATION)), 0.3F);
	}

    public Identifier getTextureLocation(AmongRenderState amongRenderState) {
        return AMONG_LOCATION;
    }

    @Override
    public AmongRenderState createRenderState() {
        return new AmongRenderState();
    }

    public void extractRenderState(AmongUs among, AmongRenderState amongRenderState, float f) {
		super.extractRenderState(among, amongRenderState, f);
		amongRenderState.idleState.copyFrom(among.idleState);
		amongRenderState.walkState.copyFrom(among.walkState);
	}
}
