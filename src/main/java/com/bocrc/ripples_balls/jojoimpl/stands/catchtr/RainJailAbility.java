package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionOBB;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.hitboxes.ExtendableOBB;
import com.github.standobyte.jojo.subsystems.hitboxes.OBBCollisionUtil;
import com.github.standobyte.jojo.subsystems.hitboxes.OrientedBoundingBox;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public class RainJailAbility extends CatchTheAbility{
    public RainJailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId,JailRain::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE,12);
        setDefaultPhaseLength(ActionPhase.PERFORM,1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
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
            if(power == null) return;
            power.consumeStamina(80, true);
            if(level().isClientSide) return;
            AbilityCooldownTracker.setCooldown(performer, ability.getAbilityId(), 60);

            double range = power.getPowerType().getStandStats().rangeMax();
            Vec3 eyePos = performer.getEyePosition();
            Vec3 lookVec = performer.getLookAngle();
            List<LivingEntity> targets = level().getEntitiesOfClass(LivingEntity.class, performer.getBoundingBox().inflate(range),
                    entity -> entity != performer && entity.isAlive() && !entity.isSpectator()
                    && !(entity instanceof StandEntity stand && stand.getUser() == performer)
                    && entity.getBoundingBox().getCenter().distanceTo(eyePos) < range
                    && lookVec.dot(entity.getBoundingBox().getCenter().subtract(eyePos).normalize()) > .5
                    && performer.hasLineOfSight(entity));
            targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(performer)));

            targets.stream().limit(8).forEach(target -> power.userStandEffects.getOrCreateEffect(AddonStandAbilities.RAIN_JAILING.get(), target).tickCount = 0);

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