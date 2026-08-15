package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client.renderer;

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
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

import java.util.WeakHashMap;

public class MandomLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private final ResourceLocation TEXTURE_ID = ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID, "textures/entity/mandom.png");
    private final ResourceLocation MODEL_ID = RipplesAddon.resLoc("mandom");
    private static final ActionAnimIdentifier IDLE_CROUCH_ANIM = ActionAnimIdentifier.getOrCreate("idle_crouch", true);
    private final WeakHashMap<LivingEntity, Fade> fades = new WeakHashMap<>();

    public MandomLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ClientGlobals.canSeeStands || (t.isInvisible() && !(t instanceof MannequinEntity))) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (t == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        StandPower power = StandPower.get(t);
        if (power != null && power.getPowerType() == AddonStands.MANDOM.get()) {
            float alpha = getAlpha(t, power.isSummoned(), partialTicks);

            if (alpha > 0) {
                renderMandom(poseStack, buffer, packedLight, power, t, partialTicks, ageInTicks, netHeadYaw, headPitch, false, alpha);
            }
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity t, LivingEntityRenderer<?, ?> livingEntityRenderer, float partialTick) {
        if (!ClientGlobals.canSeeStands) return;
        StandPower power = StandPower.get(t);
        if (power != null && power.getPowerType() == AddonStands.MANDOM.get()) {
            float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
            float alpha = getAlpha(t, power.isSummoned(), partialTicks);

            if (alpha > 0) {
                float ageInTicks = t.tickCount + partialTicks;
                poseStack.pushPose();
                if (humanoidArm == HumanoidArm.RIGHT) {
                    poseStack.translate(0.3D, -0.4D, -0.6D);
                } else {
                    poseStack.translate(-0.3D, -0.4D, -0.6D);
                }
                renderMandom(poseStack, buffer, packedLight, power, t, partialTicks, ageInTicks, 0, 0, true, alpha);
                poseStack.popPose();
            }
        }
    }

    private void renderMandom(PoseStack poseStack, MultiBufferSource buffer, int packedLight, StandPower power, LivingEntity entity, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, boolean firstPerson, float alpha) {
        StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
        if (skin == null) throw new NullPointerException("Mandom's skin is null");
        ResourceLocation texture = skin.getTexture(TEXTURE_ID);
        LayerDefinition layerDef = skin.getModelDef(MODEL_ID);
        if (layerDef == null) return;

        SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
        ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());

        if (model.root().hasChild("Player")) {
            model.root().getChild("Player").visible = false;
        }

        if (skin != null) {
            ActionAnimIdentifier animToPlay = (!firstPerson && entity.isCrouching())
                    ? IDLE_CROUCH_ANIM
                    : StandEntityRenderer.IDLE_ANIM;

            RotpAnimDefinition anim = skin.getAnimation(MODEL_ID, anims -> {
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

    private float getAlpha(LivingEntity entity, boolean isSummoned, float partialTicks) {
        Fade state = fades.computeIfAbsent(entity, k -> new Fade());
        int tickDiff = entity.tickCount - state.lastUpdateTick;

        if (tickDiff > 0) {
            state.prevAlpha = state.alpha;

            if (tickDiff > 5) {
                state.alpha = isSummoned ? 1.0F : 0.0F;
                state.prevAlpha = state.alpha;
            } else {
                float step = 0.2F * tickDiff;
                if (isSummoned) {
                    state.alpha = Mth.clamp(state.alpha + step, 0.0F, 1.0F);
                } else {
                    state.alpha = Mth.clamp(state.alpha - step, 0.0F, 1.0F);
                }
            }
            state.lastUpdateTick = entity.tickCount;
        }
        return Mth.lerp(partialTicks, state.prevAlpha, state.alpha);
    }

    static class Fade {
        float prevAlpha = 0;
        float alpha = 0;
        int lastUpdateTick = -1;
    }
}