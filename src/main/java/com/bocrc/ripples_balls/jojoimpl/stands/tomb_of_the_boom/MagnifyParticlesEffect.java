package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class MagnifyParticlesEffect extends StandEffectInstance {
    private final List<LivingEntity> targets = new ArrayList<>();

    public MagnifyParticlesEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = false;
    }

    public void addTarget(LivingEntity target) {
        if (!this.targets.contains(target)) this.targets.add(target);
    }

    public void removeTarget(LivingEntity target) {
        this.targets.remove(target);
    }

    public List<LivingEntity> getTargets() {
        return this.targets;
    }

    @Override
    protected void start() {

    }

    @Override
    protected void tick() {
        if (!this.entity.level().isClientSide()) {
            for (LivingEntity target : targets) {
                if (!target.isAlive()) {
                    targets.remove(target);
                    return;
                }
                double distance = MathUtil.getAABBDistance(target.getBoundingBox(), this.getEntity().getBoundingBox());
                if (distance <= userPower.getPowerType().getStandStats().rangeMax()) {
                    double effectStrength = userPower.getPowerType().getStandStats().rangeMax() != userPower.getPowerType().getStandStats().rangeEffective()?
                            Math.clamp(distance / userPower.getPowerType().getStandStats().rangeMax() - userPower.getPowerType().getStandStats().rangeEffective(), 0, 1): 1;
                    target.push(new Vec3(0, 0.082, 0.0));
                }
            }
        }
    }

    @Override
    protected void stop() {

    }
}
