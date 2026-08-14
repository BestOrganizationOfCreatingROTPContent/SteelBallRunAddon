package com.bocrc.ripples_balls.jojoimpl.stands.hey_ya.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class HeyYaLayer<T extends LivingEntity, M extends HumanoidModel<T>>
        extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private static final ResourceLocation MODEL = RipplesAddon.resLoc("hey_ya");
    private static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/entity/hey_ya.png");

    public HeyYaLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    public static boolean isHeyYaActive(StandPower power) {
        return power != null && power.hasPower()
                && power.getPowerType() == AddonStands.HEY_YA.get()
                && power.isSummoned();
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ClientGlobals.canSeeStands || (t.isInvisible())) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (t == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        StandPower power = StandPower.get(t);
        if (isHeyYaActive(power)) {
            renderHeyYa(poseStack, buffer, packedLight, power, t, partialTicks, ageInTicks, netHeadYaw, headPitch, false, 1.0f);
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity t, LivingEntityRenderer<?, ?> livingEntityRenderer, float partialTick) {
        if (!ClientGlobals.canSeeStands) return;
        StandPower power = StandPower.get(t);
        if (isHeyYaActive(power)) {
            float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);

            float ageInTicks = t.tickCount + partialTicks;
            poseStack.pushPose();
            if (humanoidArm == HumanoidArm.RIGHT) {
                poseStack.translate(0.3D, -0.4D, -0.6D);
            } else {
                poseStack.translate(-0.3D, -0.4D, -0.6D);
            }
            renderHeyYa(poseStack, buffer, packedLight, power, t, partialTicks, ageInTicks, 0, 0, true, 1.0f);
            poseStack.popPose();
        }
    }

    private void renderHeyYa(PoseStack poseStack, MultiBufferSource buffer, int packedLight, StandPower power, LivingEntity entity, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, boolean firstPerson, float alpha) {
        StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
        if (skin == null) throw new NullPointerException("Hey Ya's skin is null");
        ResourceLocation texture = skin.getTexture(TEXTURE);
        LayerDefinition layerDef = skin.getModelDef(MODEL);
        if (layerDef == null) return;

        SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
        ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());

        if (model.root().hasChild("Player")) {
            model.root().getChild("Player").visible = false;
        }

        if (skin != null) {
            ActionAnimIdentifier animToPlay = (!firstPerson && entity.isCrouching())
                    ? ActionAnimIdentifier.getOrCreate("crouch", true)
                    : StandEntityRenderer.IDLE_ANIM;

            RotpAnimDefinition anim = skin.getAnimation(MODEL, anims -> {
                if (anims == null) {
                    return null;
                }
                RotpAnimDefinition selectedAnim = anims.getNamedAnim(animToPlay);
                return selectedAnim != null ? selectedAnim : anims.getNamedAnim(StandEntityRenderer.IDLE_ANIM);
            });

            if (anim != null) {
                float animTime = anim.getAnimTime(ageInTicks);
                AnimMolangVariables animVariables = AnimMolangVariables.extract(entity, partialTicks);
                anim.animate(model, animVariables, null, animTime, 1.0F);
            }
        }

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        int color = ARGB.white(alpha);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, color);
    }
}
