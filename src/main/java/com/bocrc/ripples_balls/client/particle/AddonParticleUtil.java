package com.bocrc.ripples_balls.client.particle;

import com.bocrc.ripples_balls.init.AddonParticles;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKBombParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class AddonParticleUtil {
    public static BNRWKBombParticle createBNRWKBombParticle(BNRWKBombEntity bombEntity){
        Minecraft mc = Minecraft.getInstance();
        Vec3 pos = bombEntity.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(true));
        BNRWKBombParticle particle = (BNRWKBombParticle) mc.particleEngine.createParticle(AddonParticles.BNRWK_BOMB.get(), pos.x(), pos.y()+(bombEntity.getBbHeight()*0.5F), pos.z(), 0, 0, 0);
        particle.setBombEntity(bombEntity);
        return particle;
    }
}
