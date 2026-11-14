package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects;

import com.bocrc.ripples_balls.init.power.AddonCustomEffects;
import com.bocrc.ripples_balls.mixin.ProjectileOnEntityHitAccessor;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffect;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectsClass;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectsMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;

@EventBusSubscriber
public class AttackRedirectCustomEffect extends EntityCustomEffect {
    public AttackRedirectCustomEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        removeOnUserLogout = false;
    }

    public AttackRedirectCustomEffect() {
        super(AddonCustomEffects.REDIRECT_ATTACK.get());
        removeOnUserLogout = false;
    }

    @Override
    protected void start() {

    }

    @Override
    protected void tick() {
        if (tickCount > 40){
            remove();
        }
    }

    @Override
    protected void stop() {

    }

    @SubscribeEvent
    public static void redirectDamage(LivingDamageEvent.Pre event) {
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity livingAttacker){
            if (event.getEntity() == livingAttacker) return;
            if (getActualAttackRedirectEffect(livingAttacker, false) != null) {
                livingAttacker.hurt(event.getSource(), event.getOriginalDamage());
                if (event.getEntity() != livingAttacker) event.setNewDamage(0);
            }
        }
    }

    @SubscribeEvent
    public static void redirectProjectile(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Projectile projectile && projectile.getOwner() != null && projectile.getOwner() instanceof LivingEntity livingOwner) {
            if (getActualAttackRedirectEffect(livingOwner, false) != null) {
            EntityHitResult hitResult = new EntityHitResult(projectile.getOwner());
            ((ProjectileOnEntityHitAccessor) projectile).invokeOnHitEntity(hitResult);
            projectile.addDeltaMovement(new Vec3(-projectile.getDeltaMovement().x(), 0, -projectile.getDeltaMovement().z()));
            }
        }
    }

    @Nullable
    public static AttackRedirectCustomEffect getActualAttackRedirectEffect(LivingEntity entity, boolean createIfAbsent) {
        // closed beta: getCustomEffects was renamed to EntityCustomEffectsClass.getCustomNonStandEffects(entity, createIfAbsent)
        // FIXME this line is what crashes addon on the closed beta (NoSuchMethodError)
        EntityCustomEffectsMap<EntityCustomEffect> effects = EntityCustomEffectsClass.getCustomEffects(entity, createIfAbsent);
        if (effects != null) {
            Optional<AttackRedirectCustomEffect> existing = effects.getEffects().stream()
                    .filter(effect -> effect.is(AddonCustomEffects.REDIRECT_ATTACK))
                    .map(effect -> (AttackRedirectCustomEffect) effect)
                    .findAny();
            if (existing.isPresent()) return existing.get();

            if (createIfAbsent) {
                AttackRedirectCustomEffect newEffect = new AttackRedirectCustomEffect();
                effects.addEffect(newEffect);
                return newEffect;
            }
        }

        return null;
    }

}
