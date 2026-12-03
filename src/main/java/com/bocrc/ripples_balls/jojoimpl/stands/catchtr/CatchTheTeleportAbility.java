package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionOBB;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.hitboxes.ExtendableOBB;
import com.github.standobyte.jojo.subsystems.hitboxes.OBBCollisionUtil;
import com.github.standobyte.jojo.subsystems.hitboxes.OrientedBoundingBox;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

public class CatchTheTeleportAbility extends CatchTheAbility{

    public CatchTheTeleportAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, onTeleportRain::new);
        this.usageGroup = AbilityUsageGroup.UTILITY;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE, 16);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 12);
    }

    public static class onTeleportRain extends EntityActionInstance implements ActionOBB {
        private ExtendableOBB box;
        private Vec3 retainPos;
        public onTeleportRain(EntityActionType ability) {
            super(ability);
        }
        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            float lifespan = phasesLength.getFloat(ActionPhase.PERFORM)+ phasesLength.getFloat(ActionPhase.BUTTON_CHARGE)+phasesLength.getFloat(ActionPhase.RECOVERY);
            OrientedBoundingBox obb = new OrientedBoundingBox(new Vec3(0, 1.35, 0), 0.25d, 0.25d, 1d, getPerformer().getYRot(), getPerformer().getXRot());
            this.box = new ExtendableOBB(obb, 1.1F, (int) lifespan, (int) phasesLength.getFloat(ActionPhase.BUTTON_CHARGE), new Vec3(0, 1.35, 0));
        }

        @Override
        public void actionTick(){
            if(extendableOBB() != null){
                //Moving the vine
                Vec3 pos = getPerformer().position();
                Vec3 offset = new Vec3(0.0, 1.5, 0)
                        .yRot(-getPerformer().yBodyRot * MathUtil.DEG_TO_RAD);
                this.extendableOBB().updatePosition(level(), pos, offset, getPerformer().getXRot(), getPerformer().getYRot());

                if(getPhase() == ActionPhase.BUTTON_CHARGE){
                    Vec3 endPos = retainPos = this.extendableOBB().rotatableHitbox().center.add(getPerformer().getLookAngle().scale(extendableOBB().rotatableHitbox().extent.length()));
                    HitResult result = level().clip(new ClipContext(extendableOBB().rotatableHitbox().center, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.empty()));
                    if (!level().isClientSide()){
                        OBBCollisionUtil.getEntitiesInOBB(level(), this.extendableOBB().rotatableHitbox(),
                                entity -> entity instanceof LivingEntity && entity.isAlive() && !entity.isSpectator() && entity != getPerformer() && entity != getPowerUser()
                                && getPerformer().getLookAngle().dot(entity.getBoundingBox().getCenter().subtract(getPerformer().getEyePosition())) > 0
                                && performer.hasLineOfSight(entity)
                        ).stream().findFirst().ifPresent(entity -> {
                            retainPos = entity.position().subtract(getPerformer().getLookAngle().multiply(1, 0, 1).normalize().scale(entity.getBbWidth() / 2 + performer.getBbWidth() / 2 + .1));
                            setPhaseStart(ActionPhase.PERFORM);
                            syncPhaseChanges();
                        });
                    }
                    if (result instanceof BlockHitResult blockHitResult){
                        BlockState blockCollision = OBBCollisionUtil.getCollidingBlock(level(), blockHitResult.getBlockPos());
                        if(blockCollision != null){
                            if(!blockCollision.getCollisionShape(level(),blockHitResult.getBlockPos()).isEmpty()){
                                retainPos =  this.extendableOBB().rotatableHitbox().center.add(getPerformer().getLookAngle().scale(extendableOBB().rotatableHitbox().extent.length()-1));
                                setPhaseStart(ActionPhase.PERFORM);
                                syncPhaseChanges();
                            }
                        }
                    }
                }
                this.extendableOBB().tick();
            }



        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            if(newPhase != ActionPhase.PERFORM) return;
            StandPower power = StandPower.get(performer);
            if(power != null) power.consumeStamina(60, true);
            if(!level().isClientSide && retainPos != null){
                performer.teleportTo(retainPos.x,retainPos.y,retainPos.z);
                retainPos = null;
                if(power != null) power.addExp(.05F);
            }
        }

        @Override
        public void actionPerformEnd() {
            box = null;
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.BUTTON_CHARGE) return;
            setPhaseStart(ActionPhase.PERFORM);
            syncPhaseChanges();
        }



        @Override
        public ExtendableOBB extendableOBB() {
            return box;
        }
    }


}
