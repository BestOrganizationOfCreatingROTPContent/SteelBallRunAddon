package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public class EntityMagnetsEffect extends StandEffectInstance {
    public EntityMagnetsEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = true;
    }

    @Override
    protected void start() {

    }

    @Override @SuppressWarnings("unchecked")
    protected void tick() {
        if (userPower == null) {
            remove();
            return;
        }
        if (!this.getTarget().isAlive() || this.getTarget() == null) {
            remove();
            return;
        }
        userPower.userStandEffects.getEffectsOfType((EntityCustomEffectType<? extends StandEffectInstance>) this.effectType).forEach(effect -> {
            if (effect != this && effect.getTarget() != null) {
                Entity entity = effect.getTarget();
                if (entity.isControlledByLocalInstance()) {
                    moveToOthers(entity);
                } else if (!level.isClientSide()) {
                    moveToOthers(entity);
                    level.getEntities(entity, entity.getBoundingBox().inflate(0.2)).forEach(e -> {
                        e.hurt(e.damageSources().cramming(), 0.1f);
                    });
                }
            }
        });
    }

    @Override
    protected void stop() {

    }

    private void moveToOthers(Entity entity) {
        entity.addDeltaMovement(this.getTarget().position().subtract(entity.position()).normalize().scale(1 / 20.0));
    }
}
