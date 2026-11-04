package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "isInWall", at = @At("HEAD"), cancellable = true, require = 1)
    private void ripples_balls$noSuffocationInStructure(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        Vec3 eye = self.getEyePosition();
        if (!StructureEntity.getIn(self.level(), new AABB(eye, eye).inflate(0.1)).isEmpty()) cir.setReturnValue(false);
    }
}
