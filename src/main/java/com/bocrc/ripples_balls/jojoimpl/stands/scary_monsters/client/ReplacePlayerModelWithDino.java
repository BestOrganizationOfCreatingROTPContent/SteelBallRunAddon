package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import java.util.Optional;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityanim.SmoothAnimTransition;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.ScaryMonstersHitboxPart;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimatedEntity;
import com.github.standobyte.jojo.client.entityrender.LoadedModel;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import com.github.standobyte.jojo.event.client.RipplesCameraPostSetupEvent;
import com.github.standobyte.jojo.event.client.RipplesFirstPersonRenderEarlyEvent;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.effect.UserStandEffects;
import com.github.standobyte.jojo.subsystems.movement_input_sync.PlayerMovementInputData;
import com.github.standobyte.jojo.util.functions.UtilFunctions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ReplacePlayerModelWithDino {

	public static ResourceLocation SM_DIOSAUR_MODEL_PATH = RipplesAddon.resLoc("scary_monsters_full");
	public static ResourceLocation SM_DIOSAUR_TEXTURE_PATH = RipplesAddon.resLoc("textures/scary_monsters_full.png");
	public static ResourceLocation SM_DIOSAUR_ANIMS_PATH = SM_DIOSAUR_MODEL_PATH;
	public static ActionAnimIdentifier IDLE_ANIM = StandEntityRenderer.IDLE_ANIM;
	public static ActionAnimIdentifier WALK_ANIM = ActionAnimIdentifier.getOrCreate("walk");
	public static ActionAnimIdentifier SPRINT_ANIM = ActionAnimIdentifier.getOrCreate("run");
	
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void replacePlayerModel(ReplacePlayerModelEvent event) {
		LivingEntity entity = event.getEntity();
		Optional<? extends StandEffectInstance> targetedByTransformation = UserStandEffects.getEffectsTargetedBy(
				event.getEntity(), AddonStandAbilities.EFFECT_SM_SELF_FULL_TRANSFORM.get()).findAny();
		if (targetedByTransformation.isPresent()) {
			StandPower scaryMonstersUserPower = targetedByTransformation.get().getUserPower();
			if (scaryMonstersUserPower != null) {
				StandSkin scaryMonstersSkin = StandSkinsLoader.getInstance().getSkin(scaryMonstersUserPower);
				if (scaryMonstersSkin != null) {
					float partialTick = event.getPartialTick();
					PlayerMovementInputData input = PlayerMovementInputData.get(entity);
					
					PlayerModel model = getDioSaurModel(scaryMonstersSkin);
					ResourceLocation texture = scaryMonstersSkin.getTexture(SM_DIOSAUR_TEXTURE_PATH);
					
					ActionAnimIdentifier animToUse = IDLE_ANIM;
					if (input != null) {
						if (input.forward != 0 || input.left != 0) {
							animToUse = input.sprint && !entity.isShiftKeyDown() ? SPRINT_ANIM : WALK_ANIM;
						}
					}
					RotpAnimDefinition anim = scaryMonstersSkin.getAnimation(SM_DIOSAUR_ANIMS_PATH, animToUse);
					LivingAnimState animVariables = event.getAnimVariablesToEdit();
					float time = entity.tickCount + partialTick;
					// sorry Stando, but you don't have smooth animations =(
					SmoothAnimTransition smoothAnim = SmoothAnimTransition.fromLastFrame(entity).setAnim(entity, animToUse, anim, time, partialTick);
					if (scaryMonstersUserPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand) {
						smoothAnim.extraPose = pose -> {
							applyTailYaw(pose, stand.getTailYaw(partialTick));
							applyBarrage(pose, ScaryMonstersBarrageAbility.barrageTime(entity, partialTick));
						};
					}

					event.setModel(model);
					event.setTexture(texture);
					event.setAnimation(anim != null ? smoothAnim : null);
					animVariables.time = time;
					event.setRendererLayerFilter(layer 
							-> layer instanceof StuckInBodyLayer
							|| layer instanceof ItemInHandLayer
							|| layer.getClass() == SpinAttackEffectLayer.class);
					event.standSkin = scaryMonstersSkin;
					event.anchor = SM_DIOSAUR_MODEL_PATH;
				}
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void hybridBarrageAnim(ReplacePlayerModelEvent event) {
		LivingEntity entity = event.getEntity();
		if (!ScaryMonstersStandSummon.isInHybridForm(entity)) return;
		float barrageTime = ScaryMonstersBarrageAbility.barrageTime(entity, event.getPartialTick());
		if (barrageTime >= 0) {
			event.setAnimation(new ScaryMonstersBarrageAnim(barrageTime));
		}
	}

	public static void applyBarrage(AnimFramePose pose, float barrageTime) {
		if (barrageTime < 0) return;
		SmoothAnimTransition.applyArmSwing(pose, true, ScaryMonstersBarrageAbility.swingProgress(barrageTime, true));
		SmoothAnimTransition.applyArmSwing(pose, false, ScaryMonstersBarrageAbility.swingProgress(barrageTime, false));
	}

	public static void renderBarrageArm(RenderHandEvent event, LivingEntity entity, float barrageTime) {
		LivingEntityRenderer renderer = FirstPersonRender.getLivingRenderer(entity);
		if (renderer == null) return;
		HumanoidArm arm = UtilFunctions.getHandSide(entity, event.getHand());
		PoseStack poseStack = event.getPoseStack();
		poseStack.pushPose();
		FirstPersonRender.renderEntityArm(renderer, entity, poseStack, event.getMultiBufferSource(), event.getPackedLight(),
				event.getEquipProgress(), ScaryMonstersBarrageAbility.swingProgress(barrageTime, arm == HumanoidArm.RIGHT), arm);
		poseStack.popPose();
		event.setCanceled(true);
	}

	public static boolean usesDioSaurModel(ReplacePlayerModel replacement) {
		return replacement != null && replacement.anchor == SM_DIOSAUR_MODEL_PATH;
	}

	public static void applyTailYaw(AnimFramePose pose, float tailYaw) {
		String[] tailBones = {
				"hvost",
				"hvost2",
				"hvost3",
				"hvost4",
				"hvost5",
				"hvost6"
		};
		float yawPerBone = tailYaw / tailBones.length * Mth.DEG_TO_RAD;
		for (String bone : tailBones) {
			pose.getForModelPart(bone).rotationOffset.y += yawPerBone;
		}
	}


	@Nullable
	public static Vec3[] calcPartOffsets(LivingEntity entity, ScaryMonstersHitboxPart[] parts) {
		if (!usesDioSaurModel(ReplacePlayerModel.get(entity))) return null;
		PlayerModel model = ReplacePlayerModel.getModel(entity);
		AnimFramePose pose = ((AnimatedEntity) entity).jojo_ripples$getModelPose(AnimatedEntity.PoseType.FINAL);
		if (model == null || pose == null) return null;

		Vec3[] offsets = new Vec3[parts.length];
		for (int i = 0; i < parts.length; i++) {
			Vec3 partPos = ModelUtil.getModelPartPos(model, pose, parts[i].bone, parts[i].boneOffset);
			if (partPos == null) return null;
			offsets[i] = partPos.yRot(-entity.yBodyRot * Mth.DEG_TO_RAD);
		}
		return offsets;
	}


	public static final AnimFramePose REST_POSE = new AnimFramePose();
	public static final AnimFramePose CAMERA_POSE = new AnimFramePose();

	@SubscribeEvent
	public static void dinoHeadCamera(RipplesCameraPostSetupEvent event) {
		Entity entity = Minecraft.getInstance().cameraEntity;
		ReplacePlayerModel replacement = ReplacePlayerModel.get(entity);
		if (!usesDioSaurModel(replacement)) return;

		event.setCameraOffset(Vec3.ZERO);
		if (event.thirdPerson || !(entity instanceof LivingEntity living)) return;
		PlayerModel model = ReplacePlayerModel.getModel(entity);
		AnimFramePose pose = ((AnimatedEntity) entity).jojo_ripples$getModelPose(AnimatedEntity.PoseType.FINAL);
		if (model == null || pose == null) return;

		pose.copyTo(CAMERA_POSE);
		CAMERA_POSE.getForModelPart("head_rot").clear();
		Vec3 headPos = ModelUtil.getModelPartPos(model, CAMERA_POSE, "bone2", Vec3.ZERO);
		Vec3 restPos = ModelUtil.getModelPartPos(model, REST_POSE, "bone2", Vec3.ZERO);
		if (headPos == null || restPos == null) return;

		float bodyYaw = Mth.rotLerp(ClientUtil.partialTick(), living.yBodyRotO, living.yBodyRot);
		event.setCameraOffset(headPos.subtract(restPos).yRot(-bodyYaw * Mth.DEG_TO_RAD));
	}
	
	@SubscribeEvent
	public static void disableROTP1stPersonAnimRender(RipplesFirstPersonRenderEarlyEvent event) {
		Entity entity = Minecraft.getInstance().cameraEntity;
		ReplacePlayerModel replacement = ReplacePlayerModel.get(entity);
		if (usesDioSaurModel(replacement)) {
			event.setCancelsROTPRendering(true);
		}
	}
	
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void renderBothArmsLikeVanilla(RenderHandEvent event) {
		Entity entity = Minecraft.getInstance().cameraEntity;
		if (entity instanceof LivingEntity living) {
			ReplacePlayerModel replacement = ReplacePlayerModel.get(entity);
			if (usesDioSaurModel(replacement)) {
				InteractionHand hand = event.getHand();
				ItemStack item = event.getItemStack();
				ItemStack otherItem = living.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
				float barrageTime = ScaryMonstersBarrageAbility.barrageTime(living, event.getPartialTick());
				
				if (barrageTime >= 0 && item.isEmpty()) {
					renderBarrageArm(event, living, barrageTime);
				}
				else if (hand == InteractionHand.OFF_HAND && item.isEmpty() && !(otherItem.getItem() instanceof MapItem)) {
					FirstPersonRender.renderOnEvent(event, living);
					event.setCanceled(true);
				}
			}
		}
	}
	
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void replaceFirstPersonArm(RenderArmEvent event) {
		Entity entity = event.getPlayer();
		ReplacePlayerModel replacement = ReplacePlayerModel.get(entity);
		if (usesDioSaurModel(replacement) && replacement.standSkin != null) {
			PlayerModel model = ReplacePlayerModel.getModel(entity);
			ResourceLocation texture = ReplacePlayerModel.getTexture(entity);
			if (model != null && texture != null) {
				PoseStack poseStack = event.getPoseStack();
				MultiBufferSource bufferSource = event.getMultiBufferSource();
				HumanoidArm arm = event.getArm();
				ModelPart rendererArm = arm == HumanoidArm.LEFT ? model.leftArm : model.rightArm;
				int combinedLight = event.getPackedLight();

				RotpAnimDefinition anim = replacement.standSkin.getAnimation(SM_DIOSAUR_ANIMS_PATH, IDLE_ANIM);
				AnimFramePose pose = anim.calcAnimPose(null, null, 0, 1);
				RotpAnimDefinition.animate(model, pose);
				
				float yRot = (float) Math.PI / 6;
				if (arm == HumanoidArm.LEFT) yRot *= -1;
				rendererArm.yRot += yRot;
				poseStack.translate(0, 0, 0.6);
				
				VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(texture));
				rendererArm.render(poseStack, buffer, combinedLight, OverlayTexture.NO_OVERLAY);
				event.setCanceled(true);
			}
		}
	}
	
	public static PlayerModel getDioSaurModel(StandSkin skin) {
		LoadedModel loadedModel = skin.getModel(SM_DIOSAUR_MODEL_PATH);
		return loadedModel != null ? loadedModel.asPlayerModel(false) : null;
	}

}
