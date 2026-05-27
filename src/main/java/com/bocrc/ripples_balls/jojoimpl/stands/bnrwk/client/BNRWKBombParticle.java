package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client;

import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;

public class BNRWKBombParticle extends TextureSheetParticle {

    private BNRWKBombEntity bombEntity;

    protected BNRWKBombParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, BNRWKBombEntity bombEntity) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        lifetime = 0;
        quadSize = 0.15f;
        hasPhysics = false;
        setBombEntity(bombEntity);
    }


    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_LIT;
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        if (!ClientGlobals.canSeeStands) return;
        if (bombEntity != null){
            Vec3 pos = bombEntity.getPosition(partialTicks);
            x = pos.x();
            y = pos.y();
            z = pos.z();
        }
        super.render(buffer, renderInfo, partialTicks);
    }
    @Override
    public void tick() {
        if (bombEntity == null || bombEntity.isRemoved()){
            remove();
            return;
        }
        xo = bombEntity.xo;
        yo = bombEntity.yo;
        zo = bombEntity.zo;
        lifetime = bombEntity.getTicksBeforeExplosion();
        if (lifetime <= 0) {
            remove();
        }
    }

    public void setBombEntity(BNRWKBombEntity bombEntity) {
        if (bombEntity != null){
            this.bombEntity = bombEntity;
            this.age = bombEntity.getTicksBeforeExplosion();
        }
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet sprite) {
            this.spriteSet = sprite;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            BNRWKBombParticle particle = new BNRWKBombParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, null);
            particle.pickSprite(spriteSet);
            return particle;
        }
    }
}
