package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class MagnifyParticlesEffect extends StandEffectInstance {
    private final List<LivingEntity> targets = new ArrayList<>();

    public static final ResourceLocation MAGNIFY_PARTICLES_SLOWDOWN_ID = RipplesAddon.resLoc("magnify_particles_slowdown");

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
                AttributeInstance attribute = target.getAttribute(Attributes.MOVEMENT_SPEED);

                double rangeMultiplier = 2.0; // for balance’s sake
                double rangeEffective = userPower.getPowerType().getStandStats().rangeEffective() * rangeMultiplier;
                double rangeMax = userPower.getPowerType().getStandStats().rangeMax() * rangeMultiplier;

                if (distance <= rangeMax) {
                    // calculates multiplier based on point between range effective and range max
                    double effectStrength = rangeMax != rangeEffective?
                            1 - (Math.max(distance - rangeEffective, 0) / (rangeMax - rangeEffective))
                            : 1;
                    if (attribute != null) {
                        double slownessStrength = 0.4; // todo need to determine this by amount of sand blocks nearby
                        attribute.addOrUpdateTransientModifier(new AttributeModifier(MAGNIFY_PARTICLES_SLOWDOWN_ID, -slownessStrength * effectStrength, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                    }
                } else {
                    if (attribute != null)
                        attribute.removeModifier(MAGNIFY_PARTICLES_SLOWDOWN_ID);
                }
            }
        }
    }

    @Override
    protected void stop() {
        if (!this.entity.level().isClientSide()) {
            for (LivingEntity target : targets) {
                AttributeInstance attribute = target.getAttribute(Attributes.MOVEMENT_SPEED);
                if (attribute != null)
                    attribute.removeModifier(MAGNIFY_PARTICLES_SLOWDOWN_ID);
            }
        }
    }
}
