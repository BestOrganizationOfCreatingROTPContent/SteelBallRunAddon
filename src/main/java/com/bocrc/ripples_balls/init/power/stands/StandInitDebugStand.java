package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.DebugPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitDebugStand {
    @ApiStatus.Internal
    public static DebugPowerType create(ResourceLocation id) {
        return new DebugPowerType(
                new StandStats.Builder()
                        .power(19)
                        .speed(19)
                        .range(2, 2)
                        .durability(19)
                        .precision(19)
                        .build(),

                new MovesetBuilder()
                        .addAbility("placeholder", AddonStandAbilities._PLACEHOLDER)
                        .withBind(InputMethod.CLICK, InputKey.LMB)
                        .addAbility("test_zip_unzip", AddonStandAbilities.TEST_ZIP_UNZIP)
                        .withBind(InputMethod.CLICK, InputKey.RMB)
                , id)
                .discTooltipExperimental();
    }
}
