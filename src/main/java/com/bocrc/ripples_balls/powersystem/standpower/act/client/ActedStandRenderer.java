package com.bocrc.ripples_balls.powersystem.standpower.act.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderState;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ActedStandRenderer<
        T extends ActedStandEntity,
        S extends StandEntityRenderState,
        M extends StandEntityModel<T, S>> extends StandEntityRenderer<T, S, M> {
    public ActedStandRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        int prevAct = ClientActCache.act;
        ClientActCache.act = entity.getAct();
        try {
            super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, light);
        } finally {
            ClientActCache.act = prevAct;
        }
    }

    @Override
    public void render(T entity, S renderState, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        int prevAct = ClientActCache.act;
        ClientActCache.act = entity.getAct();
        try {
            super.render(entity, renderState, entityYaw, partialTicks, poseStack, bufferSource, light);
        } finally {
            ClientActCache.act = prevAct;
        }
    }

    @Override
    public void doRender(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        if (model.right_arm == null || model.left_arm == null) {
            entity.clientStuff.barrageSwings.barrageSwings.clear();
        }
        super.doRender(entity, entityYaw, partialTicks, poseStack, bufferSource, light);
    }

    @Override
    public M getEntityModel(StandSkin standSkin) {
        int act = Math.max(ClientActCache.clientAct(), 0) + 1;
        M model = standSkin != null ?  this.createStandModel(standSkin.getModelDef(standSkin.standTypeId.withSuffix("_act" + act)))  : null;
        if (model == null) {
            model = missingSkinModel.get();
        }
        return model;
    }

    @Override
    public ResourceLocation getTextureLocation(S renderState) {
        StandSkin standSkin = renderState.skin;
        int act = Math.max(ClientActCache.clientAct(), 0) + 1;

        ResourceLocation texture = standSkin != null ? standSkin.remapAssetPath(ResourceLocation.fromNamespaceAndPath(
                standSkin.standTypeId.getNamespace(),
                "textures/entity/" + standSkin.standTypeId.getPath() + "_act" + act + ".png")).or(MISSING_TEXTURE) : null;
        return texture != null ? texture : MISSING_TEXTURE;
    }

    // TODO обновить для скина в одной папке / переделать под отдельное меню

//    @Override
//    public void extractSkinMenuRenderState(S renderState, StandSkin skin, ResourceLocation standId, float ticks, int tint, MenuType menuType) {
//        if (ticks == 0) {
//            actSwapTimestamp = 40;
//            Minecraft mc = Minecraft.getInstance();
//            StandPower standPower = StandPower.get(mc.player);
//            if (standPower != null) currentAct = standPower.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct() + 1;
//        }
//        if (ticks >= actSwapTimestamp) {
//            currentAct = currentAct > ((ActedStandType) StandType.fromId(standId)).getMaxAct() ? 1 : currentAct + 1;
//            actSwapTimestamp = ticks + 40;
//        }
//        super.extractSkinMenuRenderState(renderState, StandSkinsLoader.getInstance().getSkinFromId(standId.withSuffix("_act"+(currentAct)), skin != null ? skin.nonDefaultId : Optional.of(standId.withSuffix("_act"+(currentAct)))), standId, ticks, tint, menuType);
//    }



}
