package com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class WiredRenderUtil {
    public static Vec3 mouthPos(LivingEntity entity, float partialTick) {
        Vec3 look = entity.getViewVector(partialTick);
        float yaw = Mth.lerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
        Vec3 right = Vec3.directionFromRotation(0, yaw - 90);
        return entity.getEyePosition(partialTick)
                .add(look.scale(0.12))
                .add(right.scale(0.02))
                .add(0, -0.11, 0);
    }

    public static void cable(PoseStack poseStack, VertexConsumer consumer, Vec3 from, Vec3 to, int color, float sag, int segments) {
        Vec3 bend = to.subtract(from).cross(new Vec3(0, 1, 0));
        if (bend.length() < 0.01) bend = new Vec3(1, 0, 0);
        bend = bend.normalize();

        Vec3 prev = from;
        for (int i = 1; i <= segments; i++) {
            float progress = i / (float) segments;
            double sway = Math.sin(progress * Math.PI) * sag;
            Vec3 point = from.lerp(to, progress).add(0, -sway, 0).add(bend.scale(sway * 0.3));
            line(poseStack, consumer, prev, point, color);
            prev = point;
        }
    }

    public static void cross(PoseStack poseStack, VertexConsumer consumer, Vec3 center, float radius, int color) {
        line(poseStack, consumer, center.add(-radius, 0, 0), center.add(radius, 0, 0), color);
        line(poseStack, consumer, center.add(0, 0, -radius), center.add(0, 0, radius), color);
    }

    public static void line(PoseStack poseStack, VertexConsumer consumer, Vec3 from, Vec3 to, int color) {
        PoseStack.Pose pose = poseStack.last();
        Vec3 dir = to.subtract(from).normalize();

        consumer.addVertex(pose.pose(), (float) from.x, (float) from.y, (float) from.z).setColor(color).setNormal(pose, (float) dir.x, (float) dir.y, (float) dir.z);
        consumer.addVertex(pose.pose(), (float) to.x, (float) to.y, (float) to.z).setColor(color).setNormal(pose, (float) dir.x, (float) dir.y, (float) dir.z);
    }
}
