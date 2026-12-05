package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.bocrc.ripples_balls.util.AddonMathUtil;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandStatFormulas;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class MagnifyParticlesEffect extends StandEffectInstance {
    public static final int ENTITIES_LIMIT = 3;
    public static final double RANGE_MULTIPLIER = 2.0; // for balance’s sake
    public static final ResourceLocation MAGNIFY_PARTICLES_SLOWDOWN_ID = RipplesAddon.resLoc("magnify_particles_slowdown");
    public static final ResourceLocation MAGNIFY_PARTICLES_JUMP_STRENGTH_ID = RipplesAddon.resLoc("magnify_particles_jump_strength");
    public static final ResourceLocation MAGNIFY_PARTICLES_ATTACK_SPEED_ID = RipplesAddon.resLoc("magnify_particles_attack_speed");
    public static final ResourceLocation MAGNIFY_PARTICLES_BREAK_SPEED_ID = RipplesAddon.resLoc("magnify_particles_break_speed");
    private static final double UPDATE_DISTANCE = 0.1;
    private static final double SLOWDOWN_BASE = 0.15;

    private double _cachedDistance = -1;

    public MagnifyParticlesEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = true;
    }

    private static void removeModifiers(LivingEntity target) {
        Arrays.stream(AFFECTED_ATTRIBUTES.values()).forEach(a -> {
            AttributeInstance instance = target.getAttribute(a.attribute);
            if (instance != null)
                instance.removeModifier(a.id);
        });
    }

    @Override
    protected void start() {
    }

    @Override
    protected void tick() {
        //if (!level.isClientSide()) {
            LivingEntity target = getTargetLiving();
            if (target == null || !target.isAlive()) {
                if (!level.isClientSide()) remove();
                return;
            }
            if (userPower == null) return;
            double distance = MathUtil.getAABBDistance(target.getBoundingBox(), this.getEntity().getBoundingBox());
            if (_cachedDistance >= 0 && AddonMathUtil.approximatelyCompare(_cachedDistance, distance, UPDATE_DISTANCE) == 0.0)
                return;
            _cachedDistance = distance;

            double rangeEffective = getStandUser().getAttribute(ModEntityAttributes.STAND_EFFECTIVE_RANGE).getValue() * RANGE_MULTIPLIER;
            double rangeMaxMultiplied = getStandUser().getAttribute(ModEntityAttributes.STAND_MAX_RANGE).getValue() * RANGE_MULTIPLIER;
            double standStrength = getStandUser().getAttribute(ModEntityAttributes.STAND_STRENGTH).getValue() / 5.0;

            if (distance <= rangeMaxMultiplied) {
                double effectStrength = StandStatFormulas.rangeStrengthFactor(rangeEffective, rangeMaxMultiplied, distance);
                double slownessStrength = (SLOWDOWN_BASE + getSlowdownStrengthByLocation(target, (int) userPower.getPowerType().getStandStats().rangeMax())) * standStrength;

                Arrays.stream(AFFECTED_ATTRIBUTES.values()).forEach(a -> {
                    AttributeInstance instance = target.getAttribute(a.attribute);
                    if (instance != null)
                        instance.addOrUpdateTransientModifier(new AttributeModifier(a.id, -slownessStrength * effectStrength, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                });
                userPower.consumeStamina(0.2f, true);
                userPower.addExp((float) effectStrength * 0.001f);
            } else {
                removeModifiers(target);
            }
        //}
    }

    @Override
    protected void stop() {
        if (!level.isClientSide() && getTargetLiving() != null) {
            removeModifiers(getTargetLiving());
        }
    }

    private double getSlowdownStrengthByLocation(LivingEntity target, int range) {
        int blocksCount = AddonUtil.getBlockInSqArea(target.level(),
                        target.getBlockPosBelowThatAffectsMyMovement(),
                        range,
                        TotBUtil::blockContainsIron).size();
        return (5 / Math.pow(range, 3)) * Math.sqrt(blocksCount);
    }

    private enum AFFECTED_ATTRIBUTES {
        MOVEMENT_SPEED(Attributes.MOVEMENT_SPEED, MAGNIFY_PARTICLES_SLOWDOWN_ID),
        JUMP_STRENGTH(Attributes.JUMP_STRENGTH, MAGNIFY_PARTICLES_JUMP_STRENGTH_ID),
        ATTACK_SPEED(Attributes.ATTACK_SPEED, MAGNIFY_PARTICLES_ATTACK_SPEED_ID),
        BLOCK_BREAK_SPEED(Attributes.BLOCK_BREAK_SPEED, MAGNIFY_PARTICLES_BREAK_SPEED_ID);

        final Holder<Attribute> attribute;
        final ResourceLocation id;

        AFFECTED_ATTRIBUTES(Holder<Attribute> attribute, ResourceLocation id) {
            this.attribute = attribute;
            this.id = id;
        }
    }
}
