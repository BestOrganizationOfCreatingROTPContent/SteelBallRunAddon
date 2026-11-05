package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Shadow
    public abstract ItemStack getItem();

    @Inject(method = "tick", at = @At("TAIL"))
    private void tickSpinCharge(CallbackInfo ci) {
        ItemEntity itemEntity = (ItemEntity) (Object) this;
        ItemStack stack = getItem();
        if (ItemSpinCharge.tick(stack, itemEntity.level())) {
            itemEntity.setItem(stack.copy());
        }
    }
}
