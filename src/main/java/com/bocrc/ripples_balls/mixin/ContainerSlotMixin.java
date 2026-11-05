package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Slot.class)
public class ContainerSlotMixin {

    @Shadow
    @Final
    public Container container;

    @Inject(method = "set", at = @At("TAIL"))
    private void resetSpinChargeInContainer(ItemStack stack, CallbackInfo ci) {
        if (!(container instanceof Inventory)) {
            ItemSpinCharge spinCharge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
            if (spinCharge != null) {
                spinCharge = spinCharge.copy();
                spinCharge.setSpinCharge(0);
                stack.set(AddonItemComponents.SPIN_CHARGE.get(), spinCharge);
                if (!(stack.getItem() instanceof SteelBallItem)) stack.remove(AddonItemComponents.SPIN_CHARGE.get());
            }
        }
    }

}
