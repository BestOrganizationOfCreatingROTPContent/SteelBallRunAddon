package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.ResourceModelEntry;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class TwentyCenturyBoyLayer<T extends LivingEntity, M extends HumanoidModel<T>>
        extends RenderLayer<T, M> implements FirstPersonModelLayer {

    private static final ResourceLocation MODEL = RipplesAddon.resLoc("twenty_century_boy");
    private static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/entity/twenty_century_boy.png");

    private final ResourceModelEntry modelEntry;

    public TwentyCenturyBoyLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
        this.modelEntry = RotpGeckoModelLoader.getInstance().getModelContainer(MODEL);
        this.modelEntry.rendererInit(TwentyCenturyBoyModel::new);
    }

    public static boolean isDefenseActive(StandPower power) {
        return power != null && power.hasPower()
                && power.getPowerType() == AddonStands.TWENTY_CENTURY_BOY.get()
                && power.isSummoned();
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        StandPower power = StandPower.get(entity);
        if (!isDefenseActive(power)) return;

        StandSkinsLoader skinsLoader = StandSkinsLoader.getInstance();
        StandSkin skin = skinsLoader != null ? skinsLoader.getSkin(power) : null;

        TwentyCenturyBoyModel model = modelEntry.getModel(skin);
        if (model == null) return;

        M parentModel = getParentModel();
        parentModel.copyPropertiesTo((M) model);
        model.poseFromPlayer(parentModel);

        ResourceLocation texture = skin != null ? skin.getStandTexture(TEXTURE) : TEXTURE;
        VertexConsumer vertex = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
        model.renderToBuffer(poseStack, vertex, packedLight, overlay);
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light,
                                      LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer) {
    }
}
