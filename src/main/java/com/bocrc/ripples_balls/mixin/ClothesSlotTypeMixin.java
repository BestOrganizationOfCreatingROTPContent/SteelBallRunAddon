package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClothesSlotType.class)
public class ClothesSlotTypeMixin {
    @Inject(method = "canEquip", at = @At("HEAD"), cancellable = true)
    private static void ripples_balls$noHorseClothesInPlayerSlots(ItemStack item, ClothesSlotType slot, CallbackInfoReturnable<Boolean> cir) {
        if (AddonItems.isHorseClothes(item)) {
            cir.setReturnValue(false);
        }
    }
}
