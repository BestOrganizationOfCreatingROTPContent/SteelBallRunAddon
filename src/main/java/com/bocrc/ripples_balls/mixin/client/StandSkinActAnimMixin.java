package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = StandSkin.class, remap = false)
public class StandSkinActAnimMixin {
    @Inject(
            method = "getStandAnimation(Lcom/github/standobyte/jojo/powersystem/entityaction/ActionAnimIdentifier;)Lcom/github/standobyte/jojo/client/entityanim/RotpAnimDefinition;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$actStandAnim(ActionAnimIdentifier animId, CallbackInfoReturnable<RotpAnimDefinition> cir) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        StandPower standPower = StandPower.get(player);
        if (standPower == null || !(standPower.getPowerType() instanceof ActedStandType)) return;

        StandSkin self = (StandSkin) (Object) this;
        int act = standPower.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct() + 1;
        ResourceLocation modelId = self.standTypeId.withSuffix("_act" + act);
        RotpAnimDefinition anim = self.getAnimation(modelId, animId);
        if (anim != null) {
            cir.setReturnValue(anim);
        }
    }
}
