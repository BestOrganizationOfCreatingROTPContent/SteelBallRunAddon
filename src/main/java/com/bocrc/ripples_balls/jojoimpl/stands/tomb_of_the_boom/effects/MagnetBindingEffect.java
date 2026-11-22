package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectsTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class MagnetBindingEffect extends StandEffectInstance {
    public static final double BIND_DISTANCE = 7.0;
    public static final double THRESHOLD = 3.0;

    @Nullable
    private LivingEntity chainedWith;

    private boolean isNoAi;

    public MagnetBindingEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        this.needsTarget = true;
    }
    // todo remove ragebait after the rotp update
    @Override
    protected void start() {
        var t = getTarget();
        setTargetEntity(null);
        setTargetEntity(t);

        if (this.getTarget() instanceof Mob mob) {
            this.isNoAi = mob.isNoAi();
        }
    }

    @Override
    protected void tick() {
        if (chainedWith == null || chainDistance() > (BIND_DISTANCE + THRESHOLD) * 2) {
            remove();
            return;
        }

        if (isMovementRestricted(this.getTarget().getDeltaMovement())) {
            double leftCapacity = chainDistance() - (THRESHOLD + BIND_DISTANCE);
            double leftRatio = leftCapacity / THRESHOLD;

            this.getTarget().setDeltaMovement(getTarget().getDeltaMovement().reverse().scale(leftRatio));
            if (this.getTarget() instanceof Mob mob && !isNoAi) {
                mob.setNoAi(true);
            }
        } else {
            if (this.getTarget() instanceof Mob mob && !isNoAi) {
                mob.setNoAi(false);
            }
        }
    }

    @Override
    protected void stop() {
        if (!isNoAi && getTarget() instanceof Mob mob)
            mob.setNoAi(isNoAi);
    }

    @Nullable
    public LivingEntity getChainedWith() {
        return chainedWith;
    }

    public void setChainedWith(@Nullable LivingEntity secondTarget) {
        this.chainedWith = secondTarget;
    }

    private double chainDistance() {
        return chainDistance(Vec3.ZERO);
    }

    private double chainDistance(Vec3 deltaMovement) {
        if (chainedWith == null) return 0.0;

        return this.getTarget().distanceToSqr(chainedWith.position().subtract(deltaMovement.scale(0.1)));
    }

    public boolean isMovementRestricted() {
        if (chainDistance() >= BIND_DISTANCE) {
            Vec3 chainVec = chainedWith.position().subtract(this.getTarget().position());
            Vec3 movementVec = this.getTarget().getDeltaMovement();
            double movementAlignment = movementVec.dot(chainVec);

            return movementAlignment <= 0;
        }
        return false;
    }

    public boolean isMovementRestricted(Vec3 deltaMovement) {
        if (chainDistance() >= BIND_DISTANCE) {
            Vec3 chainVec = chainedWith.position().subtract(this.getTarget().position());
            double movementAlignment = deltaMovement.dot(chainVec);

            return movementAlignment <= 0;
        }
        return false;
    }

    public static boolean isMovementRestrictedForClient() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;

        return StandEffectsTarget.getEffectsTargetedBy(mc.player, AddonStandEffects.EFFECT_MAGNET_BINDING.get())
                .anyMatch(MagnetBindingEffect::isMovementRestricted);
    }

    public static boolean isMovementRestrictedForClient(Vec3 deltaMovement) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;

        return StandEffectsTarget.getEffectsTargetedBy(mc.player, AddonStandEffects.EFFECT_MAGNET_BINDING.get())
                .anyMatch(e -> e.isMovementRestricted(deltaMovement));
    }
}
