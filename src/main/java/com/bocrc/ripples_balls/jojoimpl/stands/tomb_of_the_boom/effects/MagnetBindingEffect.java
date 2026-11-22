package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class MagnetBindingEffect extends StandEffectInstance {
    public static final double SAFE_DISTANCE = 7.0;
    public static final double THRESHOLD = 3.0;

    @Nullable
    private LivingEntity chainedWith;

    private boolean initial = true;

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
    }

    @Override
    protected void tick() {
        if ((chainedWith == null && !initial) || chainDistance() > Math.pow(SAFE_DISTANCE + THRESHOLD, 2)) {
            remove();
            return;
        }
        // tf this is not "not nullable"
        if (this.getTarget() == null) return;

        if (startsResisting()) {
            double spaceLeft = chainDistance() - SAFE_DISTANCE;
            double leftRatio = spaceLeft / THRESHOLD;

            Vec3 toChained = chainedWith.position().subtract(this.getTarget().position()).normalize();

            Vec3 resistance = toChained.scale(0.1).scale(Math.pow(leftRatio, 4));
            if (chainedWith instanceof Mob mob && mob.isNoAi()) {
                this.getTarget().addDeltaMovement(resistance);
            } else {
                double sizeRatio = this.chainedWith.getBoundingBox().getSize() / this.getTarget().getBoundingBox().getSize();
                sizeRatio = sizeRatio == 1.0? 0.5: sizeRatio;

                this.getTarget().addDeltaMovement(resistance.scale(sizeRatio));
                this.chainedWith.addDeltaMovement(resistance.reverse().scale(1 / sizeRatio));
            }
        }
    }

    @Override
    protected void stop() {
        if (chainedWith != null) {
            userPower.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get())
                    .forEach(e -> {
                        if (getTarget() != null)
                            if (this.getTarget().equals(chainedWith))
                                e.remove();
                    });
        }
    }

    @Nullable
    public LivingEntity getChainedWith() {
        return chainedWith;
    }

    public void setChainedWith(@NotNull LivingEntity secondTarget) {
        this.chainedWith = secondTarget;
        this.initial = false;
    }

    public double chainDistance() {
        if (chainedWith == null) return 0.0;

        return MathUtil.getAABBDistance(chainedWith.getBoundingBox(), getTarget().getBoundingBox());
    }

    public boolean startsResisting() {
        return chainDistance() > SAFE_DISTANCE;
    }
}
