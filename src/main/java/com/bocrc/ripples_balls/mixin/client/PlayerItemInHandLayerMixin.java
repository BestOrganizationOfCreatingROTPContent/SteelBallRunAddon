package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.ReplacePlayerModelWithDino;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerItemInHandLayer.class)
public abstract class PlayerItemInHandLayerMixin {
    @Shadow
    @Final
    private ItemInHandRenderer itemInHandRenderer;

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$dinoSpyglassInPaw(LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext, HumanoidArm arm,
                                                 PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (!stack.is(Items.SPYGLASS) || !ReplacePlayerModelWithDino.usesDioSaurModel(ReplacePlayerModel.get(entity)))
            return;

        poseStack.pushPose();
        ((ArmedModel) ((RenderLayer<?, ?>) (Object) this).getParentModel()).translateToHand(arm, poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        boolean flag = arm == HumanoidArm.LEFT;
        poseStack.translate((float) (flag ? -1 : 1) / 16.0F, 0.125F, -0.625F);
        this.itemInHandRenderer.renderItem(entity, stack, displayContext, flag, poseStack, buffer, packedLight);
        poseStack.popPose();
        ci.cancel();
    }
}
