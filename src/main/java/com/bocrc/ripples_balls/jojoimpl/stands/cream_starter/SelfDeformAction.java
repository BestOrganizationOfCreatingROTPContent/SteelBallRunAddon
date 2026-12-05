package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonTags;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityLingeringSoundInstance;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class SelfDeformAction extends CreamStarterAbility{
    public SelfDeformAction(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SelfDeform::new);
        usageGroup = AbilityUsageGroup.UTILITY;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE, 15);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,5);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        return findSpot(context.getUser()) == null? ConditionCheck.NEGATIVE: ConditionCheck.POSITIVE;
    }



    public static class SelfDeform extends EntityActionInstance {
        protected float buttonChargeRatio;
        public SelfDeform(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onButtonStopHold() {
            switch (getPhase()) {
                case BUTTON_CHARGE -> {
                    phasesLength.put(ActionPhase.WINDUP, 0f);
                    syncPhaseChanges();
                }
                case WINDUP -> {
                    setPhaseStart(ActionPhase.PERFORM);
                    syncPhaseChanges();
                }
                default -> {}
            }
        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            if (getPhase() == ActionPhase.BUTTON_CHARGE && newPhase != ActionPhase.BUTTON_CHARGE) {
                this.buttonChargeRatio = getPhaseRatio();
            }
        }

        @Override
        public void actionTick() {
            if(phase == ActionPhase.RECOVERY){
                StandPower power = StandPower.get(performer);
                if(power != null){
                    EntityLingeringSoundInstance sound = new EntityLingeringSoundInstance(ClientsideSoundsHelper.withStandSkin(
                            AddonSoundEvents.SPRAY.get(), power),
                            performer.getSoundSource(), 1, 1, performer, level());
                    ClientsideSoundsHelper.playNonVanillaClassSound(sound);
                }
            }
        }

        @Override
        public void actionPerformStart() {
            if(!level().isClientSide){
                Vec3 spot = findSpot(performer);
                if (spot == null) return;

                performer.teleportTo(spot.x, spot.y, spot.z);
                performer.setPose(fits(performer, spot, Pose.STANDING) ? Pose.STANDING
                        : fits(performer, spot, Pose.CROUCHING) ? Pose.CROUCHING
                        : Pose.SWIMMING);

                StandPower stand = StandPower.get(performer);
                if(stand != null && stand.hasPower()){
                    stand.consumeStamina(50,false);
                    stand.addExp(.15F);
                }
            }
        }
    }

    private static Vec3 findSpot(LivingEntity user) {
        Level level = user.level();
        BlockHitResult result = HitResultUtil.clipBlocks(new ClipContext(user.getEyePosition(), user.getEyePosition().add(user.getLookAngle().scale(3)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.of(user)), level);
        if (result.getType() != HitResult.Type.BLOCK) return null;
        BlockPos hit = result.getBlockPos();

        if (Math.abs(user.getViewXRot(1)) < 75) {
            if (!level.getBlockState(hit).is(AddonTags.Blocks.CS_HORIZONTAL)) return null;
            Vec3 floor = Vec3.atBottomCenterOf(hit.relative(Direction.fromYRot(user.getViewYRot(1))));
            Vec3 slab = floor.add(0, .5, 0);
            return fits(user, floor, Pose.STANDING) || fits(user, floor, Pose.CROUCHING) || fits(user, floor, Pose.SWIMMING) ? floor
                    : fits(user, slab, Pose.STANDING) || fits(user, slab, Pose.CROUCHING) || fits(user, slab, Pose.SWIMMING) ? slab
                    : null;
        }

        if (!level.getBlockState(hit).is(AddonTags.Blocks.CS_VERTICAL)) return null;
        if (user.getViewXRot(1) > 0) {
            Vec3 standing = Vec3.atBottomCenterOf(hit).subtract(0, user.getDimensions(Pose.STANDING).height(), 0);
            Vec3 crouching = Vec3.atBottomCenterOf(hit).subtract(0, user.getDimensions(Pose.CROUCHING).height(), 0);
            Vec3 swimming = Vec3.atBottomCenterOf(hit).subtract(0, user.getDimensions(Pose.SWIMMING).height(), 0);
            return fits(user, standing, Pose.STANDING) ? standing
                    : fits(user, crouching, Pose.CROUCHING) ? crouching
                    : fits(user, swimming, Pose.SWIMMING) ? swimming
                    : null;
        } else {
            Vec3 top = Vec3.atBottomCenterOf(hit.above());
            return fits(user, top, Pose.STANDING) || fits(user, top, Pose.CROUCHING) || fits(user, top, Pose.SWIMMING)? top: null;
        }
    }

    private static boolean fits(LivingEntity user, Vec3 pos, Pose pose) {
        return user.level().noCollision(user, user.getDimensions(pose).makeBoundingBox(pos).deflate(0.0000001));
    }
}
