package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.VoidEntity;
import com.github.standobyte.jojo.client.standskin.TextureFromStandSkin;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

public class VoidEntityRenderer extends EntityRenderer<VoidEntity> {
    private final TextureFromStandSkin texture = new TextureFromStandSkin(RipplesAddon.resLoc("textures/entity/void_hole.png"), true);

    public VoidEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        texture.defaultSkinId = AddonStands.TUSK.getId();
    }

    @Override
    public ResourceLocation getTextureLocation(VoidEntity entity) {
        return texture.getTextureLocation(entity);
    }

    @Override
    public void render(VoidEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.isInvisible() && entity.isInvisibleTo(Minecraft.getInstance().player)) return;

        Vec3 entityPos = entity.getPosition(partialTick);
        Vec3 cameraPos = entityRenderDispatcher.camera.getPosition();
        float closeTime = entity.isClosing()? entity.closeTicks + partialTick: -1;
        float holeOpen = closeTime < 0? 1: Mth.clamp(1 - (closeTime - (entity.traveled > 0? 14: 0)) / 6, 0, 1);
        float radius = .28F * holeOpen;
        VertexConsumer vertexBuilder = buffer.getBuffer(RenderType.entityShadow(getTextureLocation(entity)));

        for (VoidEntity.VoidPixel pixel : entity.voidPixels.values()) {
            float open = closeTime < 0? 1: Mth.clamp(1 - (closeTime - (float) (entity.traveled > 0? pixel.dist() / entity.traveled * 14: 0)) / 6, 0, 1);
            double width = .19 * open;
            Vec3 normal = Vec3.atLowerCornerOf(Direction.from3DDataValue(pixel.face()).getNormal());
            Vec3 offset = pixel.pos().subtract(entityPos);
            double cameraHeight = cameraPos.subtract(pixel.pos()).dot(normal);
            if (cameraHeight <= 0 || Math.abs(pixel.fromMiddle()) > width
                    || pixel.face() == entity.getFace() && offset.subtract(normal.scale(offset.dot(normal))).length() < radius) continue;

            double tilto = pixel.pos().subtract(cameraPos).add(normal.scale(cameraHeight)).dot(pixel.side()) / cameraHeight;
            double howDeep = Math.abs(tilto) < .0001? 99: (width - pixel.fromMiddle() * Math.signum(tilto)) / Math.abs(tilto);
            renderPixel(offset, pixel.face(), wallAlpha(howDeep) * open, poseStack, vertexBuilder);
        }

        if (radius <= 0) return;

        if (entity.getFace() == -1) {
            poseStack.pushPose();
            poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            renderQuad(poseStack.last(), vertexBuilder, radius * 2, 0, 1, 0, 1, holeOpen);
            poseStack.popPose();
        } else {
            Vec3 normal = Vec3.atLowerCornerOf(Direction.from3DDataValue(entity.getFace()).getNormal());
            double cameraHeight = cameraPos.subtract(entityPos).dot(normal);
            if (cameraHeight <= 0) return;

            Vec3 tilt = entityPos.subtract(cameraPos).add(normal.scale(cameraHeight)).scale(1 / cameraHeight);
            AABB box = new AABB(entityPos, entityPos).inflate(.3 * (1 - Math.abs(normal.x)), .3 * (1 - Math.abs(normal.y)), .3 * (1 - Math.abs(normal.z)));
            for (int x = Mth.floor(box.minX * 16); x <= Mth.floor(box.maxX * 16); x++) {
                for (int y = Mth.floor(box.minY * 16); y <= Mth.floor(box.maxY * 16); y++) {
                    for (int z = Mth.floor(box.minZ * 16); z <= Mth.floor(box.maxZ * 16); z++) {
                        Vec3 cell = new Vec3((x + .5) / 16, (y + .5) / 16, (z + .5) / 16);
                        cell = cell.subtract(normal.scale(cell.subtract(entityPos).dot(normal)));
                        if (cell.distanceTo(entityPos) > radius) continue;

                        Vec3 start = cell.add(normal.scale(.5));
                        BlockHitResult hit = HitResultUtil.clipBlocks(new ClipContext(start, start.subtract(normal), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity), entity.level());
                        if (hit.getType() != HitResult.Type.BLOCK || hit.isInside() || hit.getDirection().get3DDataValue() != entity.getFace()) continue;

                        double ahead = tilt.length() > .0001? cell.subtract(entityPos).dot(tilt.normalize()): 0;
                        double howDeep = tilt.length() > .0001? (-ahead + Math.sqrt(ahead * ahead - cell.distanceToSqr(entityPos) + radius * radius)) / tilt.length(): 99;
                        renderPixel(hit.getLocation().add(normal.scale(.002)).subtract(entityPos), entity.getFace(), wallAlpha(howDeep) * holeOpen, poseStack, vertexBuilder);
                    }
                }
            }
        }
    }

    private static float wallAlpha(double howDeep) {
        return howDeep < .02? .55F
                : howDeep < .045? .72F
                : howDeep < .075? .88F
                : 1F;
    }

    private static void renderPixel(Vec3 offset, int face, float alpha, PoseStack poseStack, VertexConsumer vertexBuilder) {
        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y, offset.z);
        poseStack.mulPose(Direction.from3DDataValue(face).getRotation());
        renderQuad(poseStack.last(), vertexBuilder, 1 / 32F, .5F, .5F, .5F, .5F, alpha);
        poseStack.popPose();
    }

    private static void renderQuad(PoseStack.Pose pose, VertexConsumer vertexBuilder, float halfSize, float u0, float u1, float v0, float v1, float alpha) {
        vertex(pose, vertexBuilder, -halfSize, -halfSize, u0, v0, alpha);
        vertex(pose, vertexBuilder, -halfSize, halfSize, u0, v1, alpha);
        vertex(pose, vertexBuilder, halfSize, halfSize, u1, v1, alpha);
        vertex(pose, vertexBuilder, halfSize, -halfSize, u1, v0, alpha);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer vertexBuilder, float offsetX, float offsetZ, float texU, float texV, float alpha) {
        vertexBuilder
                .addVertex(pose, offsetX, 0, offsetZ)
                .setColor(1F, 1F, 1F, alpha)
                .setUv(texU, texV)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(ClientUtil.MAX_LIGHT)
                .setNormal(pose, 0, 1, 0);
    }
}
