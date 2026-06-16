package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.powersystem.standpower.type.TombOfTheBoomPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitTombOfTheBoom {
    @ApiStatus.Internal
    public static TombOfTheBoomPowerType create(ResourceLocation id) {
        return new TombOfTheBoomPowerType(
                new StandStats.Builder()
                        .power(5)
                        .speed(8)
                        .range(10, 10)
                        .durability(11)
                        .precision(8)
                        .build(),

                new MovesetBuilder()
                        .addHumanoidStandStuff()

        ,id).discTooltipWIP();
    }
}
