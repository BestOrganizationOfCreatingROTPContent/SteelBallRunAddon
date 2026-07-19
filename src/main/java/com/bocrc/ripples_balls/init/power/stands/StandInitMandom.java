package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.MandomPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitMandom {
    @ApiStatus.Internal
    public static MandomPowerType create(ResourceLocation id) {
        return new MandomPowerType(
                new StandStats.Builder()
                        .power(0.0)
                        .speed(18.0)
                        .durability(1.0)
                        .precision(0.0)
                        .range(0,0)
                        .build(),

                new MovesetBuilder()
                        .makeHotbar(0, InputKey.X, InputKey.C)

                        .addAbility("time_rewind", AddonStandAbilities.REWIND)
                        .inHotbar(0, InputMethod.CLICK),

                id)
                .init(stand -> stand.discStoryPartPriority = 34);
    }
}