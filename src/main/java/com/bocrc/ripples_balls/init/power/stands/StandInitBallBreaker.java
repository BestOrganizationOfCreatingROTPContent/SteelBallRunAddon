package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.powersystem.standpower.type.BallBreakerPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.resources.ResourceLocation;

public class StandInitBallBreaker {
    public static BallBreakerPowerType create(ResourceLocation id) {
        return new BallBreakerPowerType(
                new StandStats.Builder()
                        /*
                         * "A" - 14+
                         * "B" - 11-14
                         * "C" - 8-11
                         * "D" - 5-8
                         * "E" - 0-5
                         * "∅" - 0
                         */

                        .power(14)
                        .speed(14)
                        .range(4, 4)
                        .durability(12)
                        .precision(9)
                        .build(),
                new MovesetBuilder()
//                .addAbility("shoot_nail", AddonStandAbilities.SHOOT_NAIL)
//                .addAbility("charge_nail_spin", AddonStandAbilities.CHARGE_NAIL_SPIN)
//                .makeControlScheme("hotbar")
//                .bind("shoot_nail", InputMethod.CLICK, InputKey.LMB)
//                .bind("charge_nail_spin", InputMethod.HOLD, InputKey.RMB)
                //.makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
//                .finalizeControlScheme()
                ,id)
                .discTooltipExperimental()
                .init(stand -> stand.discStoryPartPriority = 83);
    }
}
