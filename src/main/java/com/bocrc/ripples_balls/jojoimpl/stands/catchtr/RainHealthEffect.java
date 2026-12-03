package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDamageType;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.world.damagesource.DamageSource;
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
    float plugged;

    public RainHealthEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        removeOnUserDeath = true;
    }

    @Override
    protected void start() {
        LivingEntity user = getStandUser();
        if( user != null){
            float health = user.getMaxHealth()-user.getHealth();
            int amplifier = (int)Math.max(0,Math.floor(health/4));
            plugged = (amplifier + 1) * 4;
            user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,MobEffectInstance.INFINITE_DURATION,amplifier));
        }
    }

    @Override
    protected void tick() {
        LivingEntity user = getStandUser();
        if(user == null || userPower == null || level.isClientSide()) return;
        boolean rainStopped = !CatchTheAbility.isInRain(user);
        if(rainStopped || !userPower.isSummoned()){
            this.remove();
            if(rainStopped && user.isAlive()){
                user.removeEffect(MobEffects.ABSORPTION);
                user.invulnerableTime = 0;
                user.hurt(new DamageSource(DamageUtil.type(level, AddonDamageType.RAIN)), plugged * .75F);
            }
        }
    }

    @Override
    protected void stop() {
        LivingEntity user = getStandUser();
        if(user != null && !level.isClientSide()) {
            user.removeEffect(MobEffects.ABSORPTION);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        plugged = nbt.getFloat("Plugged");
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt) {
        super.writeAdditionalSaveData(nbt);
        nbt.putFloat("Plugged", plugged);
    }
}
