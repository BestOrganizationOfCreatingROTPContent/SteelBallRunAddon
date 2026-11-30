package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandStatFormulas;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class EntityMagnetsEffect extends StandEffectInstance {
    public static final double RANGE_MULTIPLIER = 2.0;

    public EntityMagnetsEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = true;
    }

    @Override
    protected void start() {

    }

    @Override
    @SuppressWarnings("unchecked")
    protected void tick() {
        if (userPower == null || this.getTarget() == null || !this.getTarget().isAlive()) {
            if (!level.isClientSide()) remove();
            return;
        }
        userPower.userStandEffects.getEffectsOfType((EntityCustomEffectType<? extends StandEffectInstance>) this.effectType).forEach(effect -> {
            if (effect != this && effect.getTarget() != null) {
                Entity entity = effect.getTarget();
                float effectStrength = moveTowards(entity);
                if (effectStrength > 0) {
                    userPower.consumeStamina(0.3f, true);
                }
                if (!level.isClientSide()) {
                    // this feels like something off to this stand, gotta focus on natural knife storage tm
//                    level.getEntities(entity, entity.getBoundingBox().inflate(0.2)).forEach(e -> {
//                        float movementDif = (float) e.getDeltaMovement().subtract(entity.getDeltaMovement()).length();
//                        e.hurt(e.damageSources().cramming(), movementDif);
//                    });
                    userPower.addExp(0.001f * effectStrength);
                }
            }
        });
    }

    @Override
    protected void stop() {

    }

    /**
     * Moves entity towards effect target entity
     */
    private float moveTowards(Entity entity) {
        double distanceToOwner = MathUtil.getAABBDistance(this.userPower.getUser().getBoundingBox(), getTarget().getBoundingBox());
        float effectStrength;
        double sizeRatio = this.getTarget().getBoundingBox().getSize() / entity.getBoundingBox().getSize();
        double rangeEffective = getStandUser().getAttribute(ModEntityAttributes.STAND_EFFECTIVE_RANGE).getValue() * RANGE_MULTIPLIER;
        double rangeMax = getStandUser().getAttribute(ModEntityAttributes.STAND_MAX_RANGE).getValue() * RANGE_MULTIPLIER;
        if (distanceToOwner <= rangeMax) {
            effectStrength = StandStatFormulas.rangeStrengthFactor(
                    rangeEffective,
                    rangeMax,
                    distanceToOwner);
            effectStrength = (effectStrength - 0.25f) * 4 / 3;
        } else effectStrength = 0f;

        double distanceToEntity = MathUtil.getAABBDistance(entity.getBoundingBox(), getTarget().getBoundingBox());
        if (distanceToEntity <= rangeMax) {
            distanceToEntity = distanceToEntity < 1 ? 1 : distanceToEntity;
            Vec3 deltaMovement = this.getTarget().position()
                    .subtract(entity.position())
                    .normalize()
                    .scale(1 / distanceToEntity / 10);
            deltaMovement = deltaMovement.scale(effectStrength * Math.sqrt(sizeRatio));

            TotBUtil.pushOnControllingSide(entity, deltaMovement);
        }
        return effectStrength;
    }
}
