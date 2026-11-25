package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "tickBlock", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$noHiddenBlockTick(BlockPos pos, Block block, CallbackInfo ci) {
        if (StructureEntity.isHiddenBlock((ServerLevel) (Object) this, pos)) ci.cancel();
    }

    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$noHiddenFluidTick(BlockPos pos, Fluid fluid, CallbackInfo ci) {
        if (StructureEntity.isHiddenBlock((ServerLevel) (Object) this, pos)) ci.cancel();
    }

    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void ripples_balls$mandomFreshEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        RewindContext.get((ServerLevel) (Object) this).onFreshEntity((ServerLevel) (Object) this, entity);
    }
}
