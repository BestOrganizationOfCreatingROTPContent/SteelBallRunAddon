package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class WardenSource extends MinionSource {
    @Override
    public void tick(ScaryMonstersMinion minion) {
        ServerLevel level = (ServerLevel) minion.level();
        if (minion.sonicBoomCooldown > 0) minion.sonicBoomCooldown--;

        LivingEntity target = minion.getTarget();
        if (target != null) {
            if (isLoud(target)) {
                minion.quietTicks = 0;
            } else {
                minion.quietTicks++;
            }
            if (minion.quietTicks > 40) {
                minion.heardTarget = target;
                minion.setTarget(null);
                minion.quietTicks = 0;
                minion.playSound(SoundEvents.WARDEN_SNIFF, 1, 1);
                return;
            }

            if (minion.sonicBoomCooldown == 0 && minion.distanceToSqr(target) > 5 * 5 && minion.distanceToSqr(target) < 15 * 15) {
                minion.sonicBoomCooldown = 100;
                Vec3 vec3 = minion.getEyePosition();
                Vec3 vec31 = target.getEyePosition().subtract(vec3);
                Vec3 vec32 = vec31.normalize();
                for (int i = 1; i < Mth.floor(vec31.length()) + 7; i++) {
                    Vec3 vec33 = vec3.add(vec32.scale(i));
                    level.sendParticles(ParticleTypes.SONIC_BOOM, vec33.x, vec33.y, vec33.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
                minion.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.0F, 1.0F);
                if (target.hurt(level.damageSources().sonicBoom(minion), 10.0F)) {
                    double d1 = 0.5 * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                    double d0 = 2.5 * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                    target.push(vec32.x() * d0, vec32.y() * d1, vec32.z() * d0);
                }
            }
            return;
        }

        if (minion.heardTarget != null && minion.tickCount % 60 == 0) {
            minion.playSound(SoundEvents.WARDEN_SNIFF, 1, 1);
            if (!minion.heardTarget.isAlive() || minion.distanceToSqr(minion.heardTarget) > 24 * 24) {
                minion.heardTarget = null;
            } else if (minion.distanceToSqr(minion.heardTarget) < 8 * 8) {
                minion.setTarget(minion.heardTarget);
                minion.heardTarget = null;
                return;
            }
        }

        if (minion.tickCount % 10 == 0 && (minion.getOwner() == null || minion.distanceToSqr(minion.getOwner()) < 8 * 8)) {
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, minion.getBoundingBox().inflate(16), e -> e != minion && e.isAlive() && !minion.isAlliedTo(e)
                    && (e instanceof Enemy || e instanceof Player) && isLoud(e))) {
                if (minion.busyLookAt != living) {
                    minion.playSound(SoundEvents.WARDEN_LISTENING, 1, 1);
                }
                minion.busyLookAt = living;
                minion.busyTicks = 12;
                break;
            }
        }
    }

    public static boolean isLoud(LivingEntity entity) {
        return !entity.isSteppingCarefully() && entity.position().distanceToSqr(entity.xo, entity.yo, entity.zo) > 0.0001
                || entity.swinging || entity.hurtTime > 0 || entity.isUsingItem();
    }

}
