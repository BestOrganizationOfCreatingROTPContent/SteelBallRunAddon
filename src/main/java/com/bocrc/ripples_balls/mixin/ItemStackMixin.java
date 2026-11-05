package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void tickSpinCharge(Level level, Entity entity, int inventorySlot, boolean isCurrentItem, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        ItemSpinCharge.tick(stack, level);
    }
}
