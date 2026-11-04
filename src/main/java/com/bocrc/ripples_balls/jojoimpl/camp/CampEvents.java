package com.bocrc.ripples_balls.jojoimpl.camp;

import java.util.Comparator;

import com.bocrc.ripples_balls.RipplesAddon;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

// TODO spin master instead of jojo character
// TODO(?) pillagers with guns (1-2)
@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class CampEvents {
	public static final String ridingAHorseTag = "ripples_balls.rides_horse";
	public static final String campMobTag = "ripples_balls.camp_mob";

	private static final String HOME = "ripples_balls.camp_home";
	@SubscribeEvent
	public static void stayInCamp(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide()) return;
		if (!(event.getEntity() instanceof PathfinderMob mob) || !mob.getTags().contains(campMobTag)) return;

		CompoundTag data = mob.getPersistentData();
		if (!data.contains(HOME)) {
			data.putLong(HOME, mob.blockPosition().asLong());
		}
		mob.restrictTo(BlockPos.of(data.getLong(HOME)), 12);
		mob.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(mob, 1.0));
	}

	@SubscribeEvent
	public static void mountHorse(EntityTickEvent.Post event) {
		if (!(event.getEntity() instanceof Mob rider) || rider.level().isClientSide() || rider.tickCount % 20 != 1) return;
		if (rider.isPassenger() || rider.isSleeping() || !rider.getTags().contains(ridingAHorseTag)) return;

		rider.level().getEntitiesOfClass(AbstractHorse.class, rider.getBoundingBox().inflate(3), horse -> horse.isAlive() && !horse.isVehicle()).stream()
				.min(Comparator.comparingDouble(rider::distanceToSqr))
				.ifPresent(rider::startRiding);
	}

	private static final ResourceLocation RIDER_SPEED = RipplesAddon.resLoc("camp_rider_speed");
	@SubscribeEvent
	public static void rideHorse(EntityTickEvent.Post event) {
		if (!(event.getEntity() instanceof AbstractHorse horse) || horse.level().isClientSide()) return;

		AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
		if (!(horse.getControllingPassenger() instanceof Mob rider) || !rider.getTags().contains(ridingAHorseTag)) {
			if (speed.hasModifier(RIDER_SPEED)) {
				speed.removeModifier(RIDER_SPEED);
			}
			return;
		}

		LivingEntity target = rider.getTarget();
		double boost = target != null && rider.distanceToSqr(target) > 10 * 10 ? 1.4 : 1.0;
		AttributeModifier current = speed.getModifier(RIDER_SPEED);
		if (current == null || current.amount() != boost) {
			speed.addOrUpdateTransientModifier(new AttributeModifier(RIDER_SPEED, boost, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}

		if (!horse.onGround()) return;
		if (horse.isJumping() && horse.getDeltaMovement().y <= 0) {
			horse.setIsJumping(false);
		}
		if (horse.isJumping() || !horse.horizontalCollision || !horse.getNavigation().isInProgress()) return;

		float jump = (float) horse.getAttributeValue(Attributes.JUMP_STRENGTH) + horse.getJumpBoostPower();
		float yaw = horse.getYRot() * Mth.DEG_TO_RAD;
		horse.setDeltaMovement(horse.getDeltaMovement().x - 0.4F * Mth.sin(yaw), jump, horse.getDeltaMovement().z + 0.4F * Mth.cos(yaw)); // yeah...
		horse.setIsJumping(true);
		horse.hasImpulse = true;
		CommonHooks.onLivingJump(horse);
		horse.playSound(SoundEvents.HORSE_JUMP, 0.4F, 1.0F);
	}
}
