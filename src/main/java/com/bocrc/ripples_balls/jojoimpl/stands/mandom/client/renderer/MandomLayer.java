package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose.ModelPartFrame;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.WeakHashMap;

public class MandomLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private final ResourceLocation TEXTURE_ID = ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID, "textures/entity/mandom.png");
    private final ResourceLocation MODEL_ID = RipplesAddon.resLoc("mandom");
    private final WeakHashMap<LivingEntity, MandomState> states = new WeakHashMap<>();
    private final AnimFramePose frame = new AnimFramePose();
    private final AnimFramePose overlay = new AnimFramePose();


    public MandomLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    private static Matrix4f pose(ModelPart part) {
        return new Matrix4f().translate(part.x, part.y, part.z).rotateZYX(part.zRot, part.yRot, part.xRot).scale(part.xScale, part.yScale, part.zScale);
    }

    private static void setRotation(ModelPart part, Quaternionf rotation) {
        Vector3f euler = rotation.getEulerAnglesZYX(new Vector3f());
        part.setRotation(euler.x, euler.y, euler.z);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ClientGlobals.canSeeStands || (t.isInvisible() && !(t instanceof MannequinEntity))) {
            return;
        }
        if (t == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }

        if (StandPower.get(t) != null && StandPower.get(t).getPowerType() == AddonStands.MANDOM.get()) {
            MandomState state = states.computeIfAbsent(t, k -> new MandomState());
            float time = t.tickCount + partialTicks;
            float dt = time - state.time;
            if (Float.isNaN(state.time) || dt < 0 || dt > 5 || t instanceof MannequinEntity) {
                state.summon = StandPower.get(t).isSummoned() ? 1 : 0;
                state.summoning = StandPower.get(t).isSummoned();
                state.rightGrip = LivingBodyPartsData.hasPart(t, BodyPartType.RIGHT_ARM) ? 1 : 0;
                state.leftGrip = LivingBodyPartsData.hasPart(t, BodyPartType.LEFT_ARM) ? 1 : 0;
                state.fresh = true;
                dt = 0;
            } else {
                state.summon = StandPower.get(t).isSummoned() ? Math.min(state.summon + dt / 14F, 1) : Math.max(state.summon - dt / 10F, 0);
                state.summoning = StandPower.get(t).isSummoned();
                state.rightGrip = LivingBodyPartsData.hasPart(t, BodyPartType.RIGHT_ARM) ? Math.min(state.rightGrip + dt / 6F, 1f) : Math.max(state.rightGrip - dt / 6F, 0f);
                state.leftGrip = LivingBodyPartsData.hasPart(t, BodyPartType.LEFT_ARM) ? Math.min(state.leftGrip + dt / 6F, 1f) : Math.max(state.leftGrip - dt / 6F, 0f);
                state.fresh = false;
            }
            state.time = time;
            state.dt = dt;
            if (state.summon <= 0) return;

            if (t.tickCount != state.targetTick) {
                state.targetTick = t.tickCount;
                if (t instanceof MannequinEntity) {
                    state.target = null;
                } else {
                    ActionTarget hit = HitResultUtil.clip(t.getEyePosition(), t.getViewVector(1), 16, 16, t.level(),
                            e -> e instanceof LivingEntity && !e.isSpectator() && e.isPickable(), t, 0);
                    state.target = hit.getEntity() instanceof LivingEntity living ? living : null;
                }
            }

            float yaw = netHeadYaw;
            float pitch = headPitch;
            if (state.target != null && state.target.isAlive() && !t.isVisuallySwimming() && !t.isFallFlying() && !t.isSleeping()) {
                float bodyYaw = Mth.rotLerp(partialTicks, t.yBodyRotO, t.yBodyRot);
                Vec3 mandomPos = t.getEyePosition(partialTicks).add(-Mth.cos(bodyYaw * Mth.DEG_TO_RAD) * 0.6, 0, -Mth.sin(bodyYaw * Mth.DEG_TO_RAD) * 0.6);
                double d0 = state.target.getEyePosition(partialTicks).x - mandomPos.x;
                double d1 = state.target.getEyePosition(partialTicks).y - mandomPos.y;
                double d2 = state.target.getEyePosition(partialTicks).z - mandomPos.z;
                double d3 = Math.sqrt(d0 * d0 + d2 * d2);
                float targetYaw = Mth.wrapDegrees((float) (Mth.atan2(d2, d0) * (180F / Math.PI)) - 90.0F - bodyYaw);
                if (Math.abs(targetYaw) < 90) {
                    yaw = targetYaw;
                    pitch = (float) -(Mth.atan2(d1, d3) * (180F / Math.PI));
                }
            }
            yaw = Mth.clamp(yaw, -80, 80);
            pitch = Mth.clamp(pitch, -60, 60);
            state.lookYaw += (yaw - state.lookYaw) * (state.fresh ? 1 : 1 - (float) Math.pow(0.45, state.dt));
            state.lookPitch += (pitch - state.lookPitch) * (state.fresh ? 1 : 1 - (float) Math.pow(0.45, state.dt));

            poseStack.pushPose();
            getParentModel().body.translateAndRotate(poseStack);
            renderMandom(poseStack, buffer, packedLight, StandPower.get(t), t, partialTicks, ageInTicks, getParentModel(), state);
            poseStack.popPose();
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity t, LivingEntityRenderer<?, ?> livingEntityRenderer, float partialTick) {
        if (!ClientGlobals.canSeeStands) return;
        if (StandPower.get(t) != null && StandPower.get(t).getPowerType() == AddonStands.MANDOM.get()) {
            float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
            MandomState state = states.computeIfAbsent(t, k -> new MandomState());
            float time = t.tickCount + partialTicks;
            float dt = time - state.time;
            if (Float.isNaN(state.time) || dt < 0 || dt > 5) {
                state.summon = StandPower.get(t).isSummoned() ? 1 : 0;
                state.summoning = StandPower.get(t).isSummoned();
                state.rightGrip = LivingBodyPartsData.hasPart(t, BodyPartType.RIGHT_ARM) ? 1 : 0;
                state.leftGrip = LivingBodyPartsData.hasPart(t, BodyPartType.LEFT_ARM) ? 1 : 0;
                state.fresh = true;
                dt = 0;
            } else {
                state.summon = StandPower.get(t).isSummoned() ? Math.min(state.summon + dt / 14F, 1) : Math.max(state.summon - dt / 10F, 0);
                state.summoning = StandPower.get(t).isSummoned();
                state.rightGrip = LivingBodyPartsData.hasPart(t, BodyPartType.RIGHT_ARM) ? Math.min(state.rightGrip + dt / 6F, 1f) : Math.max(state.rightGrip - dt / 6F, 0f);
                state.leftGrip = LivingBodyPartsData.hasPart(t, BodyPartType.LEFT_ARM) ? Math.min(state.leftGrip + dt / 6F, 1f) : Math.max(state.leftGrip - dt / 6F, 0f);
                state.fresh = false;
            }
            state.time = time;
            state.dt = dt;
            if (state.summon <= 0) return;

            state.lookYaw = 0;
            state.lookPitch = 0;
            poseStack.pushPose();
            if (humanoidArm == HumanoidArm.RIGHT) {
                poseStack.translate(0.3D, -0.4D, -0.6D);
            } else {
                poseStack.translate(-0.3D, -0.4D, -0.6D);
            }
            renderMandom(poseStack, buffer, packedLight, StandPower.get(t), t, partialTicks, t.tickCount + partialTicks, null, state);
            poseStack.popPose();
        }
    }

    private void renderMandom(PoseStack poseStack, MultiBufferSource buffer, int packedLight, StandPower power, LivingEntity entity, float partialTicks, float ageInTicks, @Nullable HumanoidModel<?> userModel, MandomState state) {

        StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
        if (skin == null) throw new NullPointerException("Mandom's skin is null");
        LayerDefinition layerDef = skin.getModelDef(MODEL_ID);
        if (layerDef == null) return;

        SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
        ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());
        if (model.root().hasChild("Player")) {
            model.root().getChild("Player").visible = false;
        }

        AnimMolangVariables animVariables = AnimMolangVariables.extract(entity, partialTicks);
        frame.clear();
        RotpAnimDefinition idle = skin.getAnimation(MODEL_ID, anims -> anims != null ? anims.getNamedAnim(StandEntityRenderer.IDLE_ANIM) : null);
        if (idle != null) {
            idle.calcAnimPose(frame, idle.getAnimTime(ageInTicks), 1, animVariables, null);
        }

        if (userModel != null && state.rightGrip < 1) {
            RotpAnimDefinition armMissing = skin.getAnimation(MODEL_ID, anims -> anims != null ? anims.getNamedAnim(ActionAnimIdentifier.getOrCreate("arm_missing_right")) : null);
            if (armMissing != null) {
                overlay.clear();
                armMissing.calcAnimPose(overlay, armMissing.getAnimTime(ageInTicks), 1, animVariables, null);
                for (var entry : overlay.pose.entrySet()) {
                    ModelPartFrame to = frame.getForModelPart(entry.getKey());
                    to.rotationOffset.lerp(entry.getValue().rotationOffset, 1 - state.rightGrip);
                    to.positionOffset.lerp(entry.getValue().positionOffset, 1 - state.rightGrip);
                    to.scaleOffset.lerp(entry.getValue().scaleOffset, 1 - state.rightGrip);
                }
            }
        }
        if (userModel != null && state.leftGrip < 1) {
            RotpAnimDefinition armMissing = skin.getAnimation(MODEL_ID, anims -> anims != null ? anims.getNamedAnim(ActionAnimIdentifier.getOrCreate("arm_missing_left")) : null);
            if (armMissing != null) {
                overlay.clear();
                armMissing.calcAnimPose(overlay, armMissing.getAnimTime(ageInTicks), 1, animVariables, null);
                for (var entry : overlay.pose.entrySet()) {
                    ModelPartFrame to = frame.getForModelPart(entry.getKey());
                    to.rotationOffset.lerp(entry.getValue().rotationOffset, 1 - state.leftGrip);
                    to.positionOffset.lerp(entry.getValue().positionOffset, 1 - state.leftGrip);
                    to.scaleOffset.lerp(entry.getValue().scaleOffset, 1 - state.leftGrip);
                }
            }
        }

        if (state.summon < 1) {
            RotpAnimDefinition summon = skin.getAnimation(MODEL_ID, anims -> anims != null ? anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(state.summoning ? "summon" : "unsummon")) : null);
            if (summon != null) {
                overlay.clear();
                summon.calcAnimPose(overlay, (state.summoning ? state.summon : 1 - state.summon) * summon.lengthInSeconds, 1, animVariables, null);
                for (var entry : overlay.pose.entrySet()) {
                    frame.getForModelPart(entry.getKey()).rotationOffset.add(entry.getValue().rotationOffset);
                    frame.getForModelPart(entry.getKey()).positionOffset.add(entry.getValue().positionOffset);
                    frame.getForModelPart(entry.getKey()).scaleOffset.add(entry.getValue().scaleOffset);
                }
            }
        }
        RotpAnimDefinition.animate(model, frame);

        if (model.root().hasChild("bone")) {
            ModelPart bone = model.root().getChild("bone");

            if (userModel != null) {
                Matrix4f boneMat = pose(userModel.body).mul(pose(model.root())).mul(pose(bone));
                Matrix4f rightArmRest = pose(userModel.body).translate(-5, 2, 0);
                Matrix4f leftArmRest = pose(userModel.body).translate(5, 2, 0);

                for (String[] names : new String[][]{
                        {"LeftLeg", "LeftLegkol1", "LeftLegkol12"}, {"RightLeg", "RightLegkol1", "RightLegkol12"},
                        {"LeftLeg2", "LeftLegkol2", "LeftLegkol22"}, {"RightLeg2", "RightLegkol2", "RightLegkol22"},
                        {"LeftLeg3", "LeftLegkol3", "LeftLegkol32"}, {"RightLeg3", "RightLegkol3", "RightLegkol32"},
                        {"LeftLeg4", "LeftLegkol4", "LeftLegkol42"}, {"RightLeg4", "RightLegkol4", "RightLegkol42"}}) {
                    if (!bone.hasChild(names[0]) || !bone.getChild(names[0]).hasChild(names[1])
                            || !bone.getChild(names[0]).getChild(names[1]).hasChild(names[2])) continue;
                    ModelPart base = bone.getChild(names[0]);
                    ModelPart mid = base.getChild(names[1]);
                    ModelPart end = mid.getChild(names[2]);

                    Vector3f tip = new Matrix4f(boneMat).mul(pose(base)).mul(pose(mid)).mul(pose(end)).transformPosition(new Vector3f(0, 7, 0));
                    Vector3f rightLocal = rightArmRest.invert(new Matrix4f()).transformPosition(new Vector3f(tip));
                    float rightWeight = Mth.clamp((2.5F - Math.max(Math.abs(rightLocal.x + 1) - 2, Math.max(Math.abs(rightLocal.y - 4) - 6, Math.abs(rightLocal.z) - 2))) / 2, 0, 1);
                    Vector3f leftLocal = leftArmRest.invert(new Matrix4f()).transformPosition(new Vector3f(tip));
                    float leftWeight = Mth.clamp((2.5F - Math.max(Math.abs(leftLocal.x - 1) - 2, Math.max(Math.abs(leftLocal.y - 4) - 6, Math.abs(leftLocal.z) - 2))) / 2, 0, 1);

                    Vector3f target = null;
                    if (rightWeight >= leftWeight && rightWeight * state.rightGrip > 0) {
                        Vector3f onArm = pose(userModel.rightArm).transformPosition(rightArmRest.invert(new Matrix4f()).transformPosition(new Vector3f(tip)));
                        target = new Vector3f(tip).lerp(onArm, rightWeight * state.rightGrip);
                    } else if (leftWeight > rightWeight && leftWeight * state.leftGrip > 0) {
                        Vector3f onArm = pose(userModel.leftArm).transformPosition(leftArmRest.invert(new Matrix4f()).transformPosition(new Vector3f(tip)));
                        target = new Vector3f(tip).lerp(onArm, leftWeight * state.leftGrip);
                    }
                    if (target == null) continue;

                    Vector3f from = boneMat.invert(new Matrix4f()).transformPosition(new Vector3f(tip)).sub(base.x, base.y, base.z);
                    Vector3f to = boneMat.invert(new Matrix4f()).transformPosition(target).sub(base.x, base.y, base.z);
                    if (from.lengthSquared() > 0.0001F && to.lengthSquared() > 0.0001F) {
                        setRotation(base, new Quaternionf().rotationTo(from, to).mul(new Quaternionf().rotationZYX(base.zRot, base.yRot, base.xRot)));
                    }
                }
            }

            Quaternionf boneRot = (userModel != null ? new Quaternionf().rotationZYX(userModel.body.zRot, userModel.body.yRot, userModel.body.xRot) : new Quaternionf())
                    .mul(new Quaternionf().rotationZYX(model.root().zRot, model.root().yRot, model.root().xRot))
                    .mul(new Quaternionf().rotationZYX(bone.zRot, bone.yRot, bone.xRot));
            Quaternionf turn = new Quaternionf(boneRot).conjugate()
                    .mul(new Quaternionf().rotationYXZ(state.lookYaw * Mth.DEG_TO_RAD, state.lookPitch * Mth.DEG_TO_RAD, 0))
                    .mul(boneRot);
            if (bone.hasChild("head")) {
                ModelPart head = bone.getChild("head");
                setRotation(head, new Quaternionf(turn).mul(new Quaternionf().rotationZYX(head.zRot, head.yRot, head.xRot)));
            }
            if (bone.hasChild("left_shoulder")) {
                ModelPart shoulder = bone.getChild("left_shoulder");
                setRotation(shoulder, new Quaternionf(turn).mul(new Quaternionf().rotationZYX(shoulder.zRot, shoulder.yRot, shoulder.xRot)));
            }
            if (bone.hasChild("right_shoulder")) {
                ModelPart shoulder = bone.getChild("right_shoulder");
                setRotation(shoulder, new Quaternionf(turn).mul(new Quaternionf().rotationZYX(shoulder.zRot, shoulder.yRot, shoulder.xRot)));
            }
        }

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(skin.getTexture(TEXTURE_ID)));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, ARGB.white(Math.min(state.summon * 3, 1.0f)));
    }

    static class MandomState {
        float time = Float.NaN;
        float dt;
        boolean fresh;
        float summon;
        boolean summoning;
        float rightGrip = 1;
        float leftGrip = 1;
        float lookYaw;
        float lookPitch;
        @Nullable
        LivingEntity target;
        int targetTick = Integer.MIN_VALUE;
    }
}