package com.bocrc.ripples_balls.jojoimpl.stands.catchtr.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.core.RainBladeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class RainKnifeRenderer extends EntityRenderer<RainBladeEntity> {
    private final ItemRenderer itemRenderer;

    public RainKnifeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(RainBladeEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {        poseStack.pushPose();
        RipplesAddon.getLogger().debug("Shaww {}", entityYaw);
        poseStack.mulPose(Axis.YN.rotationDegrees(entityYaw-90));
        poseStack.mulPose(Axis.ZP.rotationDegrees(90));
        ItemStack blade = entity.getItem();
        BakedModel bakedmodel = this.itemRenderer.getModel(blade, entity.level(), null, entity.getId());
        itemRenderer.render(blade, ItemDisplayContext.GROUND,false,poseStack,buffer,packedLight, OverlayTexture.NO_OVERLAY,bakedmodel);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull RainBladeEntity rainBladeEntity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }



}
