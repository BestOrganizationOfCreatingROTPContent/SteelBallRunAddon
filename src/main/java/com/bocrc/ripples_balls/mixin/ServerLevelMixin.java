package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void ripples_balls$mandomFreshEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        RewindContext.get((ServerLevel) (Object) this).onFreshEntity((ServerLevel) (Object) this, entity);
    }
}
