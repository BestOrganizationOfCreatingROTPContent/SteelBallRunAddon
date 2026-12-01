package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.util.OOPMoment;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.ai.behavior.GiveGiftToHero;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(GiveGiftToHero.class)
public class GiveGiftToHeroMixin {
    @ModifyReturnValue(method = "getItemToThrow", at = @At("RETURN"))
    private List<ItemStack> replaceGiftItem(List<ItemStack> original) {
        if (!original.isEmpty()) {
            if (OOPMoment.RANDOM.nextFloat() < 0.05f) {
                original = List.of(new ItemStack(AddonItems.SAINTS_RIGHT_ARM.get()));
            }
        }
        return original;
    }
}
