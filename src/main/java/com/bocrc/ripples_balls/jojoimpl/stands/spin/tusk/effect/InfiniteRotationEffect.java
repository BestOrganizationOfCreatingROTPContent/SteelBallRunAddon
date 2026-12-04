package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.effect;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;

public class InfiniteRotationEffect extends StandEffectInstance {

    public double safeDistance = 2.0;

    public Vec3 applicationPos;

    public InfiniteRotationEffect(@Nonnull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = true;
    }

    public InfiniteRotationEffect(LivingEntity target) {
        super(AddonStandEffects.INFINITE_ROTATION.get());
        needsTarget = true;
    }

    @Override
    protected void start() {
        if (getTargetLiving() == null) {
            remove();
            return;
        }
        this.applicationPos = getTargetLiving().position();
    }

    @Override
    protected void tick() {
        LivingEntity target = getTargetLiving();
        if (target == null || applicationPos == null) return;
        Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.4f, 0);
        Vec3 toChained = applicationPos.subtract(targetPos);
        if (toChained.length() > safeDistance) {
            Vec3 resistance = toChained.normalize().scale(0.4);
            TotBUtil.pushOnControllingSide(target, resistance);
        }
    }

    @Override
    protected void stop() {

    }
}
