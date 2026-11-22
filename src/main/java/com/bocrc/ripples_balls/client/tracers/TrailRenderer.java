package com.bocrc.ripples_balls.client.tracers;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.ProjectileWithTracer;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.List;

import static net.minecraft.client.renderer.RenderStateShard.*;

public class TrailRenderer {

    public TrailRenderer(){}



    public static void renderTrail(Projectile projectile,
                                   PoseStack poseStack,
                                   int packedLight,
                                   float partialTicks,
                                   int color,
                                   float alpha,
                                   float projectileSize,
                                   MultiBufferSource bufferSource)
    {
        if (!(projectile instanceof ProjectileWithTracer projectileWithTracer)) return;
        List<Vec3> points = projectileWithTracer.getTrailPoints();
        float trailLength = projectileWithTracer.trailLength();
        points.addFirst(projectile.getPosition(partialTicks));
        renderTrail(points,
                trailLength,
                poseStack,
                packedLight,
                partialTicks,
                color,
                alpha,
                projectileSize,
                bufferSource.getBuffer(PROJECTILE_TRAILS));
    }

    public static void renderTrail(List<Vec3> points,
                                   float trailLength,
                                   PoseStack poseStack,
                                   int packedLight,
                                   float partialTicks,
                                   int color,
                                   float alpha,
                                   float entitySize,
                                   VertexConsumer consumer)
    {
        if (points.size() >= trailLength && !Minecraft.getInstance().isPaused() && !Minecraft.getInstance().level.tickRateManager().isFrozen()) {
            points.removeLast();
        }
        if (points.size() < 2) return;

        Vec3 entityPos = points.getFirst();

        Vec3[] leftUp = new Vec3[points.size()];
        Vec3[] rightUp = new Vec3[points.size()];
        Vec3[] leftDown = new Vec3[points.size()];
        Vec3[] rightDown = new Vec3[points.size()];

        for (int i = 0; i < points.size(); i++) {

            Vec3 entityMovement;

            if (i < points.size() - 1) entityMovement = points.get(i).vectorTo(points.get(i + 1)).normalize();
            else entityMovement = points.get(i - 1).vectorTo(points.get(i)).normalize();

            Vec3 p = points.get(i).subtract(entityPos);

            float t = ((float) i + partialTicks);
            float w = Mth.lerp(t, entitySize, entitySize);

            float yRotation = (float) Math.atan2(entityMovement.x, entityMovement.z);
            float xRotation = (float) Math.atan(entityMovement.y);

            Vec3 offset1 = new Vec3(0.5f, 0.5f, 0).xRot(xRotation).yRot(yRotation).scale(w);
            Vec3 offset2 = new Vec3(0.5f, -0.5f, 0).xRot(xRotation).yRot(yRotation).scale(w);

            leftUp[i] = p.add(offset1);
            rightUp[i] = p.add(offset2);
            leftDown[i] = p.subtract(offset2);
            rightDown[i] = p.subtract(offset1);
        }
        for (int i = 0; i < points.size() - 1; i++) {
            Vec3 va = leftUp[i];
            Vec3 va1 = leftUp[i + 1];
            Vec3 vb = rightUp[i];
            Vec3 vb1 = rightUp[i + 1];
            Vec3 vc = rightDown[i];
            Vec3 vc1 = rightDown[i + 1];
            Vec3 vd = leftDown[i];
            Vec3 vd1 = leftDown[i + 1];

            float t1 = ((float) i + partialTicks) / (trailLength+1);
            float t2 = ((float) (i + 1) + partialTicks) / (trailLength+1);

            float a1 = Mth.lerp(t1, alpha, 0);
            float a2 = Mth.lerp(t2, alpha, 0);

            Vector4f color1 = new Vector4f(FastColor.ARGB32.red(color)/ 255F, FastColor.ARGB32.green(color)/ 255F, FastColor.ARGB32.blue(color)/ 255F, a1);
            Vector4f color2 = new Vector4f(FastColor.ARGB32.red(color)/ 255F, FastColor.ARGB32.green(color)/ 255F, FastColor.ARGB32.blue(color)/ 255F, a2);



            vertex(poseStack, consumer, packedLight, (float) va.x, (float) va.y, (float) va.z, color1,   0, 0);
            vertex(poseStack, consumer, packedLight, (float) va1.x, (float) va1.y, (float) va1.z, color2, 0, 1);
            vertex(poseStack, consumer, packedLight, (float) vb1.x, (float) vb1.y, (float) vb1.z, color2, 1, 0);
            vertex(poseStack, consumer, packedLight, (float) vb.x, (float) vb.y, (float) vb.z, color1,   1, 1);

            vertex(poseStack, consumer, packedLight, (float) va.x, (float) va.y, (float) va.z, color1,   0, 0);
            vertex(poseStack, consumer, packedLight, (float) va1.x, (float) va1.y, (float) va1.z, color2, 0, 1);
            vertex(poseStack, consumer, packedLight, (float) vd1.x, (float) vd1.y, (float) vd1.z, color2, 1, 0);
            vertex(poseStack, consumer, packedLight, (float) vd.x, (float) vd.y, (float) vd.z, color1,   1, 1);

            vertex(poseStack, consumer, packedLight, (float) vd.x, (float) vd.y, (float) vd.z, color1,   0, 0);
            vertex(poseStack, consumer, packedLight, (float) vd1.x, (float) vd1.y, (float) vd1.z, color2, 0, 1);
            vertex(poseStack, consumer, packedLight, (float) vc1.x, (float) vc1.y, (float) vc1.z, color2, 1, 0);
            vertex(poseStack, consumer, packedLight, (float) vc.x, (float) vc.y, (float) vc.z, color1,   1, 1);

            vertex(poseStack, consumer, packedLight, (float) vb.x, (float) vb.y, (float) vb.z, color1,   0, 0);
            vertex(poseStack, consumer, packedLight, (float) vb1.x, (float) vb1.y, (float) vb1.z, color2, 0, 1);
            vertex(poseStack, consumer, packedLight, (float) vc1.x, (float) vc1.y, (float) vc1.z, color2, 1, 0);
            vertex(poseStack, consumer, packedLight, (float) vc.x, (float) vc.y, (float) vc.z, color1,   1, 1);
        }
    }

    private static void vertex(PoseStack poseStack, VertexConsumer consumer, int packedLight, float x, float y, float z, Vector4f color, float u, float v) {
        Matrix4f matrix4f = poseStack.last().pose();
        consumer.addVertex(matrix4f, x, y, z).setColor(color.x, color.y, color.z, color.w).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(poseStack.last(), 0, 0, 1);
    }

    public static final RenderType PROJECTILE_TRAILS = RenderType.create(
            "sbr_projectile_trails",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1536,
            true,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(
                            ResourceLocation.withDefaultNamespace("textures/misc/white.png"),
                            false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    //.setDepthTestState(NO_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(true)
    );
}
