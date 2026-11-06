package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonCustomEffects;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.IllusionEntity;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffect;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectsClass;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectsMap;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AirLensCustomEffect extends EntityCustomEffect {

    public Vec3 center;

    public List<IllusionEntity> illusions = new ArrayList<>();


    public AirLensCustomEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        removeOnUserLogout = false;
    }

    public AirLensCustomEffect() {
        super(AddonCustomEffects.AIR_LENS.get());
    }

    public void setCenter(Vec3 center) {
        this.center = center;
    }

    @Override
    protected void start() {
        if (entity instanceof Mob mob) mob.setTarget(null);
    }

    @Override
    protected void tick() {
        level.getEntitiesOfClass(LivingEntity.class, this.entity.getBoundingBox().inflate(32),
                target -> !(target instanceof IllusionEntity)).forEach(entity1 -> {
            if (entity1.getData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID).toString().equals("681a5650-b715-4b39-b1b5-86b399dbba69")) {
                IllusionEntity illusion = new IllusionEntity(entity1, level);
                illusion.moveTo(entity1.position());
                level.addFreshEntity(illusion);
                illusions.add(illusion);
            }
        });
        tickCount ++;
        if (tickCount >= 20) {
            remove();
        }
    }

    @Override
    protected void stop() {
        illusions.forEach(illusion -> {
            illusion.remove(Entity.RemovalReason.DISCARDED);
        });
    }

    public static boolean hasAirLensEffect(LivingEntity entity) {
        return getActualAirLensEffect(entity, false) != null;
    }

    @Nullable
    public static AirLensCustomEffect getActualAirLensEffect(LivingEntity entity, boolean createIfAbsent) {
        // closed beta: getCustomEffects was renamed to EntityCustomEffectsClass.getCustomNonStandEffects(entity, createIfAbsent)
        // FIXME this line is what crashes addon on the closed beta (NoSuchMethodError)
        EntityCustomEffectsMap<EntityCustomEffect> effects = EntityCustomEffectsClass.getCustomEffects(entity, createIfAbsent);
        if (effects != null) {
            Optional<AirLensCustomEffect> existing = effects.getEffects().stream()
                    .filter(effect -> effect.is(AddonCustomEffects.AIR_LENS))
                    .map(effect -> (AirLensCustomEffect) effect)
                    .findAny();
            if (existing.isPresent()) {
                existing.get().setEntity(entity);
                return existing.get();
            }

            if (createIfAbsent) {
                AirLensCustomEffect newEffect = new AirLensCustomEffect();
                newEffect.setEntity(entity);
                effects.addEffect(newEffect);
                return newEffect;
            }
        }

        return null;
    }
}
