package com.bocrc.ripples_balls.mixin.client;

import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.HumanoidClothesModel;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HumanoidClothesModel.class, remap = false)
public class HumanoidClothesModelMixin {
    @Inject(method = "poseClothes", at = @At("TAIL"), remap = false)
    private void ripples_balls$hideWithPlayerParts(HumanoidModel<?> originalModel, CallbackInfo ci) {
        if (!FirstPersonRender.isRenderingFirstPersonAnim) return;

        HumanoidClothesModel clothes = (HumanoidClothesModel) (Object) this;
        clothes.body.visible &= originalModel.body.visible;
        clothes.leftLeg.visible &= originalModel.leftLeg.visible;
        clothes.rightLeg.visible &= originalModel.rightLeg.visible;
        clothes.leftArm.visible &= originalModel.leftArm.visible;
        clothes.leftArmSlim.visible &= originalModel.leftArm.visible;
        clothes.rightArm.visible &= originalModel.rightArm.visible;
        clothes.rightArmSlim.visible &= originalModel.rightArm.visible;
    }
}