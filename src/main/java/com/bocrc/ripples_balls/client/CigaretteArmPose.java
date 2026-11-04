package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.item.CigaretteItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CigaretteArmPose implements IClientItemExtensions {
    private static boolean isSmoking(LivingEntity entity) {
        return entity.isUsingItem() && entity.getUseItem().getItem() instanceof CigaretteItem;
    }

    private static HumanoidArm smokingArm(LivingEntity entity) {
        return entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
    }

    private static float raiseAmount(LivingEntity entity, float time) {
        if (!isSmoking(entity)) return 0;
        return Mth.sin(Math.min((entity.getTicksUsingItem() + time - entity.tickCount) / 7, 1) * Mth.HALF_PI);
    }

    public static void poseInHand(PoseStack poseStack, LivingEntity entity, ItemStack stack, HumanoidArm arm) {
        if (!(stack.getItem() instanceof CigaretteItem)) return;
        float time = entity.tickCount + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        float raise = smokingArm(entity) == arm ? raiseAmount(entity, time) : 0;
        boolean right = arm == HumanoidArm.RIGHT;

        poseStack.translate(Mth.lerp(raise, 0, right ? -2.36f : 2.36f) / 16, Mth.lerp(raise, 2.5f, -1.52f) / 16, Mth.lerp(raise, 1, 1.37f) / 16);
        poseStack.mulPose(new Quaternionf().rotationXYZ(0, 0, Mth.HALF_PI)
                .slerp(new Quaternionf().rotationXYZ(0, (right ? 51 : 129) * Mth.DEG_TO_RAD, -18.6f * Mth.DEG_TO_RAD), raise));
    }

    public static void poseArm(HumanoidModel<?> model, LivingEntity entity, float ageInTicks) {
        if (ageInTicks == 0) return;
        float raise = raiseAmount(entity, ageInTicks);
        if (raise <= 0) return;

        boolean right = smokingArm(entity) == HumanoidArm.RIGHT;
        ModelPart arm = right ? model.rightArm : model.leftArm;
        float side = right ? -1 : 1;

        Vector3f hand = new Vector3f(side * 2.5f, -2.2f, -8.4f)
                .rotate(new Quaternionf().rotationZYX(model.head.zRot, model.head.yRot, model.head.xRot))
                .add(model.head.x, model.head.y, model.head.z)
                .sub(arm.x + side, arm.y, arm.z)
                .normalize();
        float xRot = -(float) Math.acos(hand.y);
        float yRot = (float) Mth.atan2(-hand.x, -hand.z);

        arm.xRot = Mth.lerp(raise, arm.xRot, xRot);
        arm.yRot = Mth.lerp(raise, arm.yRot, yRot);
        arm.zRot = Mth.lerp(raise, arm.zRot, 0);
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
        float raise = raiseAmount(player, player.tickCount + partialTick);
        if (raise <= 0 || smokingArm(player) != arm) return false;

        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(side * Mth.lerp(raise, 0.56f, 0.2f), Mth.lerp(raise, -0.52f, -0.42f) + equipProcess * -0.6f, Mth.lerp(raise, -0.72f, -0.62f));
        return true;
    }
}