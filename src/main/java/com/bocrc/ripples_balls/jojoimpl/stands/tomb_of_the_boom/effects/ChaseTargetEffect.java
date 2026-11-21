package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.jojoimpl.stand_navigation.FlyingPathNavigation2;
import com.github.standobyte.jojo.adventure.npc.ai.player_crutch._MobAIVanillaClassesHelper;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandStatFormulas;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

// Стенд преследует цель, а затем есть 2 пути:
// 1. Если поблизости есть моб с эффектом магнетизма, стенд ищет путь до этого моба и тащит за собой цель.
// Когда стенд долетает до моба, он цепляет и его. Лимит - 3 моба. Когда он достигнут, стенд останавливается
// 2. Если мобов с магнетизмом возле цели нет, то стенд просто останавливается на первой.

public class ChaseTargetEffect extends StandEffectInstance {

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

        if (totb == null || getTargetLiving() == null) return;

        double distanceToTarget = totb.position().vectorTo(getTargetLiving().position()).length();
        if (distanceToTarget <= 1) {
            totb.setCanFollowUser(true);
            this.remove();
        }
    }

    @Override
    protected void stop() {

    }
    private void chaseTarget(StandEntity totb) {

//        totb.manualControlInput();

    }
}
