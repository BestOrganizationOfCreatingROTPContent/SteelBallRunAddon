package com.bocrc.ripples_balls.mixin.client.item_rotation;

import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void renderRotating(ItemStack itemStack, ItemDisplayContext displayContext, boolean leftHand, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, BakedModel p_model, CallbackInfo ci){
        if (!itemStack.isEmpty() && itemStack.get(AddonItemDataComponents.SPIN_CHARGE.get()) != null && itemStack.getItem() != AddonItems.STEEL_BALL.get()) {
            ItemSpinCharge spinCharge = itemStack.get(AddonItemDataComponents.SPIN_CHARGE.get());
            if (!Minecraft.getInstance().isPaused() && !Minecraft.getInstance().level.tickRateManager().isFrozen()){
                spinCharge.updateRotation();
            }
            float rotation = spinCharge.getRotationDegrees();
            boolean inHand = displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
            poseStack.rotateAround(inHand ? Axis.XP.rotationDegrees(rotation) : Axis.ZP.rotationDegrees(rotation), 0, 0.135F, 0);
        }
    }
}
