package com.bocrc.ripples_balls.jojoimp.stands.cream_starter.client.renderer;

import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile.MeatDeformEntity;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile.MeatHarmEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class MeatDeformRender extends EntityRenderer<MeatDeformEntity> {
    private final ItemRenderer itemRenderer;

    public MeatDeformRender(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }


    public void render(MeatDeformEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < 12.25)) {
            poseStack.pushPose();
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            this.itemRenderer.renderStatic( new ItemStack(AddonItems.MEAT_MASK.asItem()), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
            poseStack.popPose();
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        }
    }


    @Override
    public ResourceLocation getTextureLocation(MeatDeformEntity meatHarmEntity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
