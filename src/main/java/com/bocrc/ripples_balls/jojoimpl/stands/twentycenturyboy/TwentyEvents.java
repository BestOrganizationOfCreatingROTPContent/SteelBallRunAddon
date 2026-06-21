package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TwentyEvents {
    @SubscribeEvent
    public static void onLivingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        float damageAmount = event.getAmount();

        StandPower standPower = StandPower.get(target);
        if (standPower != null
                && standPower.hasPower()
                && standPower.getPowerType() == AddonStands.TWENTY_CENTURY_BOY.get()) {

            if (standPower.isSummoned()) {
                if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
                float staminaCost = damageAmount/* * 20.0f*/;
                if (standPower.consumeStamina(staminaCost)) {
                    event.setCanceled(true);
                    target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                            AddonSoundEvents.TWENTY_REDIRECT.get(), target.getSoundSource(), 0.8f, 0.95f + target.getRandom().nextFloat() * 0.1f);
                } else {
                    standPower.getPowerType().forceUnsummon(target, standPower);
                    target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.SHIELD_BREAK, target.getSoundSource(), 1.0f, 0.8f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult entityHit)) return;
        if (!(entityHit.getEntity() instanceof LivingEntity target)) return;

        StandPower standPower = StandPower.get(target);
        if (standPower == null
                || !standPower.hasPower()
                || standPower.getPowerType() != AddonStands.TWENTY_CENTURY_BOY.get()
                || !standPower.isSummoned()) {
            return;
        }

        event.setCanceled(true);

        if (!target.level().isClientSide()) {
            Projectile projectile = event.getProjectile();
            Vec3 away = projectile.position().subtract(target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
            if (away.lengthSqr() < 1.0E-4) {
                away = projectile.getDeltaMovement().reverse();
            }
            double speed = Math.max(0.3, projectile.getDeltaMovement().length() * 0.5);
            Vec3 deflected = away.normalize().add(0.0, -0.6, 0.0).normalize().scale(speed);
            projectile.setDeltaMovement(deflected);
            projectile.hasImpulse = true;
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                    AddonSoundEvents.TWENTY_REDIRECT_PROJECTILE.get(), target.getSoundSource(), 0.8f, 1.0f + target.getRandom().nextFloat() * 0.1f);
        }
    }
}