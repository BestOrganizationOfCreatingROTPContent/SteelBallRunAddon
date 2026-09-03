package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class RainHealthEffect extends StandEffectInstance {


    public RainHealthEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void start() {
        LivingEntity user = getStandUser();
        if( user != null){
            float health = user.getMaxHealth() -user.getHealth();
            user.setAbsorptionAmount(health);
        }
    }

    @Override
    protected void tick() {
        LivingEntity user = getStandUser();
        if(user != null){

        }
    }

    @Override
    protected void stop() {

    }

    @Override
    public void remove() {
        super.remove();
    }
}
