package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.client.particle.AddonParticleUtil;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.simple_navigation.FlyingPathNavigation2;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import com.github.standobyte.v1_21_4_stuff.GuiScissor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ChaseEntityAbility extends StandEntityAbility {
    public static int COOLDOWN = 300;

    public ChaseEntityAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChaseEntityAbility.ChaseEntity::new);
        setDefaultPhaseLength(ActionPhase.PERFORM, 120);
    }

    @Override
    public void renderAbilityIcon(Power<?> context, GuiGraphics guiGraphics, TextureAtlasSprite sprite, float x, float y, int color) {
        renderStand(context, guiGraphics, x, y, color);
        super.renderAbilityIcon(context, guiGraphics, sprite, x, y, color);
    }

    private ActionTarget getTarget(StandPower power, LivingEntity aiming) {
        Optional<StandEntity> stand = Optional.ofNullable(power.getSummonedStandEntity());
        double precision = power.getUser().getAttributeValue(ModEntityAttributes.STAND_PRECISION);
        double maxRange = power.getUser().getAttributeValue(ModEntityAttributes.STAND_MAX_RANGE);
        double entityInteractionRange = power.getUser().getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        return HitResultUtil.clip(aiming.getEyePosition(), aiming.getLookAngle(),
                maxRange, maxRange + entityInteractionRange, aiming.level(),
                e -> e instanceof LivingEntity && e != power.getUser() && stand.map(s -> s != e).orElse(true),
                ClipContext.Block.VISUAL, ClipContext.Fluid.ANY, aiming, precision);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power) {
            Optional<StandEntity> stand = Optional.ofNullable(power.getSummonedStandEntity());

            if (stand.isPresent() && stand.get().isManuallyControlled()) return super.checkSpecificConditions(context);

            LivingEntity aiming = stand.isPresent() && stand.get().isManuallyControlled() ? stand.get() : power.getUser();
            ActionTarget target = getTarget(power, aiming);
            if (target.getEntity() == null) return ConditionCheck.NEGATIVE;

            LivingEntity living = (LivingEntity) target.getEntity();
            if (power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get()).anyMatch(bindingEffect -> bindingEffect.target == living)
                    || stand.isPresent() && living.distanceTo(power.getUser()) > stand.get().getMaxRange()) {
                return ConditionCheck.NEGATIVE;
            }
            if (!living.isInvulnerable() && living.isAlive()) {
                if (living instanceof Mob mob && mob.isNoAi()) return ConditionCheck.NEGATIVE;
                return ConditionCheck.POSITIVE;
            }
        }
        return super.checkSpecificConditions(context);
    }

    @Override
    public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
        StandPower power = StandPower.get(user);
        if (power == null) return;
        Optional<StandEntity> stand = Optional.ofNullable(power.getSummonedStandEntity());
        LivingEntity aiming = stand.isPresent() && stand.get().isManuallyControlled() ? stand.get() : power.getUser();
        var target = getTarget(power, aiming);
        if (target.getEntity() == null) return;
        serverboundBuf.writeInt(target.getEntity().getId());
    }

    private void renderStand(Power<?> context, GuiGraphics guiGraphics, float x, float y, int color) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if (standPower != null) {
            cl_renderStand(StandSkinsLoader.getInstance().getSkin(standPower), standPower.getUser(), guiGraphics, x, y, color);
        }
    }

    public static void cl_renderStand(StandSkin skin, LivingEntity user, GuiGraphics guiGraphics, float x, float y, int color) {
        PoseStack poseStack = guiGraphics.pose();
        GuiScissor.enableScissor(guiGraphics, (int) x, (int) y, (int) x + 16, (int) y + 16);
        poseStack.pushPose();
        poseStack.translate(0, 0, ABILITY_ICON_BLIT_OFFSET);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        PowerHud.renderStandIcon(skin, poseStack, (int) x + 4, y - 4, FastColor.ARGB32.multiply(color, 0x90FFFFFF));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (user != null) {
            ClientUtil.renderEntityFace(poseStack, x + 4, y + 10, user, color, false);
        }
        poseStack.popPose();
        guiGraphics.disableScissor();
    }

    public static class ChaseEntity extends EntityActionInstance {
        public FlyingPathNavigation2 pathNavigation;
        public List<Vec3> trailPoints = new ArrayList<>();
        private LivingEntity curTarget;
        private int curTargetId = -1;

        public ChaseEntity(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandPower stand = StandPower.get(powerUser.getEntityLiving(level()));
            if (stand == null) return;
            ActionTarget target = LivingComponentAction.getAim(getPerformer()).getTarget();
            if (target.getEntity() instanceof LivingEntity targetEntity) {
                StandEntity totb = stand.getSummonedStandEntity();
                if (totb == null || totb.isManuallyControlled()) return;
                totb.setCanFollowUser(false);
                totb.stopRetraction();
                curTarget = targetEntity;
            }
        }

        private void addTrailPoint(StandEntity totb) {
            Vec3 trailPoint = totb.position();
            trailPoints.addFirst(trailPoint);
            Vec3 movement = totb.position().vectorTo(trailPoint).normalize().scale(0.15f);
            Vec3 source = ModelUtil.getModelPartPos(totb, "tail_pos", new Vec3(0, 0.0f, 0));
            for (int i = 0; i < 3; i++) {
                AddonParticleUtil.createIronSandParticle(trailPoint.add(source == null ? Vec3.ZERO : source));
            }
        }

        private void actionInManualControl(StandPower stand, StandEntity totb) {
            totb.manualControlInput(Vec3.ZERO);
            totb.move(MoverType.SELF, totb.getLookAngle().scale(totb.getMovementSpeed()));
            if (level().isClientSide()) return;
            double entityInteractionRange = totb.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
            List<Entity> nearbyEntities = level().getEntities(
                    totb,
                    totb.getBoundingBox().inflate(entityInteractionRange),
                    entity -> stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get()).noneMatch(otherBindingEffect -> otherBindingEffect.target == entity)
                            && entity instanceof LivingEntity
                            && entity != stand.getUser()
                            && entity != totb);
            for (Entity entity : nearbyEntities) {
                MagnetBindingEffect bindingEffect = new MagnetBindingEffect((LivingEntity) entity, totb);
                bindingEffect.withStand(stand);
                bindingEffect.setChainLength(2d, 2d);
                stand.userStandEffects.addEffect(bindingEffect);
            }


        }

        @Override
        public void extraClientInput(FriendlyByteBuf input) {
            curTargetId = input.readInt();
        }

        private void actionInAutomaticMode(StandPower stand, StandEntity totb) {
            if (curTarget == null) {
                if (curTargetId != -1) curTarget = (LivingEntity) level().getEntity(curTargetId);
                else return;
            }
            if (curTarget == null) return;
            if (pathNavigation == null) {
                pathNavigation = new FlyingPathNavigation2(totb);
            }
            pathNavigation.range = (float) (totb.distanceTo(getPowerUser()) + totb.getMaxRangeForMovement(getPowerUser()));
            if (!curTarget.isAlive() || curTarget.distanceTo(getPowerUser()) > totb.getMaxRange()
                    || stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get()).anyMatch(bindingEffect -> bindingEffect.target == curTarget)
                    || !Optional.ofNullable(pathNavigation.createPath(curTarget, 1)).map(Path::canReach).orElse(false)) {
                LivingEntity lastTarget = curTarget;
                List<Entity> nearbyEntities = level().getEntities(
                        getPowerUser(),
                        getPowerUser().getBoundingBox().inflate(totb.getMaxRange()),
                        entity -> stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get()).noneMatch(otherBindingEffect -> otherBindingEffect.target == entity)
                                && entity instanceof LivingEntity
                                && entity.isAlive()
                                && entity.distanceTo(getPowerUser()) <= totb.getMaxRange()
                                && entity != stand.getUser()
                                && entity != totb
                                && entity != lastTarget
                                && Optional.ofNullable(pathNavigation.createPath(entity, 1)).map(Path::canReach).orElse(false));
                if (nearbyEntities.isEmpty()) {
                    setPhase(ActionPhase.PERFORM, 119);
                    syncPhaseChanges();
                    return;
                }
                Optional<Entity> magneticEntity = nearbyEntities.stream().filter(entity ->
                        stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get())
                                .anyMatch(magnetsEffect -> magnetsEffect.getTarget() == entity)).min(Comparator.comparingDouble(entity -> entity.distanceToSqr(lastTarget)));
                boolean curTargetIsMagnetic = stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get())
                        .anyMatch(magnetsEffect -> magnetsEffect.getTarget() == lastTarget);

                curTarget = magneticEntity.isPresent() && curTargetIsMagnetic ? (LivingEntity) magneticEntity.get() : (LivingEntity) nearbyEntities.stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(lastTarget))).get();
            }
            if (totb.followingUserIsEnabled()) {
                totb.setCanFollowUser(false);
            }
            pathNavigation.moveTo(curTarget, 1);
            pathNavigation.tick();
            Vec3 toTarget = totb.position().vectorTo(curTarget.position());
            if (pathNavigation.isDone()) {
                float speed = pathNavigation.getSpeed();
                totb.setDeltaMovement(toTarget.lengthSqr() > speed * speed ? toTarget.normalize().scale(speed) : toTarget);
                if (totb.horizontalCollision) {
                    totb.setDeltaMovement(totb.getDeltaMovement().x(), Math.max(totb.getDeltaMovement().y(), speed), totb.getDeltaMovement().z());
                }
            }
            if (toTarget.lengthSqr() < 2.25d || totb.getBoundingBox().inflate(0.5).intersects(curTarget.getBoundingBox())) {
                MagnetBindingEffect bindingEffect = new MagnetBindingEffect(curTarget, totb);
                bindingEffect.withStand(stand);
                bindingEffect.setChainLength(2d, 2d);
                stand.userStandEffects.addEffect(bindingEffect);
                LivingEntity lastTarget = curTarget;
                List<Entity> nearbyEntities = level().getEntities(
                        getPowerUser(),
                        getPowerUser().getBoundingBox().inflate(totb.getMaxRange()),
                        entity -> bindingEffect.getTarget() != entity
                                && stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get()).noneMatch(otherBindingEffect -> otherBindingEffect.target == entity)
                                && entity instanceof LivingEntity
                                && entity.isAlive()
                                && entity.distanceTo(getPowerUser()) <= totb.getMaxRange()
                                && entity != stand.getUser()
                                && entity != totb
                                && entity != lastTarget
                                && Optional.ofNullable(pathNavigation.createPath(entity, 1)).map(Path::canReach).orElse(false));
                if (!nearbyEntities.isEmpty()) {
                    Optional<Entity> magneticEntity = nearbyEntities.stream().filter(entity ->
                            stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get())
                                    .anyMatch(magnetsEffect -> magnetsEffect.getTarget() == entity)).min(Comparator.comparingDouble(entity -> entity.distanceToSqr(lastTarget)));
                    boolean curTargetIsMagnetic = stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get())
                            .anyMatch(magnetsEffect -> magnetsEffect.getTarget() == lastTarget);

                    curTarget = magneticEntity.isPresent() && curTargetIsMagnetic ? (LivingEntity) magneticEntity.get() : (LivingEntity) nearbyEntities.stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(lastTarget))).get();
                } else {
                    setPhase(ActionPhase.PERFORM, 119);
                    syncPhaseChanges();
                }
            }
        }

        @Override
        public void actionTick() {
            StandPower stand = StandPower.get(powerUser.getEntityLiving(level()));
            StandEntity totb = stand != null ? stand.getSummonedStandEntity() : null;
            if (totb == null) return;
            if (level().isClientSide()) {
                addTrailPoint(totb);
            }
            if (totb.isManuallyControlled()) actionInManualControl(stand, totb);
            else actionInAutomaticMode(stand, totb);

        }


        @Override
        public void actionPerformEnd() {
            if (level().isClientSide()) return;
            if (pathNavigation != null) {
                pathNavigation.stop();
            }
            StandPower stand = StandPower.get(powerUser.getEntityLiving(level()));
            StandEntity totb = stand != null ? stand.getSummonedStandEntity() : null;
            if (totb == null || stand.getSummonedStandEntity().isManuallyControlled()) return;
            totb.setCanFollowUser(true);
            totb.retract();
            totb.updateNoPhysics();
        }

        @Override
        public void setPhase(ActionPhase phase, int tick) {
            if (phase == ActionPhase.RECOVERY)
                AbilityCooldownTracker.setCooldown(getPowerUser(), this.ability.getAbilityId(), COOLDOWN);
            super.setPhase(phase, tick);
        }
    }
}
