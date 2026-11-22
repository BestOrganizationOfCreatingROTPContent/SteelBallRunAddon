package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.jojoimpl.simple_navigation.FlyingPathNavigation2;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityManualControlToggle;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

// Стенд преследует цель, а затем есть 2 пути:
// 1. Если поблизости есть моб с эффектом магнетизма, стенд ищет путь до этого моба и тащит за собой цель.
// Когда стенд долетает до моба, он цепляет и его. Лимит - 3 моба. Когда он достигнут, стенд останавливается
// 2. Если мобов с магнетизмом возле цели нет, то стенд просто останавливается на первой.

public class ChaseTargetEffect extends StandEffectInstance {
    public FlyingPathNavigation2 pathNavigation;

    public ChaseTargetEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        removeOnStandChanged = true;
        needsTarget = true;
        removeOnUserLogout = true;
        removeOnUserDeath = true;
    }

    @Override
    protected void start() {
        if (this.userPower == null) {
            this.remove();
            return;
        }
        StandEntity totb = this.userPower.getSummonedStandEntity();
        if (totb == null || getTargetLiving() == null) return;
        totb.setCanFollowUser(false);

    }

    @Override
    protected void tick() {
        if (this.userPower == null) {
            this.remove();
            return;
        }
        StandEntity totb = this.userPower.getSummonedStandEntity();

        if (totb == null || getTargetLiving() == null || totb.level().isClientSide()) return;
        if (totb.followingUserIsEnabled() || totb.isManuallyControlled()) {
            StandEntityManualControlToggle.off(totb.level(), totb, true);
        }
        if (pathNavigation == null) {
            pathNavigation = new FlyingPathNavigation2(totb);
        }
        LivingEntity user = getStandUser();
        pathNavigation.range = (float) (totb.distanceTo(user) + totb.getMaxRangeForMovement(user));
        pathNavigation.moveTo(getTargetLiving(), 1);
        pathNavigation.tick();
        double distanceToTarget = totb.position().vectorTo(getTargetLiving().position()).length();
        if (distanceToTarget <= 1) {
            pathNavigation.stop();
            totb.setCanFollowUser(true);
            this.remove();
        }
    }

    @Override
    protected void stop() {
        if (pathNavigation != null) {
            pathNavigation.stop();
        }
        StandEntity totb = this.userPower != null ? this.userPower.getSummonedStandEntity() : null;
        if (totb == null || totb.level().isClientSide()) return;
        totb.setCanFollowUser(true);
        totb.retract();
        totb.updateNoPhysics();
    }

    private void chaseTarget(StandEntity totb) {

//        totb.manualControlInput();

    }
}