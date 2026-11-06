package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailBarrageAbility;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

public class TuskBarrageArmsLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private static final Random RANDOM = new Random();
    private static final Map<LivingEntity, BarrageArms> barrageArms = new WeakHashMap<>();

    public TuskBarrageArmsLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }


    private static class Swing {
        HumanoidArm side;
        float startTick;
        float up = (RANDOM.nextFloat() - 0.5f) * 6;
        float out = RANDOM.nextFloat() * 3;
        float front = RANDOM.nextFloat() * 3;
        float zRot = (RANDOM.nextFloat() - 0.5F) * .6f;

        Swing(HumanoidArm side, float startTick) {
            this.side = side;
            this.startTick = startTick;
        }
    }

    private static class BarrageArms {
        List<Swing> swings = new ArrayList<>();
        float lastSpawnTick = -1;
        HumanoidArm nextSide = HumanoidArm.RIGHT;
    }



    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {

        if (entity.isInvisible()) return;
        float now = entity.tickCount + partialTick;
        boolean barraging = StandPower.get(entity) != null && StandPower.get(entity).getSummonedStandEntity() != null
                && LivingComponentAction.getCurEntityAction(StandPower.get(entity).getSummonedStandEntity()) instanceof NailBarrageAbility.NailBarrage
                && LivingComponentAction.getCurEntityAction(StandPower.get(entity).getSummonedStandEntity()).getPhase() == ActionPhase.PERFORM;
        if (barraging) {
            if (!barrageArms.containsKey(entity)) {
                barrageArms.put(entity, new BarrageArms());
            }
            BarrageArms arms = barrageArms.get(entity);
            if (arms.lastSpawnTick < 0 || now < arms.lastSpawnTick || now - arms.lastSpawnTick > 3) {
                arms.lastSpawnTick = now;
            }
            while (now - arms.lastSpawnTick >= 0.5f) {
                arms.lastSpawnTick += 0.5f;
                arms.swings.add(new Swing(arms.nextSide, arms.lastSpawnTick));
                arms.nextSide = arms.nextSide.getOpposite();
            }
        }
        if (!barrageArms.containsKey(entity)) return;

        barrageArms.get(entity).swings.removeIf(swing -> now < swing.startTick || now - swing.startTick >= 3);
        if (barrageArms.get(entity).swings.isEmpty()) {
            if (!barraging) {
                barrageArms.remove(entity);
            }
            return;
        }

        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
        Vector3f look = new Vector3f(0, 0, -1).rotateX(headPitch * Mth.DEG_TO_RAD).rotateY(netHeadYaw * Mth.DEG_TO_RAD);
        for (Swing swing : barrageArms.get(entity).swings) {
            if (!LivingBodyPartsData.hasPart(entity, BodyPartType.fromArm(swing.side))) continue;
            float amount = Mth.sin((now - swing.startTick) / 3 * Mth.PI);
            float sign = swing.side == HumanoidArm.RIGHT ? -1 : 1;
            int color = FastColor.ARGB32.color((int) (150 * amount), 0xFFFFFF);
            ModelPart arm = swing.side == HumanoidArm.RIGHT ? getParentModel().rightArm : getParentModel().leftArm;

            PartPose armPose = arm.storePose();
            boolean armVisible = arm.visible;
            arm.x = sign * (5 + swing.out) + look.x * (swing.front + 5 * amount);
            arm.y = 2 + swing.up + look.y * (swing.front + 5 * amount);
            arm.z = look.z * (swing.front + 5 * amount);
            arm.xRot = headPitch * Mth.DEG_TO_RAD - Mth.HALF_PI;
            arm.yRot = netHeadYaw * Mth.DEG_TO_RAD;
            arm.zRot = sign * swing.zRot * amount;
            arm.visible = true;
            arm.render(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, color);

            if (getParentModel() instanceof PlayerModel<?>) {
                ModelPart sleeve = swing.side == HumanoidArm.RIGHT ? ((PlayerModel<?>) getParentModel()).rightSleeve : ((PlayerModel<?>) getParentModel()).leftSleeve;
                PartPose sleevePose = sleeve.storePose();
                boolean sleeveVisible = sleeve.visible;
                sleeve.copyFrom(arm);
                sleeve.visible = true;
                sleeve.render(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, color);
                sleeve.loadPose(sleevePose);
                sleeve.visible = sleeveVisible;
            }

            arm.loadPose(armPose);
            arm.visible = armVisible;
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity,
                                      LivingEntityRenderer<?, ?> entityRenderer, float partialTick) {

    }

}
