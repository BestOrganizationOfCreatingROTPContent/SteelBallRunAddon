package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.item.component.AchievementIconComponent;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class AchievementIconRenderer extends BlockEntityWithoutLevelRenderer {
    public AchievementIconRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        AchievementIconComponent icon = stack.get(AddonItemComponents.ACHIEVEMENT_ICON.get());
        if (icon == null) return;
        ResourceLocation texture = icon.standIcon()
                ? StandSkinsLoader.getInstance().getDefaultSkin(icon.id()).getStandIcon().file
                : icon.id().withPath(path -> "textures/" + path + ".png");

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.scale(1.2f,1.2f,1.2f);
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer vertices = buffer.getBuffer(RenderType.entityTranslucent(texture));
        vertex(vertices, pose, poseStack, -0.5f, -0.5f, 0, 1);
        vertex(vertices, pose, poseStack, 0.5f, -0.5f, 1, 1);
        vertex(vertices, pose, poseStack, 0.5f, 0.5f, 1, 0);
        vertex(vertices, pose, poseStack, -0.5f, 0.5f, 0, 0);
        poseStack.popPose();
    }

    private static void vertex(VertexConsumer vertices, Matrix4f pose, PoseStack poseStack, float x, float y, float u, float v) {
        vertices.addVertex(pose, x, y, 0).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(poseStack.last(), 0, 0, 1);
    }
}
