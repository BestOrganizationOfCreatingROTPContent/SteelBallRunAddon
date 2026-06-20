package com.bocrc.ripples_balls.powersystem.standpower.act.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderState;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;

public class ActedStandRenderer<
        T extends ActedStandEntity,
        S extends StandEntityRenderState,
        M extends StandEntityModel<T, S>> extends StandEntityRenderer<T, S, M> {
    public ActedStandRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private int currentAct = 1;
    private float actSwapTimestamp = 0;

    @Override
    protected void scale(T livingEntity, PoseStack poseStack, float partialTickTime) {
        super.scale(livingEntity, poseStack, partialTickTime);
        poseStack.translate(0, 0.5F, 0);
    }

    @Override
    public M getEntityModel(StandSkin standSkin) {
        int act = 1;
        Minecraft mc = Minecraft.getInstance();
        StandPower standPower = StandPower.get(mc.player);
        if (standPower != null) act = standPower.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct() + 1;
        M model = standSkin != null ?  this.createStandModel(standSkin.getModelDef(standSkin.standTypeId.withSuffix("_act" + act)))  : null;
        if (model == null) {
            model = missingSkinModel.get();
        }
        return model;
    }

    @Override
    public ResourceLocation getTextureLocation(S renderState) {
        StandSkin standSkin = renderState.skin;
        int act = 1;
        Minecraft mc = Minecraft.getInstance();
        StandPower standPower = StandPower.get(mc.player);
        if (standPower != null) act = standPower.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct() + 1;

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
