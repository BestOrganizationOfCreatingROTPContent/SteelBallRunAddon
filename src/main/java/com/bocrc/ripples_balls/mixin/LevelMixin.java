package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Inject(method = "getBlockState", at = @At("RETURN"), cancellable = true, require = 1)
    private void ripples_balls$structureBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        Level self = (Level) (Object) this;
        if (!self.isClientSide()) cir.setReturnValue(StructureEntity.overrideState(self, pos, cir.getReturnValue()));
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", at = @At("HEAD"))
    private void registerBlockChange(BlockPos pos, BlockState newState, int flags, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof ServerLevel serverLevel)) {
            return;
        }

        MinecraftServer server = serverLevel.getServer();
        if (server == null || !server.isSameThread()) {
            return;
        }

        RewindContext context = RewindContext.get(serverLevel);
        if (context.isRewinding() || !context.isTracked(pos)) {
            return;
        }

        BlockState oldState = serverLevel.getBlockState(pos);
        if (Objects.equals(oldState, newState)) {
            return;
        }

        context.captureBlockChange(serverLevel, pos, oldState);
    }
}