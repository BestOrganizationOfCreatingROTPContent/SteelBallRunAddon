package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class ActedStandEntity extends StandEntity {
    public ActedStandEntity(EntityType<? extends ActedStandEntity> type, Level level) {
        super(type, level);
    }

    public int getAct(){
        return ActDataStandEffect.currentAct(this.getUserPower());
    }

    public void setAct(int act){
        ActDataStandEffect actData = ActDataStandEffect.get(this.getUserPower());
        if (actData != null){
            actData.setCurrentAct(act);
            if (this.getUserPower().getPowerType() instanceof ActedStandType actedStandType){
                initStandStatsValues(actedStandType.getActStats(act));
            }
        }
    }

//    @Override
//    public ResourceLocation getStandType() {
//        return getSkinByAct();
//    }

    private ResourceLocation getSkinByAct() {
        int act = getAct();
        return ResourceLocation.fromNamespaceAndPath(standId.getNamespace(), standId.getPath() + "_act" + (act+1));
    }

}
