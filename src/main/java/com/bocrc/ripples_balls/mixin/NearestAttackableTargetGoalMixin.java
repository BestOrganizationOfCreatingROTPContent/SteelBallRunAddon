package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.UUID;

@Mixin(value = NearestAttackableTargetGoal.class)
public abstract class NearestAttackableTargetGoalMixin <T extends LivingEntity> extends TargetGoal {
    @Shadow Class<T> targetType;
    @Shadow LivingEntity target;
    @Shadow
    TargetingConditions targetConditions;
    public NearestAttackableTargetGoalMixin(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Shadow abstract AABB getTargetSearchArea(double targetDistance);

    @Inject(method = "Lnet/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal;findTarget()V",at = @At("TAIL"),
    cancellable = true)
    private void onFindTarget(CallbackInfo ci){
        SoundInfo soundInfo = this.mob.getData(AddonDataAttachmentTypes.SOUNDS_WAE);
        Optional<UUID> optional = soundInfo.getOptionalOwnerUuid();
        if(soundInfo.isActive() && optional.isPresent()){
            if(!this.mob.level().isClientSide){
                ServerLevel level = (ServerLevel) this.mob.level();
                Entity entity = level.getEntity(optional.get());
                if(entity instanceof LivingEntity living){
                    int timeStamp1 = living.getLastHurtMobTimestamp();
                    int timeStamp2 = living.getLastHurtByMobTimestamp();
                    if(timeStamp1>timeStamp2){
                        LivingEntity hurt = living.getLastHurtMob();
                        if(hurt != null && hurt != this.mob){
                            this.target = hurt;
                            ci.cancel();
                            return;
                        }
                    }else {
                        LivingEntity hurt = living.getLastHurtByMob();
                        if(hurt != null && hurt != this.mob){
                            this.target = hurt;
                            ci.cancel();
                            return;
                        }
                    }

                }
            }
            if (this.targetType != Player.class && this.targetType != ServerPlayer.class) {
                this.target = this.mob.level().getNearestEntity(this.mob.level().getEntitiesOfClass(this.targetType,
                        this.getTargetSearchArea(this.getFollowDistance()), entity -> !entity.getUUID().equals(optional.get())),
                        this.targetConditions, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
            } else {
                Player player = this.mob.level().getNearestPlayer(this.targetConditions, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
                if(player != null){
                    if(!player.getUUID().equals(optional.get())){
                        this.target = player;
                    }
                }
            }
            ci.cancel();
        }
    }

}