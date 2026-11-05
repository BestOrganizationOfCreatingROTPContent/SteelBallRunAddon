package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.mechanics.clothes.ClothesItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClothesItem.class)
public class ClothesItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$noHorseClothesOnPlayer(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack item = player.getItemInHand(hand);
        if (AddonItems.isHorseClothes(item)) {
            cir.setReturnValue(InteractionResultHolder.pass(item));
        }
    }
}