package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Unique
    private static final String S_CLASS = MinecraftServer.class.getName();

    @Unique
    private static final String C_CLASS = LevelChunk.class.getName();

    @Unique
    private static String S_METHOD = "prepareLevels";

    @Unique
    private static final String C_METHOD = "postProcessGeneration";

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", at = @At("HEAD"))
    private void registerBlockChange(BlockPos pos, BlockState newState, int flags, CallbackInfoReturnable<Boolean> cir) {
        Level world = (Level) (Object) this;
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockState oldState = world.getBlockState(pos);
        if (Objects.equals(oldState, newState)) {
            return;
        }

        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            String className = element.getClassName();
            String methodName = element.getMethodName();
            if (S_CLASS.equals(className) && S_METHOD.equals(methodName)
                    || C_CLASS.equals(className) && C_METHOD.equals(methodName)) {
                return;
            }
        }

        RewindContext context = RewindContext.get(serverLevel);
        if (!context.isRewinding()) {
            context.captureBlockChange(serverLevel, pos, oldState);
        }
    }
}