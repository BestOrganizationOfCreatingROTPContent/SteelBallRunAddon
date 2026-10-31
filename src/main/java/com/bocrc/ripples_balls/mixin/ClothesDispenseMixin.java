package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.github.standobyte.jojo.mechanics.clothes.ClothesItem$1")
public class ClothesDispenseMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$justDropHorseClothes(BlockSource source, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (!AddonItems.isHorseClothes(stack)) return;
        DefaultDispenseItemBehavior.spawnItem(source.level(), stack.split(1), 6, source.state().getValue(DispenserBlock.FACING), DispenserBlock.getDispensePosition(source));
        cir.setReturnValue(stack);
    }
}