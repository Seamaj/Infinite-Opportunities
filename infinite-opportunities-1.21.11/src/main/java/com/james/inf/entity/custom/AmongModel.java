package com.james.inf.entity.custom;

import java.util.Arrays;

import com.james.inf.InfiniteOpportunities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class AmongModel extends EntityModel<EntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "among_us"), "main");
	private final ModelPart legs;
	private final ModelPart left_leg;
	private final ModelPart right_leg;
	private final ModelPart body;
    private final ModelPart[] bodyParts = new ModelPart[4];
    private final ModelPart[] bodyLayers = new ModelPart[1];
	private final KeyframeAnimation idle;
	private final KeyframeAnimation walk;
	

	public AmongModel(ModelPart root) {
        super(root);
		this.legs = root.getChild("legs");
		this.left_leg = this.legs.getChild("left_leg");
		this.right_leg = this.legs.getChild("right_leg");
		this.body = root.getChild("body");
		this.idle = AmongAnimations.idle.bake(root);
		this.walk = AmongAnimations.walk.bake(root);

	    //Arrays.setAll(this.bodyParts, i -> root.getChild(getSegmentName(i)));
		//Arrays.setAll(this.bodyLayers, i -> root.getChild(getLayerName(i)));
	/*}

	private static String getLayerName(int i) {
		return "layer" + i;
	}

	private static String getSegmentName(int i) {
		return "segment" + i;
	*/}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition legs = partdefinition.addOrReplaceChild("legs", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, -3.0F));

		PartDefinition left_leg = legs.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(28, 8).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 0.0F));

		PartDefinition right_leg = legs.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(28, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 6.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -12.0F, -5.0F, 4.0F, 12.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 22).addBox(-7.0F, -11.0F, -4.0F, 5.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(26, 22).addBox(2.0F, -11.0F, -4.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public void setupAnim(AmongRenderState entityRenderState) {
        super.setupAnim(entityRenderState);
		this.walk.apply(entityRenderState.walkState, entityRenderState.ageInTicks);
		this.idle.apply(entityRenderState.idleState, entityRenderState.ageInTicks);
		System.out.println("Ran the setupAnim method in AmongModel");
		

        /*for (ModelPart bodyPart : this.bodyParts) {
            bodyPart.setInitialPose(bodyPart.getInitialPose());
            AmongAnimations.idle.bake(bodyPart);
            AmongAnimations.walk.bake(bodyPart);
        }*/
        


	}

	/*@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		legs.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		body.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}*/
}
