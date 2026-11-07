package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void ripples_balls$mandomFallStart(CallbackInfo ci) {
        if (!((FallingBlockEntity) (Object) this).level().isClientSide()) {
            RewindContext._fallingBlock = (FallingBlockEntity) (Object) this;
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void ripples_balls$mandomFallEnd(CallbackInfo ci) {
        RewindContext._fallingBlock = null;
    }
}
