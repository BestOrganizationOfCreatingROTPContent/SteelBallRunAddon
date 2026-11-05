package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MannequinEntity.class)
public class MannequinEntityMixin {
    @Inject(method = "interactAt", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$noHorseClothesOnMannequin(Player player, Vec3 vec, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (AddonItems.isHorseClothes(player.getItemInHand(hand))) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
