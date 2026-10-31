package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.UUID;

@Mixin(value = HurtByTargetGoal.class)
public abstract class HurtByTargetGoalMixin extends TargetGoal {
    public HurtByTargetGoalMixin(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }


    @Inject(method = "Lnet/minecraft/world/entity/ai/goal/target/HurtByTargetGoal;start()V", at = @At("HEAD"), cancellable = true)
    private void onStart(CallbackInfo ci){
        SoundInfo data = this.mob.getData(AddonDataAttachmentTypes.SOUNDS_WAE);
        if(data.isActive()){
            if(this.mob.getLastHurtByMob() instanceof  LivingEntity entity){
                Optional<UUID> optional = data.getOptionalOwnerUuid();
                if(optional.isPresent()){
                    if(optional.get().equals(entity.getUUID())){
                        this.stop();
                        ci.cancel();
                    }
                }
            }
        }
    }

    @Inject(method = "Lnet/minecraft/world/entity/ai/goal/target/HurtByTargetGoal;canUse()Z", at = @At("RETURN"),cancellable = true)
    private void onCanUse(CallbackInfoReturnable<Boolean> ci){
        LivingEntity livingentity = this.mob.getLastHurtByMob();
        if(livingentity != null){
            SoundInfo data = this.mob.getData(AddonDataAttachmentTypes.SOUNDS_WAE);
            if(data.isActive()){
                Optional<UUID> optional = data.getOptionalOwnerUuid();
                optional.ifPresent(uuid -> {
                    ci.setReturnValue(!livingentity.getUUID().equals(uuid));
                });
            }
        }
    }


}
