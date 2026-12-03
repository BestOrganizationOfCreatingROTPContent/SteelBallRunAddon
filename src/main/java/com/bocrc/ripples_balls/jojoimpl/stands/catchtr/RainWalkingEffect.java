package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class RainWalkingEffect extends StandEffectInstance {


    public RainWalkingEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void start() {

    }

    @Override
    protected void tick() {
        if(userPower != null){
            if(getStandUser() instanceof Player player){

                userPower.consumeStamina(1 + userPower.getPowerType().getStaminaRegen(userPower), true);
                userPower.addExp(.0001F);
                if(!level.isClientSide && (userPower.getStamina() < 2 || !CatchTheAbility.isInRain(player) || !userPower.isSummoned())){
                    userPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_WALKING.get()).forEach(RainWalkingEffect::remove);
                    player.getAbilities().flying = false;
                    if(!player.isCreative() && !player.isSpectator()) player.getAbilities().mayfly = false;
                    this.remove();
                    return;
                }

                player.getAbilities().flying = true;
                player.getAbilities().mayfly = true;
            }
        }

    }

    @Override
    protected void stop() {
        if(getStandUser() instanceof Player player){
            player.getAbilities().flying = false;
            if(!player.isCreative() && !player.isSpectator()) player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
        }
    }

    @Override
    public void remove() {
        if(getStandUser() instanceof Player player){
            player.getAbilities().flying = false;
            if(!player.isCreative() && !player.isSpectator()) player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
        }
        super.remove();

    }
}
