package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class ActedStandEntity extends StandEntity {
    public ActedStandEntity(EntityType<? extends ActedStandEntity> type, Level level) {
        super(type, level);
    }

    public int getAct(){
        return this.getUserPower().userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct();
    }

    public void setAct(int act){
        if (this.getUserPower() != null){
            this.getUserPower().userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).setCurrentAct(act);
            if (this.getUserPower().getPowerType() instanceof ActedStandType actedStandType){
                initStandStatsValues(actedStandType.getActStats(act));
            }
        }
    }

}
