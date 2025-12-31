package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.MeatMaskItem;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.MeatMaskComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {


    @Inject(method = "getVisibilityPercent", at=@At("RETURN"),cancellable = true)
    private void onMaskUse(Entity entity, CallbackInfoReturnable<Double> cir){
        ItemStack itemStack =  this.getItemBySlot(EquipmentSlot.HEAD);
        double prev = cir.getReturnValue();
        if(itemStack.get(SteelComponents.MEAT_MASK) != null ){
            MeatMaskComponent data = itemStack.get(SteelComponents.MEAT_MASK);
            if(data.isHostile()){
                prev *= .05;
            }
        }
        cir.setReturnValue(prev);
    }

    @Shadow
    public abstract ItemStack getItemBySlot(EquipmentSlot slot);
}
