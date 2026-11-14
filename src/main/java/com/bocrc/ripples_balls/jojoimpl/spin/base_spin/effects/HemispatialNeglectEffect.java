package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonMobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber
public class HemispatialNeglectEffect extends MobEffect {
    public HemispatialNeglectEffect() {
        super(MobEffectCategory.HARMFUL, 0x3A2B4F);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, RipplesAddon.resLoc("effect.hemispatial_neglect"), -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    public static void apply(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(AddonMobEffects.HEMISPATIAL_NEGLECT, 100, 0, false, false, false));
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player) return true;
        Vec3 left = leftOf(entity);
        if (entity.onGround() && entity.getDeltaMovement().horizontalDistanceSqr() > 0.0001) {
            entity.addDeltaMovement(left.scale(0.03));
        }
        if (entity instanceof Mob mob && mob.getTarget() != null && isOnTheLeft(mob, mob.getTarget())) {
            mob.setTarget(null);
        }
        return true;
    }

    public static Vec3 leftOf(Entity entity) {
        return Vec3.directionFromRotation(0, entity.getYRot() - 90);
    }

    public static boolean isOnTheLeft(LivingEntity entity, Entity other) {
        return isOnTheLeft(entity, other.position(), 0.5);
    }

    public static boolean isOnTheLeft(LivingEntity entity, Vec3 pos, double minDot) {
        Vec3 toPos = pos.subtract(entity.position()).multiply(1, 0, 1);
        return toPos.lengthSqr() > 0.0001 && toPos.normalize().dot(leftOf(entity)) > minDot;
    }

    public static boolean cantReach(LivingEntity entity, Vec3 pos) {
        return entity.hasEffect(AddonMobEffects.HEMISPATIAL_NEGLECT) && isOnTheLeft(entity, pos, 0.26);
    }

    public static boolean isLeftHand(LivingEntity entity, InteractionHand hand) {
        return entity.hasEffect(AddonMobEffects.HEMISPATIAL_NEGLECT) && (hand == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.LEFT);
    }

    @SubscribeEvent
    public static void noAttackOnTheLeft(AttackEntityEvent event) {
        if (cantReach(event.getEntity(), event.getTarget().getBoundingBox().getCenter()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void noBreakingOnTheLeft(PlayerInteractEvent.LeftClickBlock event) {
        if (cantReach(event.getEntity(), Vec3.atCenterOf(event.getPos())))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void noLeftHandItem(PlayerInteractEvent.RightClickItem event) {
        if (isLeftHand(event.getEntity(), event.getHand()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void noLeftHandBlock(PlayerInteractEvent.RightClickBlock event) {
        if (isLeftHand(event.getEntity(), event.getHand()) || cantReach(event.getEntity(), Vec3.atCenterOf(event.getPos())))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void noLeftHandEntity(PlayerInteractEvent.EntityInteract event) {
        if (isLeftHand(event.getEntity(), event.getHand()) || cantReach(event.getEntity(), event.getTarget().getBoundingBox().getCenter()))
            event.setCanceled(true);
    }
}
