package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityanim.SmoothAnimTransition;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.ScaryMonstersHitboxPart;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimatedEntity;
import com.github.standobyte.jojo.client.entityrender.LoadedModel;
import com.github.standobyte.jojo.client.entityrender.ModelPartWithName;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.entityrender.ModelWithExtraFeatures;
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
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Consumer;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ReplacePlayerModelWithDino {
	public static ResourceLocation SM_DIOSAUR_MODEL_PATH = RipplesAddon.resLoc("scary_monsters_full");
	public static ResourceLocation SM_DIOSAUR_TEXTURE_PATH = RipplesAddon.resLoc("textures/scary_monsters_full.png");
	public static ResourceLocation SM_DIOSAUR_ANIMS_PATH = SM_DIOSAUR_MODEL_PATH;

	public static ActionAnimIdentifier IDLE_ANIM = StandEntityRenderer.IDLE_ANIM;
	public static ActionAnimIdentifier WALK_ANIM = ActionAnimIdentifier.getOrCreate("walk");
	public static ActionAnimIdentifier SPRINT_ANIM = ActionAnimIdentifier.getOrCreate("run");
	public static ActionAnimIdentifier CROUCH_IDLE_ANIM = ActionAnimIdentifier.getOrCreate("crouch_idle");
	public static ActionAnimIdentifier CROUCH_WALK_ANIM = ActionAnimIdentifier.getOrCreate("crouch_walk");
	public static ActionAnimIdentifier SLEEP_ANIM = ActionAnimIdentifier.getOrCreate("sleep");
	public static ActionAnimIdentifier SWIM_ANIM = ActionAnimIdentifier.getOrCreate("swim");
	public static ActionAnimIdentifier SWIM_IDLE_ANIM = ActionAnimIdentifier.getOrCreate("swim_idle");
	public static ActionAnimIdentifier CRAWL_ANIM = ActionAnimIdentifier.getOrCreate("crawl");
	public static ActionAnimIdentifier GLIDE_ANIM = ActionAnimIdentifier.getOrCreate("glide");
	public static ActionAnimIdentifier FLY_ANIM = ActionAnimIdentifier.getOrCreate("fly");
	public static ActionAnimIdentifier CLIMB_ANIM = ActionAnimIdentifier.getOrCreate("climb");
	public static ActionAnimIdentifier CLIMB_IDLE_ANIM = ActionAnimIdentifier.getOrCreate("climb_idle");
	public static ActionAnimIdentifier CRAWL_IDLE_ANIM = ActionAnimIdentifier.getOrCreate("crawl_idle");
	public static ActionAnimIdentifier FALL_ANIM = ActionAnimIdentifier.getOrCreate("fall");
	public static ActionAnimIdentifier LAND_SOFT_ANIM = ActionAnimIdentifier.getOrCreate("land_soft");
	public static ActionAnimIdentifier LAND_HARD_ANIM = ActionAnimIdentifier.getOrCreate("land_hard");
	public static ActionAnimIdentifier WALK_BACK_ANIM = ActionAnimIdentifier.getOrCreate("walk_back");
	public static ActionAnimIdentifier SHOOT_ANIM = ActionAnimIdentifier.getOrCreate("shoot");
	public static ActionAnimIdentifier CROUCH_WALK_BACK_ANIM = ActionAnimIdentifier.getOrCreate("crouch_walk_back");
	public static ActionAnimIdentifier JUMP_IDLE_ANIM = ActionAnimIdentifier.getOrCreate("jump_idle");
	public static ActionAnimIdentifier JUMP_WALK_ANIM = ActionAnimIdentifier.getOrCreate("jump_walk");
	public static ActionAnimIdentifier JUMP_RUN_ANIM = ActionAnimIdentifier.getOrCreate("jump_run");
	public static ActionAnimIdentifier CROUCH_JUMP_IDLE_ANIM = ActionAnimIdentifier.getOrCreate("crouch_jump_idle");
	public static ActionAnimIdentifier CROUCH_JUMP_WALK_ANIM = ActionAnimIdentifier.getOrCreate("crouch_jump_walk");
	public static ActionAnimIdentifier JUMP_WALK_B_ANIM = ActionAnimIdentifier.getOrCreate("jump_walk_b");
	public static ActionAnimIdentifier JUMP_RUN_B_ANIM = ActionAnimIdentifier.getOrCreate("jump_run_b");
	public static ActionAnimIdentifier CROUCH_JUMP_WALK_B_ANIM = ActionAnimIdentifier.getOrCreate("crouch_jump_walk_b");

	// зря я сюда полез... насрали так насрали тут...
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

					SmoothAnimTransition smoothAnim = SmoothAnimTransition.fromLastFrame(entity);
					float time = entity.tickCount + partialTick;
					boolean crouching = entity.isCrouching();
					ActionAnimIdentifier animToUse = crouching ? CROUCH_IDLE_ANIM : IDLE_ANIM;
					boolean moving = input != null && (input.forward != 0 || input.left != 0);
					if (moving) {
						if (crouching) animToUse = input.forward < 0 ? CROUCH_WALK_BACK_ANIM : CROUCH_WALK_ANIM;
						else if (input.forward < 0) animToUse = WALK_BACK_ANIM;
						else animToUse = input.sprint ? SPRINT_ANIM : WALK_ANIM;
					}
					boolean inAir = !entity.onGround() && !entity.isInWater() && !entity.onClimbable()
							&& !entity.isPassenger() && !entity.isFallFlying() && !entity.isSleeping()
							&& !(entity instanceof Player player && player.getData(AddonDataAttachmentTypes.CREATIVE_FLYING));
					float vy = (float) (entity.getY() - entity.yo);
					if (inAir && !smoothAnim.wasInAir) {
						smoothAnim.jumpFlip = !smoothAnim.jumpFlip;
						smoothAnim.airStart = entity.tickCount;
						smoothAnim.minVy = 0;
					}
					if (inAir) {
						smoothAnim.minVy = Math.min(smoothAnim.minVy, vy);
						if (vy < -0.7F) smoothAnim.longFall = true;
						else if (vy > -0.4F) smoothAnim.longFall = false;
					} else {
						smoothAnim.longFall = false;
					}

					if (smoothAnim.wasInAir && !inAir && entity.onGround() && entity.tickCount - smoothAnim.airStart >= 4 && smoothAnim.minVy < -0.3F) {
						smoothAnim.landStart = time;
						smoothAnim.landHard = smoothAnim.minVy < -0.6F;
					}
					smoothAnim.wasInAir = inAir;
					boolean flip = smoothAnim.jumpFlip;
					if (inAir)
						animToUse = crouching ? (moving ? (flip ? CROUCH_JUMP_WALK_B_ANIM : CROUCH_JUMP_WALK_ANIM) : CROUCH_JUMP_IDLE_ANIM)
								: moving ? (input.sprint ? (flip ? JUMP_RUN_B_ANIM : JUMP_RUN_ANIM) : (flip ? JUMP_WALK_B_ANIM : JUMP_WALK_ANIM)) : JUMP_IDLE_ANIM;

					if (inAir && smoothAnim.longFall)
						animToUse = FALL_ANIM;
					else if (!inAir && !moving && !crouching && entity.onGround() && time - smoothAnim.landStart < 9)
						animToUse = smoothAnim.landHard ? LAND_HARD_ANIM : LAND_SOFT_ANIM;

					if (entity.isFallFlying())
						animToUse = GLIDE_ANIM;
					else if (entity instanceof Player flyer && flyer.getData(AddonDataAttachmentTypes.CREATIVE_FLYING))
						animToUse = FLY_ANIM;
					else if (entity.isSwimming())
						animToUse = SWIM_ANIM;
					else if (entity.hasPose(Pose.SWIMMING))
						animToUse = moving ? CRAWL_ANIM : CRAWL_IDLE_ANIM;
					else if (entity.isInWater() && !entity.onGround())
						animToUse = SWIM_IDLE_ANIM;
					else if (entity.onClimbable())
						animToUse = Math.abs(entity.getY() - entity.yo) > 0.01 ? CLIMB_ANIM : CLIMB_IDLE_ANIM;

					if (entity.hasPose(Pose.SLEEPING))
						animToUse = SLEEP_ANIM;

					boolean shooting = entity.hasPose(Pose.SHOOTING);
					if (shooting)
						animToUse = SHOOT_ANIM;
					if (shooting && !smoothAnim.wasShooting)
						smoothAnim.shootStart = time;
					smoothAnim.wasShooting = shooting;

					RotpAnimDefinition anim = scaryMonstersSkin.getAnimation(SM_DIOSAUR_ANIMS_PATH, animToUse);
					LivingAnimState animVariables = event.getAnimVariablesToEdit();
					smoothAnim.instantSwap = (animToUse == SLEEP_ANIM) != (smoothAnim.animId == SLEEP_ANIM) || animToUse == LAND_SOFT_ANIM || animToUse == LAND_HARD_ANIM;
					smoothAnim.setAnim(entity, animToUse, anim, time, partialTick);

					switch (animToUse.name) {
						case "shoot" -> smoothAnim.animTicks = time - smoothAnim.shootStart;
						case "walk" -> smoothAnim.animTicks = entity.walkAnimation.position(partialTick) * 2.67F;
						case "walk_back" -> smoothAnim.animTicks = entity.walkAnimation.position(partialTick) * 3.16F;
						case "run" -> smoothAnim.animTicks = entity.walkAnimation.position(partialTick) * 0.77F;
						case "land_soft", "land_hard" -> smoothAnim.animTicks = time - smoothAnim.landStart;
						case "fall" -> {}
						default -> {
							if (inAir)
								smoothAnim.animTicks = Mth.clamp((0.42F - vy) / 1.02F * 0.8F, 0, 0.8F) * 20;
						}
					}

					Consumer<AnimFramePose> standPose = null;
					if (scaryMonstersUserPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand) {
						standPose = pose -> {
							applyTailYaw(pose, stand.getTailYaw(partialTick));
							applyBarrage(pose, ScaryMonstersBarrageAbility.barrageTime(entity, partialTick));
						};
					}

					smoothAnim.extraPose = standPose;
					float proneAmount = entity.isFallFlying() ? Mth.clamp((float) Math.pow(entity.getFallFlyingTicks() + partialTick, 2) / 100F, 0, 1) : entity.getSwimAmount(partialTick);
					Matrix4f layFlat = vanillaLayFlat(entity, partialTick);
					Optional<ModelPart> root = layFlat != null
							&& model != null ? ((Model_1_21_2plus) model).jojo_ripples$getAnyDescendantWithName("all") : Optional.empty();
					if (root.isPresent()) {
						PartPose rootInit = root.get().getInitialPose();
						boolean flatAnim = isFlatAnim(animToUse);
						Consumer<AnimFramePose> prevPose = standPose;
						smoothAnim.extraPose = pose -> {
							if (prevPose != null)
								prevPose.accept(pose);

							AnimFramePose.ModelPartFrame all = pose.getForModelPart("all");
							if (flatAnim) {
								all.rotationOffset.mul(proneAmount);
								all.positionOffset.mul(proneAmount);
							} else {
								all.rotationOffset.x += -Mth.HALF_PI * proneAmount;
							}
							layFlatRoot(all, rootInit, layFlat);
						};
					}
					if (sleepTurnInPose(entity)) applySleepTurn(smoothAnim, model);

					RotpAnimDefinition overlayAnim = null;
					boolean overlayAims = false;
					float overlayTicks = 0;
					if (!isFlatAnim(animToUse) && animToUse != SLEEP_ANIM && animToUse != CLIMB_ANIM && animToUse != CLIMB_IDLE_ANIM) {
						String overlayName = null;
						InteractionHand overlayHand = entity.getUsedItemHand();
						if (entity.isUsingItem()) {
							ItemStack useItem = entity.getUseItem();
							overlayName = switch (useItem.getUseAnimation()) {
								case BOW -> "bow_draw";
								case CROSSBOW -> "crossbow_load";
								case BLOCK -> "shield_block";
								case SPEAR -> "trident_charge";
								case EAT -> "eat";
								case DRINK -> "drink";
								case SPYGLASS -> "spyglass";
								default -> null;
							};
							overlayTicks = entity.getTicksUsingItem() + partialTick;
							if (useItem.getItem() instanceof CrossbowItem)
								overlayTicks *= 25F / Math.max(1, CrossbowItem.getChargeDuration(useItem, entity));
						} else {
							for (InteractionHand hand : InteractionHand.values()) {
								ItemStack stack = entity.getItemInHand(hand);
								if (stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack)) {
									overlayName = "crossbow_aim";
									overlayHand = hand;
									break;
								}
							}
						}
						if (overlayName != null) {
							boolean holderRight = UtilFunctions.getHandSide(entity, overlayHand) == HumanoidArm.RIGHT;
							overlayAnim = scaryMonstersSkin.getAnimation(SM_DIOSAUR_ANIMS_PATH, ActionAnimIdentifier.getOrCreate(overlayName + (holderRight ? "_right" : "_left")));
							overlayAims = !overlayName.equals("trident_charge");
						}
					}
					smoothAnim.updateOverlay(overlayAnim, overlayTicks, time, overlayAims);
					if (smoothAnim.overlayAnim != null) {
						smoothAnim.overlayPose = pose -> {
							SmoothAnimTransition.applyOverlay(pose, smoothAnim.overlayAnim, smoothAnim.overlayTicks, smoothAnim.overlayAmount, false);
							if (smoothAnim.overlayAims)
								aimAtLook(pose, model, smoothAnim.overlayAmount);
						};
					} else {
						smoothAnim.overlayPose = null;
					}

					event.setModel(model);
					event.setTexture(texture);
					event.setAnimation(anim != null ? smoothAnim : null);
					animVariables.time = time;
					event.setRendererLayerFilter(layer
							-> layer instanceof StuckInBodyLayer
							|| layer instanceof ItemInHandLayer
							|| layer instanceof ElytraLayer
							|| layer.getClass() == SpinAttackEffectLayer.class);
					event.standSkin = scaryMonstersSkin;
					event.anchor = SM_DIOSAUR_MODEL_PATH;
				}
			}
		}
	}

	// Ctrl+C Ctrl+V from PlayerRenderer#setupRotations without the super part (body yaw, death, sleeping). null = not laid flat
	@Nullable
	public static Matrix4f vanillaLayFlat(LivingEntity entity, float partialTick) {
		if (!(entity instanceof AbstractClientPlayer player)) return null;
		Matrix4f layFlat = new Matrix4f();
		if (player.isFallFlying()) {
			float f2 = (float) player.getFallFlyingTicks() + partialTick;
			float f3 = Mth.clamp(f2 * f2 / 100.0F, 0.0F, 1.0F);
			if (!player.isAutoSpinAttack())
				layFlat.rotateX(f3 * (-90.0F - player.getViewXRot(partialTick)) * Mth.DEG_TO_RAD);
			Vec3 vec3 = player.getViewVector(partialTick);
			Vec3 vec31 = player.getDeltaMovementLerped(partialTick);
			double d0 = vec31.horizontalDistanceSqr();
			double d1 = vec3.horizontalDistanceSqr();
			if (d0 > 0.0 && d1 > 0.0) {
				double d2 = Mth.clamp((vec31.x * vec3.x + vec31.z * vec3.z) / Math.sqrt(d0 * d1), -1, 1);
				double d3 = vec31.x * vec3.z - vec31.z * vec3.x;
				layFlat.rotateY((float) (Math.signum(d3) * Math.acos(d2)));
			}
			return layFlat;
		}
		float f = player.getSwimAmount(partialTick);
		if (f <= 0) return null;
		float f4 = player.isInWater() || player.isInFluidType((fluidType, height) -> player.canSwimInFluidType(fluidType)) ? -90.0F - player.getXRot() : -90.0F;
		layFlat.rotateX(Mth.lerp(f, 0.0F, f4) * Mth.DEG_TO_RAD);
		if (player.isVisuallySwimming()) layFlat.translate(0.0F, -1.0F, 0.3F);
		return layFlat;
	}

	public static boolean sleepTurnInPose(LivingEntity entity) {
		return entity.hasPose(Pose.SLEEPING) && entity.deathTime <= 0 && !entity.isAutoSpinAttack();
	}

	public static float sleepYaw(LivingEntity entity) {
		Direction bed = entity.getBedOrientation();
		if (bed == null) return 90 - entity.yBodyRot;
		// Ctrl+C Ctrl+V from LivingEntityRenderer#sleepDirectionToRotation
		return 90 - switch (bed) {
			case SOUTH -> 90.0F;
			case NORTH -> 270.0F;
			case EAST -> 180.0F;
			default -> 0.0F;
		};
	}

	private static final Matrix4f SLEEP_TURN = new Matrix4f()
			.rotateY(-90 * Mth.DEG_TO_RAD)
			.rotateZ(90 * Mth.DEG_TO_RAD)
			.rotateY(270 * Mth.DEG_TO_RAD);

	private static void applySleepTurn(SmoothAnimTransition smoothAnim, PlayerModel model) {
		if (model == null) return;
		Optional<ModelPart> root = ((Model_1_21_2plus) model).jojo_ripples$getAnyDescendantWithName("all");
		if (root.isEmpty()) return;
		PartPose rootInit = root.get().getInitialPose();
		Consumer<AnimFramePose> prevPose = smoothAnim.extraPose;
		smoothAnim.extraPose = pose -> {
			if (prevPose != null) prevPose.accept(pose);
			layFlatRoot(pose.getForModelPart("all"), rootInit, SLEEP_TURN);
		};
	}

	private static final Matrix4f RENDER_TO_MODEL = new Matrix4f()
			.scale(-1, -1, 1)
			.scale(0.9375F)
			.translate(0, -1.501F, 0);

	public static void layFlatRoot(AnimFramePose.ModelPartFrame all, PartPose rootInit, Matrix4f layFlat) {
		Matrix4f rootPose = new Matrix4f(RENDER_TO_MODEL)
				.invert().mul(layFlat).mul(RENDER_TO_MODEL)
				.translate((rootInit.x + all.positionOffset.x) / 16, (rootInit.y + all.positionOffset.y) / 16, (rootInit.z + all.positionOffset.z) / 16)
				.rotateZYX(rootInit.zRot + all.rotationOffset.z, rootInit.yRot + all.rotationOffset.y, rootInit.xRot + all.rotationOffset.x);
		Vector3f pos = rootPose.getTranslation(new Vector3f()).mul(16);
		all.positionOffset.set(pos.x - rootInit.x, pos.y - rootInit.y, pos.z - rootInit.z);
		rootPose.getEulerAnglesZYX(all.rotationOffset).sub(rootInit.xRot, rootInit.yRot, rootInit.zRot);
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

	public static void aimAtLook(AnimFramePose pose, PlayerModel model, float weight) {
		if (weight <= 0) return;
		Model_1_21_2plus parts = (Model_1_21_2plus) model;
		Optional<ModelPart> neck = parts.jojo_ripples$getAnyDescendantWithName("head_rot");
		if (neck.isEmpty()) return;
		AnimFramePose.ModelPartFrame headRot = pose.getForModelPart("head_rot");
		AnimFramePose.ModelPartFrame torso = pose.getForModelPart("torso");
		Vector3f allRot = pose.getForModelPart("all").rotationOffset;
		float look = headRot.rotationOffset.x;
		float yaw = headRot.rotationOffset.y;

		Matrix3f all = new Matrix3f().rotationZYX(allRot.z, allRot.y, allRot.x);
		Matrix3f torsoNow = rotation(torso.rotationOffset);
		Matrix3f torsoNew = new Matrix3f(all).transpose().rotateY(yaw).mul(all).mul(torsoNow);
		Matrix3f target = new Matrix3f().rotationY(yaw).rotateX(Math.min(look, 40 * Mth.DEG_TO_RAD) + 2.5F * Mth.DEG_TO_RAD);
		float armsPitch = new Matrix3f(all).mul(torsoNew).transpose().mul(target).getEulerAnglesZYX(new Vector3f()).x;
		if (armsPitch > 10 * Mth.DEG_TO_RAD) torsoNew.rotateX(armsPitch - 10 * Mth.DEG_TO_RAD);
		else if (armsPitch < -75 * Mth.DEG_TO_RAD) torsoNew.rotateX(armsPitch + 75 * Mth.DEG_TO_RAD);
		Matrix3f turn = new Matrix3f(all).mul(torsoNew).transpose().mul(target);

		slerp(torsoNow, torsoNew, weight).getEulerAnglesZYX(torso.rotationOffset);
		slerp(rotation(headRot.rotationOffset), turn, weight).getEulerAnglesZYX(headRot.rotationOffset);
		Matrix3f turnPart = slerp(new Matrix3f(), turn, weight);
		PartPose pivot = neck.get().getInitialPose();
		for (String armName : new String[]{"left_arm", "right_arm"}) {
			Optional<ModelPart> arm = parts.jojo_ripples$getAnyDescendantWithName(armName);
			if (arm.isEmpty()) continue;
			PartPose init = arm.get().getInitialPose();
			AnimFramePose.ModelPartFrame frame = pose.getForModelPart(armName);
			new Matrix3f(turnPart).rotateZYX(init.zRot + frame.rotationOffset.z, init.yRot + frame.rotationOffset.y, init.xRot + frame.rotationOffset.x).getEulerAnglesZYX(frame.rotationOffset).sub(init.xRot, init.yRot, init.zRot);
			Vector3f fromNeck = new Vector3f(init.x - pivot.x, init.y - pivot.y, init.z - pivot.z);
			frame.positionOffset.add(turnPart.transform(new Vector3f(fromNeck)).sub(fromNeck));
		}
	}

	private static Matrix3f rotation(Vector3f euler) {
		return new Matrix3f().rotationZYX(euler.z, euler.y, euler.x);
	}

	private static Matrix3f slerp(Matrix3f from, Matrix3f to, float t) {
		if (t >= 1) return to;
		return new Quaternionf().setFromNormalized(from).slerp(new Quaternionf().setFromNormalized(to), t).get(new Matrix3f());
	}

	public static void translateToElytraBack(EntityModel<?> model, PoseStack poseStack) {
		ModelPartWithName[] path = ((ModelWithExtraFeatures) model).jojo_ripples$getPathToModelPart("body_r1");
		if (path == null) return;
		for (ModelPartWithName part : path) {
			part.part().translateAndRotate(poseStack);
		}
		poseStack.translate(0, -3 / 16F, -5 / 16F);
		poseStack.mulPose(Axis.XP.rotationDegrees(90));
	}

	public static boolean isFlatAnim(ActionAnimIdentifier anim) {
		return anim == SWIM_ANIM || anim == CRAWL_ANIM || anim == CRAWL_IDLE_ANIM || anim == GLIDE_ANIM;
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

		float yaw = sleepTurnInPose(entity) ? sleepYaw(entity) : entity.yBodyRot;
		Vec3 bedShift = Vec3.ZERO;
		Direction bed = entity.hasPose(Pose.SLEEPING) ? entity.getBedOrientation() : null;
		if (bed != null) {
			float shift = entity.getEyeHeight(Pose.STANDING) - 0.1F;
			bedShift = new Vec3(-bed.getStepX() * shift, 0, -bed.getStepZ() * shift);
		}
		Vec3[] offsets = new Vec3[parts.length];
		for (int i = 0; i < parts.length; i++) {
			Vec3 partPos = ModelUtil.getModelPartPos(model, pose, parts[i].bone, parts[i].boneOffset);
			if (partPos == null) return null;
			offsets[i] = partPos.yRot(-yaw * Mth.DEG_TO_RAD).add(bedShift);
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
		if (living.getSwimAmount(ClientUtil.partialTick()) > 0 || living.isFallFlying() || living.isSleeping() || living.onClimbable())
			return;
		PlayerModel model = ReplacePlayerModel.getModel(entity);
		AnimFramePose pose = ((AnimatedEntity) entity).jojo_ripples$getModelPose(AnimatedEntity.PoseType.FINAL);
		if (replacement.animation instanceof SmoothAnimTransition smooth && !smooth.basePose.pose.isEmpty())
			pose = smooth.basePose;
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
	public static void hideOwnBodyWhileSleeping(RenderPlayerEvent.Pre event) {
		Minecraft mc = Minecraft.getInstance();
		if (event.getEntity() != mc.player || !mc.player.isSleeping() || !mc.options.getCameraType().isFirstPerson())
			return;
		if (usesDioSaurModel(ReplacePlayerModel.get(mc.player)))
			event.setCanceled(true);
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
