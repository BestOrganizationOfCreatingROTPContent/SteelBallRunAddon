package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitTwentyCenturyBoy {
    @ApiStatus.Internal
    public static TwentyCenturyBoyPowerType create(ResourceLocation id) {
        return new TwentyCenturyBoyPowerType(
                new StandStats.Builder()
                        .power(0)
                        .speed(10)
                        .range(0,0)
                        .durability(14)
                        .precision(5)
                        .build(),

                new MovesetBuilder()
                        .addAbility("give_spin", AddonStandAbilities._PLACEHOLDER)
                        .withBind(InputMethod.CLICK, InputKey.C),
                AddonEntityTypes.TWENTY_CENTURY_BOY.get(),
                id)
                .discTooltipWIP();
    }
}
