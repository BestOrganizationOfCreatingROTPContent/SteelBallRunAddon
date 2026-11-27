package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.particles;

import com.github.standobyte.jojo.util.objects_java.Lerp;
import com.github.standobyte.jojoimpl.stands.starplatinum.client.AirStreamParticle;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class IronSandParticle extends TextureSheetParticle {

    private int UVoffsetMultiplier = 1;
    private int UVmultiplier = 1;

    private boolean visible = true;
    private boolean removable = true;

    protected IronSandParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    public IronSandParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, 0, 0, 0);
    }

    protected void randomizeSand() {
        this.UVoffsetMultiplier = this.random.nextIntBetweenInclusive(1, 15);
        this.UVmultiplier = this.random.nextIntBetweenInclusive(1, 2);
    }

    @Override
    public void move(double x, double y, double z) {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        super.move(x, y, z);
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public void remove() {
        if (removable) super.remove();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (visible) super.render(buffer, camera, partialTick);
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public void setRemovable(boolean removable) {
        this.removable = removable;
    }

    @Override
    protected float getU0() {
        return super.getU0() + (9.765625E-4f) * UVoffsetMultiplier;
    }

    @Override
    protected float getV0() {
        return super.getV0() + (0.001953125f) * UVoffsetMultiplier;
    }

    @Override
    protected float getU1() {
        return getU0() + (9.765625E-4f) * UVmultiplier;
    }

    @Override
    protected float getV1() {
        return getV0() + (0.001953125f) * UVmultiplier;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_LIT;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet sprite) {
            this.spriteSet = sprite;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            IronSandParticle particle = new IronSandParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.xd = xSpeed;
            particle.yd = ySpeed;
            particle.zd = zSpeed;

            particle.pickSprite(this.spriteSet);
            particle.randomizeSand();
            particle.setLifetime(16);
            particle.scale(0.125f * particle.UVmultiplier);
            particle.hasPhysics = false;
            return particle;
        }
    }
}
