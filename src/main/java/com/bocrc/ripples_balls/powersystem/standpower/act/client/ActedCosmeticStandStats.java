package com.bocrc.ripples_balls.powersystem.standpower.act.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.ui.StandStatsRenderer;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.network.chat.Component;

public class ActedCosmeticStandStats extends StandStatsRenderer.CosmeticStandStats {
    public float statConvertedValue(StandStatsRenderer.HexagonStandStat stat, StandPower standData, StandStats stats, float statLeveling) {
        if (standData.getPowerType() instanceof ActedStandType actedStandType){
            int act = standData.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct();
            StandStats actStats = actedStandType.getActStats(act);
            return super.statConvertedValue(stat, standData, actStats, statLeveling);
        }
        return super.statConvertedValue(stat, standData, stats, statLeveling);
    }

    public Component standName(StandPower standData) {
        if (standData.getPowerType() instanceof ActedStandType){
            int act = standData.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).getCurrentAct();
            return standData.getName().copy().append(" ACT " + (act + 1));
        }
        return standData.getName();
    }
}
