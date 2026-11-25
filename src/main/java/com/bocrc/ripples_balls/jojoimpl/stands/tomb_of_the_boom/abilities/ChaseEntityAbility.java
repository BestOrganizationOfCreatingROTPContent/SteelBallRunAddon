package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.client.particle.AddonParticleUtil;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.simple_navigation.FlyingPathNavigation2;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityManualControlToggle;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChaseEntityAbility extends StandEntityAbility {
    public ChaseEntityAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChaseEntityAbility.ChaseEntity::new);
        setDefaultPhaseLength(ActionPhase.PERFORM, 120);
    }

    @Override
    public void renderAbilityIcon(Power<?> context, GuiGraphics guiGraphics, TextureAtlasSprite sprite, float x, float y, int color) {
        renderStand(context, guiGraphics, x, y, color);
        super.renderAbilityIcon(context, guiGraphics, sprite, x, y, color);
    }

    private void renderStand(Power<?> context, GuiGraphics guiGraphics, float x, float y, int color) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if (standPower != null) {
            PoseStack poseStack = guiGraphics.pose();
            guiGraphics.enableScissor((int) x, (int) y, (int) x + 16, (int) y + 16);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            PowerHud.renderStandIcon(StandSkinsLoader.getInstance().getSkin(standPower), poseStack, (int) x + 4, y - 4, FastColor.ARGB32.multiply(color, 0x90FFFFFF));
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            poseStack.pushPose();
            poseStack.scale(1f, 1f, 1);
            poseStack.translate(x, y, 0);
            ClientUtil.renderEntityFace(poseStack, x + 4, y + 10, standPower.getUser(), color, false);
            poseStack.popPose();
            guiGraphics.disableScissor();
        }
    }

    public static class ChaseEntity extends EntityActionInstance {
        public FlyingPathNavigation2 pathNavigation;
        public List<Vec3> trailPoints = new ArrayList<>();
        private LivingEntity curTarget;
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
                if (totb == null) return;
                totb.setCanFollowUser(false);
                curTarget = targetEntity;
            }
        }

        @Override
        public void actionTick() {
            StandPower stand = StandPower.get(powerUser.getEntityLiving(level()));
            StandEntity totb = stand != null ? stand.getSummonedStandEntity() : null;
            if (totb == null) return;
            if (level().isClientSide()) {
                Vec3 trailPoint = totb.position();
                trailPoints.addFirst(trailPoint);
                Vec3 movement = totb.position().vectorTo(trailPoint).normalize().scale(0.15f);
                Vec3 source = ModelUtil.getModelPartPos(totb, "tail_pos", new Vec3(0, 0.0f, 0));
                for (int i = 0; i < 3; i++){
                    AddonParticleUtil.createIronSandParticle(trailPoint.add(source == null ? Vec3.ZERO : source), movement);
                }
                return;
            }
            if (curTarget == null)
                return;
            if (totb.followingUserIsEnabled() || totb.isManuallyControlled()) {
                StandEntityManualControlToggle.off(totb.level(), totb, true);
            }
            if (pathNavigation == null) {
                pathNavigation = new FlyingPathNavigation2(totb);
            }
            LivingEntity user = getPowerUser();
            pathNavigation.range = (float) (totb.distanceTo(user) + totb.getMaxRangeForMovement(user));
            pathNavigation.moveTo(curTarget, 1);
            pathNavigation.tick();
            double distanceToTarget = totb.position().vectorTo(curTarget.position()).lengthSqr();
            if (distanceToTarget < 2.25d + 0d - 0d) {
                MagnetBindingEffect bindingEffect = new MagnetBindingEffect(curTarget, totb);
                bindingEffect.withStand(stand);
                bindingEffect.setChainLength(2d, 2d);
                stand.userStandEffects.addEffect(bindingEffect);
                List<Entity> nearbyEntities = level().getEntities(
                        getPowerUser(),
                        getPowerUser().getBoundingBox().inflate(totb.getMaxRange()),
                        entity -> bindingEffect.getTarget() != entity
                                && stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get()).noneMatch(otherBindingEffect -> otherBindingEffect.target == entity)
                                && entity instanceof LivingEntity
                                && entity != stand.getUser()
                                && entity != totb
                                && entity != curTarget);
                if (!nearbyEntities.isEmpty()) {
                    Optional<Entity> magneticEntity = nearbyEntities.stream().filter(entity ->
                            stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get())
                                    .anyMatch(magnetsEffect -> magnetsEffect.getTarget() == entity)).findFirst();
                    boolean curTargetIsMagnetic = stand.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get())
                            .anyMatch(magnetsEffect -> magnetsEffect.getTarget() == curTarget);

                    curTarget = magneticEntity.isPresent() && curTargetIsMagnetic ? (LivingEntity) magneticEntity.get() : (LivingEntity) nearbyEntities.getFirst();
                } else {
                    setPhase(ActionPhase.PERFORM, 119);
                    syncPhaseChanges();
                }
            }
        }

        @Override
        public void actionPerformEnd() {
            if (level().isClientSide()) return;
            if (pathNavigation != null) {
                pathNavigation.stop();
            }
            StandPower stand = StandPower.get(powerUser.getEntityLiving(level()));
            StandEntity totb = stand != null ? stand.getSummonedStandEntity() : null;
            if (totb == null) return;
            totb.setCanFollowUser(true);
            totb.retract();
            totb.updateNoPhysics();
        }
    }
}
