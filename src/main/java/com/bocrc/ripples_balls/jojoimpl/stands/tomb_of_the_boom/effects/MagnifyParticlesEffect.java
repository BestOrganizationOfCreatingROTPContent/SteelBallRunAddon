package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.util.AddonMathUtil;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Stream;

// todo rewrite this to multiple instances
public class MagnifyParticlesEffect extends StandEffectInstance {
    private final List<LivingEntity> targets = new ArrayList<>();

    private final Map<LivingEntity, Double> cachedDistance = new HashMap<>();
    private static final double UPDATE_DISTANCE = 0.1;
    private static final int ENTITIES_LIMIT = 3;
    public static final double RANGE_MULTIPLIER = 2.0; // for balance’s sake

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
    private static final double SLOWDOWN_BASE = 0.15;

    public static final ResourceLocation MAGNIFY_PARTICLES_SLOWDOWN_ID = RipplesAddon.resLoc("magnify_particles_slowdown");
    public static final ResourceLocation MAGNIFY_PARTICLES_JUMP_STRENGTH_ID = RipplesAddon.resLoc("magnify_particles_jump_strength");
    public static final ResourceLocation MAGNIFY_PARTICLES_ATTACK_SPEED_ID = RipplesAddon.resLoc("magnify_particles_attack_speed");
    public static final ResourceLocation MAGNIFY_PARTICLES_BREAK_SPEED_ID = RipplesAddon.resLoc("magnify_particles_break_speed");

    public MagnifyParticlesEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = false;
    }

    public void addTarget(LivingEntity target) {
        if (!this.targets.contains(target) && this.targets.size() <= ENTITIES_LIMIT) this.targets.add(target);
    }

    public void removeTarget(LivingEntity target) {
        this.targets.remove(target);

        Arrays.stream(AFFECTED_ATTRIBUTES.values()).forEach(a -> {
            var instance = target.getAttribute(a.attribute);
            if (instance != null) {
                instance.removeModifier(a.id);
            }
        });

        if (targets.isEmpty()) {
            this.remove();
        }
    }

    public List<LivingEntity> getTargets() {
        return this.targets;
    }

    @Override
    protected void start() {}

    @Override
    protected void tick() {
        if (!level.isClientSide()) {
            for (LivingEntity target : targets) {
                if (!target.isAlive()) {
                    removeTarget(target);
                    return;
                }
                double distance = MathUtil.getAABBDistance(target.getBoundingBox(), this.getEntity().getBoundingBox());
                cachedDistance.putIfAbsent(target, distance);

                if (AddonMathUtil.approximatelyCompare(cachedDistance.get(target), distance, UPDATE_DISTANCE) != 0.0) {
                    cachedDistance.put(target, distance);

                    double rangeEffective = userPower.getPowerType().getStandStats().rangeEffective() * RANGE_MULTIPLIER;
                    double rangeMaxMultiplied = userPower.getPowerType().getStandStats().rangeMax() * RANGE_MULTIPLIER;

                    if (distance <= rangeMaxMultiplied) {
                        // todo use StandStatsFormulas.standStrengthFactor
                        // calculates multiplier based on point between range effective and range max
                        double effectStrength = rangeMaxMultiplied != rangeEffective ?
                                1 - (Math.max(distance - rangeEffective, 0) / (rangeMaxMultiplied - rangeEffective))
                                : 1;
                        double slownessStrength = SLOWDOWN_BASE + getSlowdownStrengthByLocation(target, (int) userPower.getPowerType().getStandStats().rangeMax());

                        Arrays.stream(AFFECTED_ATTRIBUTES.values()).forEach(a -> {
                            AttributeInstance instance = target.getAttribute(a.attribute);
                            if (instance != null)
                                instance.addOrUpdateTransientModifier(new AttributeModifier(a.id, -slownessStrength * effectStrength, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                        });
                    } else {
                        Arrays.stream(AFFECTED_ATTRIBUTES.values()).forEach(a -> {
                            AttributeInstance instance = target.getAttribute(a.attribute);
                            if (instance != null)
                                instance.removeModifier(a.id);
                        });
                    }
                }
            }
        }
    }

    @Override
    protected void stop() {
        if (!level.isClientSide()) {
            for (LivingEntity target : targets) {
                AttributeInstance attribute = target.getAttribute(Attributes.MOVEMENT_SPEED);
                if (attribute != null)
                    attribute.removeModifier(MAGNIFY_PARTICLES_SLOWDOWN_ID);
            }
        }
    }
    public static Set<TagKey<Block>> MAGNET_TAGS = Set.of(
            BlockTags.SAND,
            BlockTags.SOUL_SPEED_BLOCKS,
            Tags.Blocks.GRAVELS,
            Tags.Blocks.SANDS,
            Tags.Blocks.SANDSTONE_BLOCKS,
            Tags.Blocks.SANDSTONE_SLABS,
            Tags.Blocks.SANDSTONE_STAIRS
    );
    // for manual block adding (check out both vanilla and neo-/forge tags)
    public static Set<Block> MAGNET_BLOCKS = Set.of();

    private double getSlowdownStrengthByLocation(LivingEntity target, int range) {
        int blocksCount = AddonUtil.getBlockInSqArea(target.level(),
                        target.getBlockPosBelowThatAffectsMyMovement(),
                        range,
                        state -> MAGNET_TAGS.stream().anyMatch(state::is) ||
                                MAGNET_BLOCKS.stream().anyMatch(state::is))
                        .size();
        return (5 / Math.pow(range, 3)) * Math.sqrt(blocksCount);
    }

    public boolean isEntitiesLimitReached() {
        return targets.size() >= ENTITIES_LIMIT;
    }

    /**
     * @see com.github.standobyte.jojo.powersystem.standpower.effect.UserStandEffects#getEffectsInRange
     */

    public static Stream<MagnifyParticlesEffect> getEffectsInRange(StandPower power, double range, LivingEntity user) {
        double rangeSqr = range * range;
        return power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get())
                .filter(effect -> {
                    return effect.targets.stream().anyMatch(t -> t.distanceToSqr(user) < rangeSqr);
                });
    }
}
