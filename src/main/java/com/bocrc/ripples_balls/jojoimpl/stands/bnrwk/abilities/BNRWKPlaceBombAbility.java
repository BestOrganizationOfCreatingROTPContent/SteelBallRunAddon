package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BombUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKParticleAim;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AvailableAbilities;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BNRWKPlaceBombAbility extends StandEntityAbility {

    public BNRWKPlaceBombAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BokuNoRhythmWoKiitekurePlaceBomb::new);
    }

    public static final Set<UUID> _aimingAtParticle = ConcurrentHashMap.newKeySet();

    @Override
    public Ability replaceWithSubAbility(Power<?> context, AvailableAbilities abilities) {
        LivingEntity user = context.getUser();
        boolean aimingAtParticle = user.level().isClientSide() ? BNRWKParticleAim.isAiming(user) : _aimingAtParticle.contains(user.getUUID());
        if (aimingAtParticle) {
            return abilities.getContextVariation("place_particle_bomb");
        }
        return super.replaceWithSubAbility(context, abilities);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        var aim = power.getUser().level().isClientSide() ? ClientsideAim.playerAim : LivingComponentAction.getAim(power.getUser());
        if (aim == null || aim.getTarget() == null || aim.getTarget().getType() == ActionTarget.TargetType.EMPTY) return ConditionCheck.NEGATIVE;
        return super.checkSpecificConditions(power);
    }

    @Override
    public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
        if (isClientPlayer) {
            BNRWKParticleAim.writeAimedParticle(serverboundBuf, user);
        }
    }

    public static class BokuNoRhythmWoKiitekurePlaceBomb extends EntityActionInstance {
        public BokuNoRhythmWoKiitekurePlaceBomb(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
//            if (level().isClientSide()) return;
            ActionTarget aimTarget = LivingComponentAction.getAim(performer).getTarget();
            LivingEntity user = getPowerUser();
            switch (aimTarget.getType()){
                case ENTITY:
                    Entity targetEntity = aimTarget.getEntity();
                    if (targetEntity instanceof LivingEntity livingTarget && targetEntity != performer && targetEntity != user){
                        BombUtil.plantBombOn(user, livingTarget);
                        livingTarget.hurt(user.damageSources().mobAttack(livingTarget), 0.0f);
                    }
                    return;
                case BLOCK:
                    BlockPos blockPos = aimTarget.getBlockPos();
                    Direction targetedFace = aimTarget.getFace();
                    Vec3 directionOffset = new Vec3(targetedFace.step());
                    Vec3 pos = Vec3.atCenterOf(blockPos.relative(targetedFace, 1)).add(directionOffset.scale(0.5F).reverse());
                    BombUtil.spawnStaticBomb(level(), pos, user, BombUtil.maxTicksBeforeExplosion, targetedFace);
                    return;
                default:
            }
        }
    }
}
