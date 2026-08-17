package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import org.joml.Quaternionf;

import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;

public class ScaryMonstersSkinView extends StandSkinsScreen.SkinView {

	public ScaryMonstersSkinView(StandType standType, StandSkin skin, StandSkinsScreen screen, 
			int x, int y, int standY, int row, int column, boolean isBottomRow) {
		super(standType, skin, screen, x, y, standY, row, column, isBottomRow);
	}

	@Override
	public void renderStand(GuiGraphics gui, int mouseX, int mouseY, float ticks, boolean isHovered, 
			float posX, float posY, float scale, float scaleZoom, 
			float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
		Model model = ReplacePlayerModelWithDino.getDioSaurModel(skin);
		if (model == null) return;
		RotpAnimDefinition anim = skin.getAnimation(ReplacePlayerModelWithDino.SM_DIOSAUR_ANIMS_PATH, ReplacePlayerModelWithDino.IDLE_ANIM);
		ResourceLocation texture = skin.getTexture(ReplacePlayerModelWithDino.SM_DIOSAUR_TEXTURE_PATH);
		
		renderModel(gui, posX, posY, ticks, 
				model, anim, texture, 
				scale, scaleZoom, yRot, xRot, xOffsetRatio, yOffsetRatio);
	}
	
	@Override
	public void renderInStandInfo(GuiGraphics gui, int mouseX, int mouseY, float ticks, 
			float windowX, float windowY, float scale) {
		Model model = ReplacePlayerModelWithDino.getDioSaurModel(skin);
		if (model == null) return;
		RotpAnimDefinition anim = skin.getAnimation(ReplacePlayerModelWithDino.SM_DIOSAUR_ANIMS_PATH, ReplacePlayerModelWithDino.IDLE_ANIM);
		ResourceLocation texture = skin.getTexture(ReplacePlayerModelWithDino.SM_DIOSAUR_TEXTURE_PATH);
		
		PoseStack poseStack = gui.pose();
		
		poseStack.pushPose();
		poseStack.translate(0, 0, -100);
		
		renderModel(gui, windowX + 60, windowY + 145, 0, 
				model, anim, texture, 
				scale, 1, 0, 0, 0, 0);
		
		poseStack.popPose();
	}

	public void renderModel(GuiGraphics gui, float posX, float posY, float ticks, 
			Model model, RotpAnimDefinition anim, ResourceLocation texture, 
			float scale, float scaleZoom, float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
		Quaternionf rotation = new Quaternionf()
				.rotateX(xRot)
				.rotateY(yRot);

		PoseStack poseStack = gui.pose();
		poseStack.pushPose();
		poseStack.translate(posX, posY, 350.0);
		poseStack.translate(xOffsetRatio, yOffsetRatio, 0);
		poseStack.scale(-scale, scale, scale);
		poseStack.scale(scaleZoom, scaleZoom, scaleZoom);
		poseStack.mulPose(rotation);
		poseStack.mulPose(Axis.YP.rotationDegrees(150));
		poseStack.translate(0, -1.25, 0);
		gui.flush();
		Lighting.setupForEntityInInventory();
		EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();

		renderManager.setRenderShadow(false);
		RenderSystem.runAsFancy(() -> {
			MultiBufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
			VertexConsumer vertexConsumer = bufferSource.getBuffer(model.renderType(texture));
			if (anim != null) {
				float seconds = anim.getAnimTime(ticks);
				AnimFramePose pose = anim.calcAnimPose(seconds, 1, null, null);
				RotpAnimDefinition.animate(model, pose);
			}
			model.renderToBuffer(poseStack, vertexConsumer, ClientUtil.MAX_LIGHT, ClientUtil.NO_OVERLAY);
		});

		gui.flush();
		renderManager.setRenderShadow(true);
		poseStack.popPose();

		Lighting.setupFor3DItems();
	}
}
