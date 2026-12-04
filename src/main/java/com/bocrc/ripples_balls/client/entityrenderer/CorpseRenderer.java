package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entitymodel.CorpseModel;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.client.shader.standaura.OutlineGenerator;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.client.standskin.ModelFromStandSkin;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.client.renderer.RenderStateShard.*;

public class CorpseRenderer extends SimpleEntityRenderer<CorpseEntity, CorpseModel> {
    private static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/entity/corpse/corpse.png");
    private static final ResourceLocation MODEL = RipplesAddon.resLoc("corpse");
    private static final RenderType FLAT = RenderType.create(
            "ripples_balls_corpse_flat",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );

    public static CorpseInventory.CorpseParts onlyPart;
    public static int flatColor;

    public CorpseRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
        this.modelPath = new ModelFromStandSkin(RotpGeckoModelLoader.getInstance().getModelContainer(MODEL), false);
        this.modelPath.resourceModel.rendererInit(CorpseModel::new);
    }

    @Override
    protected void offsetFromDimensions(CorpseEntity entity, CorpseModel model, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.translate(0, -entity.getBbHeight() + .5, 0);
    }

    @Override
    protected void doRender(CorpseEntity entity, CorpseModel model, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (flatColor != 0) {
            model.renderToBuffer(poseStack, new OutlineGenerator(buffer.getBuffer(FLAT), flatColor), packedLight, OverlayTexture.NO_OVERLAY, -1);
        } else super.doRender(entity, model, partialTick, poseStack, buffer, packedLight);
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
