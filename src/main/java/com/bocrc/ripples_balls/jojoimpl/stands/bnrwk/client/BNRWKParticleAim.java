package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import com.bocrc.ripples_balls.mixin.client.accessor.ParticleAccessor;
import com.bocrc.ripples_balls.mixin.client.accessor.ParticleEngineAccessor;
import com.bocrc.ripples_balls.network.toServer.BNRWKParticleAimPacket;
import com.bocrc.ripples_balls.network.toServer.BNRWKParticleBombMovePacket;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ExplodeParticle;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

@EventBusSubscriber(value = Dist.CLIENT)
public class BNRWKParticleAim {
    private static Particle aimedParticle;
    private static Vec3 aimedPos;
    private static Vec3 aimedSpeed;
    private static Boolean sentAimed = null;

    private static Particle pendingParticle;
    private static Vec3 pendingPos;
    private static int pendingTicks;

    public static Map<BNRWKBombEntity, Particle> bombsOnParticles = new HashMap<>();

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().player == null) {
            aimedParticle = null;
            aimedPos = null;
            sentAimed = null;
            pendingParticle = null;
            bombsOnParticles.clear();
            return;
        }

        if (StandPower.get(Minecraft.getInstance().player) != null && StandPower.get(Minecraft.getInstance().player).isSummoned()
                && StandPower.get(Minecraft.getInstance().player).getPowerType() == AddonStands.BNRWK.get()) {
            findAimedParticle(Minecraft.getInstance().player);
        } else {
            aimedParticle = null;
            aimedPos = null;
        }

        if (sentAimed == null || sentAimed != (aimedPos != null)) {
            PacketDistributor.sendToServer(new BNRWKParticleAimPacket(aimedPos != null));
            sentAimed = aimedPos != null;
        }

        if (pendingParticle != null) {
            pendingTicks--;
            if (pendingTicks <= 0) {
                pendingParticle = null;
            }
        }

        for (BNRWKBombEntity bomb : new ArrayList<>(bombsOnParticles.keySet())) {
            Particle particle = bombsOnParticles.get(bomb);
            if (bomb.isRemoved() || !particle.isAlive()) {
                bombsOnParticles.remove(bomb);
                continue;
            }
            Vec3 pos = new Vec3(((ParticleAccessor) particle).ripples_balls$x(), ((ParticleAccessor) particle).ripples_balls$y(), ((ParticleAccessor) particle).ripples_balls$z());
            Vec3 speed = new Vec3(((ParticleAccessor) particle).ripples_balls$xd(), ((ParticleAccessor) particle).ripples_balls$yd(), ((ParticleAccessor) particle).ripples_balls$zd());
            bomb.followParticle(pos, speed);
            PacketDistributor.sendToServer(new BNRWKParticleBombMovePacket(bomb.getId(), pos, speed));
        }
    }


    public static void cl_onBombSpawned(BNRWKBombEntity bomb) {
        if (pendingParticle != null && bomb.position().distanceToSqr(pendingPos) <= 0.01) {
            bombsOnParticles.put(bomb, pendingParticle);
            pendingParticle = null;
        }
    }

    public static boolean isAiming(LivingEntity user) {
        return user == Minecraft.getInstance().player && aimedPos != null;
    }

    public static void writeAimedParticle(FriendlyByteBuf buf, LivingEntity user) {
        if (Minecraft.getInstance().isSameThread()) {
            findAimedParticle(user);
            pendingParticle = aimedParticle;
            pendingPos = aimedPos;
            pendingTicks = 40;
        }

        if (aimedPos != null) {
            buf.writeBoolean(true);
            buf.writeDouble(aimedPos.x);
            buf.writeDouble(aimedPos.y);
            buf.writeDouble(aimedPos.z);
            buf.writeDouble(aimedSpeed.x);
            buf.writeDouble(aimedSpeed.y);
            buf.writeDouble(aimedSpeed.z);
        } else {
            buf.writeBoolean(false);
        }
    }


    private static void findAimedParticle(LivingEntity user) {
        aimedParticle = null;
        aimedPos = null;
        if (StandPower.get(user) == null || StandPower.get(user).getSummonedStandEntity() == null) return;

        Vec3 rayEnd = user.getEyePosition().add(user.getLookAngle().scale(StandPower.get(user).getSummonedStandEntity().getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE)));
        double d0 = Double.MAX_VALUE;

        for (Queue<Particle> particles : ((ParticleEngineAccessor) Minecraft.getInstance().particleEngine).ripples_balls$particles().values()) {
            for (Particle particle : particles) {
                if (particle instanceof BNRWKBombParticle || particle instanceof ExplodeParticle || particle instanceof HugeExplosionParticle
                        || particle.getClass().getName().startsWith("com.github.standobyte.") || bombsOnParticles.containsValue(particle)) continue;
                Vec3 hit = particle.getBoundingBox().clip(user.getEyePosition(), rayEnd).orElse(null);
                if (hit != null && hit.distanceTo(user.getEyePosition()) >= 1 && hit.distanceTo(user.getEyePosition()) < d0
                        && user.level().clip(new ClipContext(user.getEyePosition(), hit, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user)).getType() == HitResult.Type.MISS) {
                    aimedParticle = particle;
                    aimedPos = new Vec3(((ParticleAccessor) particle).ripples_balls$x(), ((ParticleAccessor) particle).ripples_balls$y(), ((ParticleAccessor) particle).ripples_balls$z());
                    aimedSpeed = new Vec3(((ParticleAccessor) particle).ripples_balls$xd(), ((ParticleAccessor) particle).ripples_balls$yd(), ((ParticleAccessor) particle).ripples_balls$zd());
                    d0 = hit.distanceTo(user.getEyePosition());
                }
            }
        }
    }
}
