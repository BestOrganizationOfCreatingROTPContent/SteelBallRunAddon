package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.entityanim.PreFrameEntityAnimCalc;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PreFrameEntityAnimCalc.class, remap = false)
public class PreFrameEntityAnimCalcMixin {
    @Inject(method = "getStandAnim", at = @At("HEAD"), cancellable = true)
    private static void getActedStandAnim(StandSkin skin, ActionAnimIdentifier animId, ActionAnimIdentifier curIdleAnim, CallbackInfoReturnable<RotpAnimDefinition.AnimWithId> cir){
        Minecraft mc = Minecraft.getInstance();
        StandPower standPower = StandPower.get(mc.player);
        if (standPower != null && standPower.getPowerType() instanceof ActedStandType){
            int act = standPower.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct() + 1;
            ResourceLocation modelId = skin.standTypeId.withSuffix("_act" + act);
            RotpAnimDefinition anim = skin.getAnimation(modelId, anims -> anims.getNamedAnim(animId));
            if (anim == null) {
                anim = skin.getAnimation(modelId, anims -> anims.getNamedAnim(curIdleAnim));
                if (anim != null) {
                    cir.setReturnValue(RotpAnimDefinition.AnimWithId.with(curIdleAnim, anim));
                }
                cir.setReturnValue(RotpAnimDefinition.AnimWithId.with(null, null));
            }
            cir.setReturnValue(RotpAnimDefinition.AnimWithId.with(animId, anim));
        }
    }
}
