package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.powersystem.standpower.type.HeyYaPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitHeyYa {
    @ApiStatus.Internal
    public static HeyYaPowerType create(ResourceLocation id) {
        return new HeyYaPowerType(
                new StandStats.Builder()
                        .power(0)
                        .speed(10)
                        .range(0,0)
                        .durability(14)
                        .precision(5)
                        .build(),

                new MovesetBuilder(),
                id);
    }
}
