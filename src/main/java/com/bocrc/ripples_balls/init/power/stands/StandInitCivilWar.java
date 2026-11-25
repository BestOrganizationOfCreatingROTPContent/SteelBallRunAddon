package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.CivilWarPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.WiredPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;

public class StandInitCivilWar {
    public static CivilWarPowerType create(ResourceLocation id) {
        return new CivilWarPowerType(
                /*
                 * "A" - 14+
                 * "B" - 11-14
                 * "C" - 8-11
                 * "D" - 5-8
                 * "E" - 0-5
                 * "∅" - 0
                 */
                new StandStats.Builder()
                        .power(0)
                        .speed(8)
                        .range(6, 10)
                        .durability(12)
                        .precision(8)
                        .build(),

                new MovesetBuilder()
                        .addHumanoidStandStuff()
                        .addAbility("civil_war_get_guilt", AddonStandAbilities.CIVIL_WAR_GET_GUILT)
                        .withBind(InputMethod.CLICK, InputKey.LMB)
                , id)
                .standDimensions(0.65f, 1.95f)
                .discTooltipWIP(true)
                .init(stand -> stand.discStoryPartPriority = 56);
    }
}
