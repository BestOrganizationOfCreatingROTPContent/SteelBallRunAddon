package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class RainHealthEffect extends StandEffectInstance {

    public RainHealthEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        removeOnUserDeath = true;
    }

    @Override
    protected void start() {
        LivingEntity user = getStandUser();
        if( user != null){
            float health = user.getMaxHealth()-user.getHealth();
            user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,MobEffectInstance.INFINITE_DURATION,(int)Math.max(0,Math.floor(health/4))));
        }
    }

    @Override
    protected void tick() {
        LivingEntity user = getStandUser();
        if(user == null || userPower == null || level.isClientSide()) return;
        boolean rainStopped = !level.isRainingAt(user.blockPosition());
        if(rainStopped || !userPower.isSummoned()){
            user.removeEffect(MobEffects.ABSORPTION);
            this.remove();
            if(rainStopped && user.isAlive()){
                user.kill();
            }
        }
    }

    @Override
    protected void stop() {


    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt) {
        super.writeAdditionalSaveData(nbt);
    }
}
