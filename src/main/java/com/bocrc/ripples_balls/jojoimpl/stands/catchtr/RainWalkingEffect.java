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
        //RipplesAddon.getLogger().debug("?? {}",getStandUser().serializeNBT(level.registryAccess()));

        if(userPower != null){
            if(getStandUser() instanceof Player player){

                userPower.consumeStamina(1,true);

                RipplesAddon.getLogger().debug("why?!!? {} {} {} {}",level.isClientSide, userPower.getStamina() < 2,!level.isRainingAt(player.blockPosition()), !userPower.isSummoned() );
                if(userPower.getStamina() < 2 || !level.isRainingAt(player.blockPosition()) || !userPower.isSummoned()){
                    userPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_WALKING.get()).forEach(RainWalkingEffect::remove);
                    player.getAbilities().flying = false;
                    player.getAbilities().mayfly = false;
                    this.remove();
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
            player.getAbilities().mayfly = false;
        }
    }

    @Override
    public void remove() {
        if(getStandUser() instanceof Player player){
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
        }
        super.remove();

    }
}
