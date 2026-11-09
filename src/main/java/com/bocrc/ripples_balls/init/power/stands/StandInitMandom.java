package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.MandomPowerType;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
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
                        .makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)

                        .addAbility("time_rewind", AddonStandAbilities.REWIND)
                        .inHotbar(0, InputMethod.CLICK)
                        .addSkill(StandUnlockableSkill.startingAbility("time_rewind")),

                id)
                .init(stand -> stand.discStoryPartPriority = 34);
    }
}