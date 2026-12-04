package com.bocrc.ripples_balls.jojoimpl.stands.catchtr.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.powersystem.standpower.type.CatchTheRainbowType;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.ResourceModelEntry;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class CTRLayer <T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    ResourceModelEntry standModelEntry;
    ResourceLocation CATCH_THE_TEXTURE = ResourceLocation.tryBuild(RipplesAddon.MOD_ID,"textures/entity/stand/ctr.png");
    public CTRLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
        this.standModelEntry = RotpGeckoModelLoader.getInstance().getModelContainer(RipplesAddon.resLoc("ctr"));
        this.standModelEntry.rendererInit(CTRModel::new);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {        if(t.isInvisible() && !(t instanceof MannequinEntity)){
            return;
        }
        StandPower standData = StandPower.get(t);
        if(standData != null && standData.getPowerType() instanceof CatchTheRainbowType && standData.isSummoned()) {
            boolean slim = ModelUtil.isSlimModel(t);
            StandSkin standSkin = StandSkinsLoader.getInstance().getSkin(standData);
            M parentModel = getParentModel();

            ResourceLocation texture = standSkin.getTexture(CATCH_THE_TEXTURE);
            standModelEntry.rendererInit(CTRModel::new);
            CTRModel model = standModelEntry.getModel(standSkin);
            if (model == null) return;

            model.setAllVisible(true);
            parentModel.copyPropertiesTo(model);
            model.setSlim(slim);

            VertexConsumer iVertexbuilder = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
            model.renderToBuffer(poseStack,iVertexbuilder,packedLight, OverlayTexture.NO_OVERLAY);
        }
    }
}
