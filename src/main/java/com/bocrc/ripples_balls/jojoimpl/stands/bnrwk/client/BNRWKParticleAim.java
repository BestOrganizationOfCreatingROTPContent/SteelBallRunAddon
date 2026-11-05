package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client;

import com.bocrc.ripples_balls.mixin.client.accessor.ParticleAccessor;
import com.bocrc.ripples_balls.mixin.client.accessor.ParticleEngineAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ExplodeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Queue;

public class BNRWKParticleAim {
    private static Vec3 aimedPos;
    private static Vec3 aimedSpeed;

    public static void writeAimedParticle(FriendlyByteBuf buf, LivingEntity user) {
        if (Minecraft.getInstance().isSameThread()) findAimedParticle(user);

        buf.writeBoolean(aimedPos != null);
        if (aimedPos == null) return;
        buf.writeDouble(aimedPos.x);
        buf.writeDouble(aimedPos.y);
        buf.writeDouble(aimedPos.z);
        buf.writeDouble(aimedSpeed.x);
        buf.writeDouble(aimedSpeed.y);
        buf.writeDouble(aimedSpeed.z);
    }

    private static void findAimedParticle(LivingEntity user) {
        Vec3 eye = user.getEyePosition();
        Vec3 look = user.getLookAngle();
        aimedPos = null;
        double aimedDist = Double.MAX_VALUE;

        for (Queue<Particle> particles : ((ParticleEngineAccessor) Minecraft.getInstance().particleEngine).ripples_balls$particles().values()) {
            for (Particle particle : particles) {
                if (particle instanceof BNRWKBombParticle || particle instanceof ExplodeParticle) continue;
                ParticleAccessor accessor = (ParticleAccessor) particle;
                Vec3 pos = new Vec3(accessor.ripples_balls$x(), accessor.ripples_balls$y(), accessor.ripples_balls$z());
                Vec3 toParticle = pos.subtract(eye);
                double dist = toParticle.dot(look);
                if (dist < 1 || dist > 16 || dist >= aimedDist) continue;
                if (toParticle.subtract(look.scale(dist)).lengthSqr() > 1) continue;
                if (user.level().clip(new ClipContext(eye, pos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user)).getType() != HitResult.Type.MISS)
                    continue;
                aimedPos = pos;
                aimedSpeed = new Vec3(accessor.ripples_balls$xd(), accessor.ripples_balls$yd(), accessor.ripples_balls$zd());
                aimedDist = dist;
            }
        }
    }
}