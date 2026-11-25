package com.bocrc.ripples_balls.jojoimpl.stands.hey_ya.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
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
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.WeakHashMap;

public class HeyYaLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation MODEL = RipplesAddon.resLoc("hey_ya");
    private static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/entity/hey_ya.png");
    private final WeakHashMap<LivingEntity, HeyYaState> states = new WeakHashMap<>();

    public HeyYaLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ClientGlobals.canSeeStands || (t.isInvisible() && !(t instanceof MannequinEntity))) {
            return;
        }
        if (t == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }

        var power = StandPower.get(t);
        if (power != null && power.hasPower() && power.getPowerType() == AddonStands.HEY_YA.get()) {
            HeyYaState state = states.computeIfAbsent(t, k -> new HeyYaState());
            float time = t.tickCount + partialTicks;
            float dt = time - state.time;
            if (Float.isNaN(state.time) || dt < 0 || dt > 5 || t instanceof MannequinEntity) {
                state.summon = power.isSummoned() ? 1 : 0;
            } else {
                state.summon = power.isSummoned() ? Math.min(state.summon + dt / 6F, 1) : Math.max(state.summon - dt / 5F, 0);
            }
            state.time = time;
            if (state.summon <= 0) return;

            StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
            if (skin == null) throw new NullPointerException("Hey Ya's skin is null");
            LayerDefinition layerDef = skin.getModelDef(MODEL);
            if (layerDef == null) return;

            SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
            ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());
            if (model.root().hasChild("Player")) {
                model.root().getChild("Player").visible = false;
            }

            RotpAnimDefinition anim = skin.getAnimation(MODEL, StandEntityRenderer.IDLE_ANIM);
            if (anim != null) {
                AnimMolangVariables look = t instanceof MannequinEntity ? AnimMolangVariables.set(0, 0, 0) : AnimMolangVariables.extract(t, partialTicks);
                anim.animate(model, anim.getAnimTime(ageInTicks), 1.0F, look, null);
            }

            poseStack.pushPose();
            getParentModel().body.translateAndRotate(poseStack);
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(skin.getTexture(TEXTURE)));
            model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, ARGB.white(Math.min(state.summon * 2, 1.0f)));
            poseStack.popPose();
        }
    }

    static class HeyYaState {
        float time = Float.NaN;
        float summon;
    }
}
