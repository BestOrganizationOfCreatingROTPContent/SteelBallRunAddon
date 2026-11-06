package com.bocrc.ripples_balls.jojoimpl.body_parts.client;

import java.util.List;

import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class SeveredPartRenderer extends EntityRenderer<SeveredPartEntity> {
	private final PlayerModel<LivingEntity> _fallbackModel;

	public SeveredPartRenderer(EntityRendererProvider.Context context) {
		super(context);
		_fallbackModel = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
	}

	@Override
	public void render(SeveredPartEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		BodyPartType partType = entity.getPartType();
		LivingEntity owner = entity.getOwner();
		Model model = _fallbackModel;
		ResourceLocation texture = DefaultPlayerSkin.getDefaultTexture();
		if (owner != null && entityRenderDispatcher.getRenderer(owner) instanceof LivingEntityRenderer<?, ?> ownerRenderer
				&& BodyPartsModelParser.parse(ownerRenderer.getModel()).parts.containsKey(partType)) {
			model = ownerRenderer.getModel();
			texture = getOwnerTexture(ownerRenderer, owner);
		}

		List<ModelPart> parts = BodyPartsModelParser.parse(model).getModelParts(partType);
		if (parts.isEmpty()) return;
		ModelPart mainPart = parts.get(0);
		if (mainPart.cubes.isEmpty()) return;

		float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
		float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
		for (ModelPart.Cube cube : mainPart.cubes) {
			minX = Math.min(minX, cube.minX);
			minY = Math.min(minY, cube.minY);
			minZ = Math.min(minZ, cube.minZ);
			maxX = Math.max(maxX, cube.maxX);
			maxY = Math.max(maxY, cube.maxY);
			maxZ = Math.max(maxZ, cube.maxZ);
		}
		float centerX = (minX + maxX) / 2;
		float centerY = (minY + maxY) / 2;
		float centerZ = (minZ + maxZ) / 2;

		boolean head = partType == BodyPartType.HEAD;
		boolean held = !head && entity.isPassenger() && !entity.isCarried();
		boolean lying = !head && !held && !entity.isReturning() && !entity.isCarried();
		float halfHeight = (lying ? maxZ - minZ : maxY - minY) / 32;

		poseStack.pushPose();
		if (owner != null) {
			float scale = owner.getScale();
			poseStack.scale(scale, scale, scale);
		}
		float yRot = head || held
				? Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot)
				: Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
		poseStack.translate(0, halfHeight, 0);
		poseStack.mulPose(Axis.YP.rotationDegrees(180 - yRot));
		poseStack.scale(-1, -1, 1);

		if (head) {
			poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
		}
		else if (held) {
			poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) - 90));
		}
		else if (lying) {
			poseStack.mulPose(Axis.XP.rotationDegrees(90));
		}
		else if (entity.isReturning()) {
			Vec3 motion = entity.getDeltaMovement();
			if (motion.lengthSqr() > 0.001) {
				float elevation = (float) (Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG);
				poseStack.mulPose(Axis.XP.rotationDegrees(90 - elevation));
			}
		}

		VertexConsumer vertexConsumer = buffer.getBuffer(model.renderType(texture));
		int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
		PartPose mainPose = mainPart.getInitialPose();
		for (ModelPart part : parts) {
			PartPose pose = part.getInitialPose();
			renderDetached(part, pose.x - mainPose.x - centerX, pose.y - mainPose.y - centerY, pose.z - mainPose.z - centerZ,
					poseStack, vertexConsumer, packedLight, overlay);
		}

		poseStack.popPose();
		super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
	}

	private static void renderDetached(ModelPart part, float x, float y, float z, PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int overlay) {
		PartPose pose = part.storePose();
		boolean visible = part.visible;
		float xScale = part.xScale;
		float yScale = part.yScale;
		float zScale = part.zScale;

		part.loadPose(PartPose.offset(x, y, z));
		part.visible = true;
		part.xScale = 1;
		part.yScale = 1;
		part.zScale = 1;
		part.render(poseStack, vertexConsumer, packedLight, overlay);

		part.loadPose(pose);
		part.visible = visible;
		part.xScale = xScale;
		part.yScale = yScale;
		part.zScale = zScale;
	}

	@SuppressWarnings("unchecked")
	private static <T extends LivingEntity> ResourceLocation getOwnerTexture(LivingEntityRenderer<?, ?> renderer, LivingEntity owner) {
		return ((LivingEntityRenderer<T, ?>) renderer).getTextureLocation((T) owner);
	}

	@Override
	public ResourceLocation getTextureLocation(SeveredPartEntity entity) {
		return DefaultPlayerSkin.getDefaultTexture();
	}
}
