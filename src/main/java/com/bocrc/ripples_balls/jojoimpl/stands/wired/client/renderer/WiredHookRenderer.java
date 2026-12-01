package com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class WiredHookRenderer extends SimpleEntityRenderer<WiredHookEntity, SimpleEntityModel<WiredHookEntity>> {
    private static final ResourceLocation ROPE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public WiredHookRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0F;
        initResourceModel(RipplesAddon.resLoc("wired_hook"), SimpleEntityModel::new, false);
        initTexture(RipplesAddon.resLoc("textures/entity/wired_hook.png"), false);
    }

    public static void renderRope(PoseStack poseStack, MultiBufferSource buffer, Vec3 from, Vec3 to, float sag, int light, float width) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(ROPE_TEXTURE));
        Vec3 dir = to.subtract(from);
        double totalLength = dir.length();
        if (totalLength < 0.0001) return;

        Vec3 side = dir.cross(new Vec3(0.01, 1.0, 0.0)).normalize().scale(width * 0.5);
        Vec3 up = side.cross(dir).normalize().scale(width * 0.5);
        Vec3 upNormal = up.normalize();
        Vec3 sideNormal = side.normalize();
        PoseStack.Pose pose = poseStack.last();

        int segments = (int) (totalLength * 10.0) + 1;
        Vec3 startPos = from;
        for (int i = 1; i <= segments; i++) {
            float progress = (float) i / segments;
            Vec3 endPos = from.lerp(to, progress).add(0.0, -4.0 * sag * progress * (1.0 - progress), 0.0);
            int color = (i & 1) == 1? 0xFFB9C1C9: 0xFF5F676F;

            consumer.addVertex(pose, (float) (startPos.x - side.x), (float) (startPos.y - side.y), (float) (startPos.z - side.z)).setColor(color).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) upNormal.x, (float) upNormal.y, (float) upNormal.z);
            consumer.addVertex(pose, (float) (startPos.x + side.x), (float) (startPos.y + side.y), (float) (startPos.z + side.z)).setColor(color).setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) upNormal.x, (float) upNormal.y, (float) upNormal.z);
            consumer.addVertex(pose, (float) (endPos.x + side.x), (float) (endPos.y + side.y), (float) (endPos.z + side.z)).setColor(color).setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) upNormal.x, (float) upNormal.y, (float) upNormal.z);
            consumer.addVertex(pose, (float) (endPos.x - side.x), (float) (endPos.y - side.y), (float) (endPos.z - side.z)).setColor(color).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) upNormal.x, (float) upNormal.y, (float) upNormal.z);

            color = (i & 1) == 1? 0xFF5F676F: 0xFFB9C1C9;

            consumer.addVertex(pose, (float) (startPos.x - up.x), (float) (startPos.y - up.y), (float) (startPos.z - up.z)).setColor(color).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) sideNormal.x, (float) sideNormal.y, (float) sideNormal.z);
            consumer.addVertex(pose, (float) (startPos.x + up.x), (float) (startPos.y + up.y), (float) (startPos.z + up.z)).setColor(color).setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) sideNormal.x, (float) sideNormal.y, (float) sideNormal.z);
            consumer.addVertex(pose, (float) (endPos.x + up.x), (float) (endPos.y + up.y), (float) (endPos.z + up.z)).setColor(color).setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) sideNormal.x, (float) sideNormal.y, (float) sideNormal.z);
            consumer.addVertex(pose, (float) (endPos.x - up.x), (float) (endPos.y - up.y), (float) (endPos.z - up.z)).setColor(color).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) sideNormal.x, (float) sideNormal.y, (float) sideNormal.z);

            startPos = endPos;
        }
    }

    @Override
    public void render(WiredHookEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, yRotation, partialTick, poseStack, buffer, packedLight);

        Vec3 startPos = entity.hasPortalAnchor()? Vec3.atCenterOf(entity.getAnchor())
                : entity.getOwner() != null? WiredMouthLayer.getMouthPos(entity.getOwner(), partialTick)
                : null;
        if (startPos == null) return;

        Vec3 anchorOffset = startPos.subtract(entity.getPosition(partialTick));
        renderRope(poseStack, buffer, anchorOffset, new Vec3(0, entity.getBbHeight() / 2, 0).add(entity.getViewVector(partialTick).scale(1 / 16.0)), entity.isHooked()? 0F: 0.04F * (float) anchorOffset.length(), packedLight, 0.035F);
    }
}
