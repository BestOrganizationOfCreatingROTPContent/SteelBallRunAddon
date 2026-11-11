package com.bocrc.ripples_balls.jojoimpl.horse_clothes.client;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlate;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class NumberPlateItemRenderer extends BlockEntityWithoutLevelRenderer {

    public NumberPlateItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static final float FRONT_Z = 8.5F / 16;
    private static final float BACK_Z = 7.5F / 16;

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        ResourceLocation texture = NumberPlateTexture.getIconTexture(stack.getOrDefault(AddonItemComponents.NUMBER_PLATE, NumberPlate.DEFAULT));
        if (!(Minecraft.getInstance().getTextureManager().getTexture(texture) instanceof DynamicTexture dynamic)) return;
        NativeImage icon = dynamic.getPixels();
        VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutout(texture));
        PoseStack.Pose pose = poseStack.last();

        vertex(vertices, pose, light, overlay, 0, 0, FRONT_Z, 0, 1, 0, 0, 1);
        vertex(vertices, pose, light, overlay, 1, 0, FRONT_Z, 1, 1, 0, 0, 1);
        vertex(vertices, pose, light, overlay, 1, 1, FRONT_Z, 1, 0, 0, 0, 1);
        vertex(vertices, pose, light, overlay, 0, 1, FRONT_Z, 0, 0, 0, 0, 1);

        vertex(vertices, pose, light, overlay, 0, 1, BACK_Z, 0, 0, 0, 0, -1);
        vertex(vertices, pose, light, overlay, 1, 1, BACK_Z, 1, 0, 0, 0, -1);
        vertex(vertices, pose, light, overlay, 1, 0, BACK_Z, 1, 1, 0, 0, -1);
        vertex(vertices, pose, light, overlay, 0, 0, BACK_Z, 0, 1, 0, 0, -1);

        int width = icon.getWidth();
        int height = icon.getHeight();
        for (int py = 0; py < height; py++) {
            for (int px = 0; px < width; px++) {
                if (!isOpaque(icon, px, py)) continue;
                float left = (float) px / width;
                float right = (float) (px + 1) / width;
                float top = 1 - (float) py / height;
                float bottom = 1 - (float) (py + 1) / height;
                float u = (px + 0.5F) / width;
                float v = (py + 0.5F) / height;

                if (!isOpaque(icon, px - 1, py)) edge(vertices, pose, light, overlay, left, bottom, left, top, u, v, -1, 0);
                if (!isOpaque(icon, px, py - 1)) edge(vertices, pose, light, overlay, left, top, right, top, u, v, 0, 1);
                if (!isOpaque(icon, px + 1, py)) edge(vertices, pose, light, overlay, right, top, right, bottom, u, v, 1, 0);
                if (!isOpaque(icon, px, py + 1)) edge(vertices, pose, light, overlay, right, bottom, left, bottom, u, v, 0, -1);
            }
        }
    }

    private static boolean isOpaque(NativeImage icon, int x, int y) {
        if (x < 0 || y < 0 || x >= icon.getWidth() || y >= icon.getHeight()) return false;
        return (icon.getPixelRGBA(x, y) >>> 24) >= 128;
    }

    private static void edge(VertexConsumer vertices, PoseStack.Pose pose, int light, int overlay, float fromX, float fromY, float toX, float toY, float u, float v, float normalX, float normalY) {
        vertex(vertices, pose, light, overlay, fromX, fromY, BACK_Z, u, v, normalX, normalY, 0);
        vertex(vertices, pose, light, overlay, fromX, fromY, FRONT_Z, u, v, normalX, normalY, 0);
        vertex(vertices, pose, light, overlay, toX, toY, FRONT_Z, u, v, normalX, normalY, 0);
        vertex(vertices, pose, light, overlay, toX, toY, BACK_Z, u, v, normalX, normalY, 0);
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, int light, int overlay, float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {
        vertices.addVertex(pose, x, y, z)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, normalX, normalY, normalZ);
    }
}
