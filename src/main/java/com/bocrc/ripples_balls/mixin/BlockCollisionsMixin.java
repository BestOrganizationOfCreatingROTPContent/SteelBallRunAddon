package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockCollisions.class)
public class BlockCollisionsMixin {
    @Shadow
    @Final
    private CollisionGetter collisionGetter;

    @Redirect(method = "computeNext", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"), require = 1)
    private BlockState ripples_balls$structureBlockState(BlockGetter getter, BlockPos pos) {
        BlockState state = getter.getBlockState(pos);
        return collisionGetter instanceof Level level ? StructureEntity.overrideState(level, pos, state) : state;
    }
}
