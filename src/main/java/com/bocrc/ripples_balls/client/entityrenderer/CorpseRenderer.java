package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entitymodel.CorpseModel;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.client.standskin.ModelFromStandSkin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CorpseRenderer extends SimpleEntityRenderer<CorpseEntity, CorpseModel> {
    private static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/entity/corpse/corpse.png");
    private static final ResourceLocation MODEL = RipplesAddon.resLoc("corpse");

    public CorpseRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
        this.modelPath = new ModelFromStandSkin(RotpGeckoModelLoader.getInstance().getModelContainer(MODEL), false);
//        this.resourceModel.rendererInit(CorpseModel::new);
        this.modelPath.resourceModel.rendererInit(CorpseModel::new);

    }

    @Override
    protected void offsetFromDimensions(CorpseEntity entity, CorpseModel model, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float height = entity.getBbHeight();
        poseStack.translate(0, -height + 0.5, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(CorpseEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void rotateModel(CorpseModel model, CorpseEntity entity, float partialTick, float yRotation, float xRotation, PoseStack poseStack) {
        model.setupAnim(entity, 0, 0, entity.tickCount + partialTick, yRotation, xRotation);
    }
}
