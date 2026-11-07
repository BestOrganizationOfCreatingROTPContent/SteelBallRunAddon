package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Inject(method = "getBlockState", at = @At("RETURN"), cancellable = true, require = 1)
    private void ripples_balls$structureBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        Level self = (Level) (Object) this;
        if (!self.isClientSide()) cir.setReturnValue(StructureEntity.overrideState(self, pos, cir.getReturnValue()));
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"))
    private void ripples_balls$mandomBlockChange(BlockPos pos, BlockState newState, int flags, int recursionLeft, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerLevel serverLevel && serverLevel.getServer() != null && serverLevel.getServer().isSameThread()
                && !serverLevel.isOutsideBuildHeight(pos)) {
            RewindContext.get(serverLevel).onBlockChange(serverLevel, pos, newState);
        }
    }
}