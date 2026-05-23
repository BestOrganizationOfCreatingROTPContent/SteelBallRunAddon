package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ChocolateDiscoStandEffect;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ChocolateDiscoGridRenderer {
    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        StandPower standPower = StandPower.get(mc.player);
        if (standPower == null || !standPower.hasPower()) return;

        Optional<ChocolateDiscoStandEffect> effectOpt = standPower.userStandEffects
                .getEffectOfType(AddonStandEffects.CHOCOLATE_DISCO.get());
        if (effectOpt.isEmpty()) return;

        ChocolateDiscoStandEffect effect = effectOpt.get();
        Vec3 gridOrigin = effect.getGridOrigin();
        if (gridOrigin == null) return;
        // todo: aaaaa render meee!!!!
    }

    private static void drawLine(PoseStack.Pose pose, VertexConsumer consumer,
                                 double x1, double y1, double z1,
                                 double x2, double y2, double z2,
                                 float r, float g, float b, float a) {
        Matrix4f matrix = pose.pose();
        Vector3f normal = new Vector3f((float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1));
        if (normal.lengthSquared() > 0f) normal.normalize();
        pose.normal().transform(normal);

        consumer.addVertex(matrix, (float) x1, (float) y1, (float) z1)
                .setColor(r, g, b, a)
                .setNormal(normal.x, normal.y, normal.z);
        consumer.addVertex(matrix, (float) x2, (float) y2, (float) z2)
                .setColor(r, g, b, a)
                .setNormal(normal.x, normal.y, normal.z);
    }
}