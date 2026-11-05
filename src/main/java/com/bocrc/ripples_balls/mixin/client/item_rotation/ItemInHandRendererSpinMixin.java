package com.bocrc.ripples_balls.mixin.client.item_rotation;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererSpinMixin {

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean ripples_balls$matchesIgnoringSpin(ItemStack stack, ItemStack other) {
        if (ItemStack.matches(stack, other)) return true;
        if (!stack.has(AddonItemComponents.SPIN_CHARGE.get()) || !other.has(AddonItemComponents.SPIN_CHARGE.get())) return false;
        ItemStack withoutSpin = stack.copy();
        ItemStack otherWithoutSpin = other.copy();
        withoutSpin.remove(AddonItemComponents.SPIN_CHARGE.get());
        otherWithoutSpin.remove(AddonItemComponents.SPIN_CHARGE.get());
        return ItemStack.matches(withoutSpin, otherWithoutSpin);
    }
}
