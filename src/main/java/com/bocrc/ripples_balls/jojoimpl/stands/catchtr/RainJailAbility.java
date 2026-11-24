package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionOBB;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.hitboxes.ExtendableOBB;
import com.github.standobyte.jojo.subsystems.hitboxes.OBBCollisionUtil;
import com.github.standobyte.jojo.subsystems.hitboxes.OrientedBoundingBox;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class RainJailAbility extends CatchTheAbility{
    public RainJailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId,JailRain::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE,12);
        setDefaultPhaseLength(ActionPhase.PERFORM,1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null && standPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_JAILING.get()).findAny().isPresent()){
            return ConditionCheck.GREEN_HIGHLIGHT;
        }
        return super.checkSpecificConditions(context);
    }

    public static class JailRain extends EntityActionInstance implements ActionOBB {
        ExtendableOBB botox;
        public JailRain(EntityActionType ability) {
            super(ability);
        }


        @Override
        public void actionPerformStart() {
            OrientedBoundingBox obb = new OrientedBoundingBox(new Vec3(0,performer.getBbHeight()/2,0), 13d, 13d, 13d, getPerformer().getYRot(), getPerformer().getXRot());
            this.botox =  new ExtendableOBB(obb,0,phasesLength.get(ActionPhase.PERFORM).intValue(),phasesLength.get(ActionPhase.PERFORM).intValue(),new Vec3(0, performer.getBbHeight()/2, 0));
            StandPower power = StandPower.get(performer);
            if(power != null){
                Vec3 mouthPos = performer.position()
                        .add(0, performer.getBbHeight()/2, 0)
                        .add(new Vec3(0, performer.getBbHeight() / 16F, performer.getBbWidth() * 0.5F)
                                .xRot(-performer.getXRot() * MathUtil.DEG_TO_RAD)
                                .yRot(-performer.getYRot() * MathUtil.DEG_TO_RAD));

                double range = power.getPowerType().getStandStats().rangeMax();
                Vec3 spLookVec = performer.getLookAngle();
                level().getEntities(performer, performer.getBoundingBox().inflate(13, 13, 13),
                        entity -> spLookVec.dot(entity.position().subtract(performer.position()).normalize()) > 0.886
                                && performer.hasLineOfSight(entity)
                                && !entity.is(performer)
                ).forEach(entity -> {
                    RainJailEffect walkingEffect = AddonStandAbilities.RAIN_JAILING.get().create(level());
                    power.userStandEffects.addEffect(walkingEffect.withTarget(entity));
                });
            }

        }

        @Override
        public void actionPerformEnd() {
            this.botox = null;
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.BUTTON_CHARGE) return;
            forceStop();
            syncPhaseChanges();
        }


        @Override
        public ExtendableOBB extendableOBB() {
            return botox;
        }
    }
}