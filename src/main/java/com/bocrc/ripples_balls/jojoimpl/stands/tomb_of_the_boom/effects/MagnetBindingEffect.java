package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public class MagnetBindingEffect extends StandEffectInstance {
    public double safeDistance = 7.0;
    public double threshold = 3.0;

    public LivingEntity target;
    public LivingEntity chainedWith;

    public MagnetBindingEffect(@NotNull EntityCustomEffectType<?> effectType) { super(effectType); }

    public MagnetBindingEffect(LivingEntity target, LivingEntity chainedWith) {
        super(AddonStandEffects.EFFECT_MAGNET_BINDING.get());
        this.target = target;
        this.chainedWith = chainedWith;
    }

    @Override
    protected void start() {}

    @Override
    protected void tick() {
        if (chainedWith == null || target == null || chainDistance() > 6 + Math.pow(safeDistance + threshold, 2)) {
            remove();
            return;
        }
        if (userPower == null) return;

        if (startsResisting()) {
            double spaceLeft = chainDistance() - safeDistance;
            double leftRatio = spaceLeft / threshold;

            Vec3 toChained = chainedWith.position().subtract(this.target.position()).normalize();

            Vec3 resistance = toChained.scale(0.1).scale(Math.pow(leftRatio, 4));
            if (chainedWith instanceof Mob mob && mob.isNoAi()) {
                this.target.addDeltaMovement(resistance);
            } else if (userPower.getSummonedStandEntity() != target) {
                double sizeRatio = this.chainedWith.getBoundingBox().getSize() / this.target.getBoundingBox().getSize();
                sizeRatio = sizeRatio == 1.0? 0.5: sizeRatio;

                this.target.addDeltaMovement(resistance.scale(sizeRatio));
                if (userPower.getSummonedStandEntity() != chainedWith) this.chainedWith.addDeltaMovement(resistance.reverse().scale(1 / sizeRatio));
            }
        }
    }

    @Override
    protected void stop() {}

    public void setChainLength(double safeDistance, double threshold) {
        this.safeDistance = safeDistance;
        this.threshold = threshold;
    }

    public double chainDistance() {
        if (chainedWith == null || getTarget() == null) return 0.0;

        return MathUtil.getAABBDistance(chainedWith.getBoundingBox(), target.getBoundingBox());
    }

    public boolean startsResisting() {
        return chainDistance() > safeDistance;
    }

    /**
     * @see com.github.standobyte.jojo.powersystem.standpower.effect.UserStandEffects#getEffectsInRange
     */
    public static Stream<MagnetBindingEffect> getEffectsInRange(StandPower power, double range, LivingEntity user) {
        double rangeSqr = range * range;
        return power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get())
                .filter(effect -> {
                    return (effect.target != null && effect.target.distanceToSqr(user) < rangeSqr) ||
                            (effect.chainedWith != null && effect.chainedWith.distanceToSqr(user) < rangeSqr);
                });
    }
}
