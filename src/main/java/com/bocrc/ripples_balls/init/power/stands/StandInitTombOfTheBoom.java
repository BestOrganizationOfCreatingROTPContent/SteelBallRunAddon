package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.TombOfTheBoomPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitTombOfTheBoom {
    @ApiStatus.Internal
    public static TombOfTheBoomPowerType create(ResourceLocation id) {
        return new TombOfTheBoomPowerType(
                new StandStats.Builder()
                        .power(5)
                        .speed(8)
                        .range(6.5, 10)
                        .durability(11)
                        .precision(8)
                        .build(),

                new MovesetBuilder()
                        .addAbility("magnify_particles", AddonStandAbilities.MAGNIFY_PARTICLES)

                        .makeControlScheme("hotbar")
                        .bind("magnify_particles", InputMethod.CLICK, InputKey.RMB)
                        .finalizeControlScheme()

                        .addSkill(StandUnlockableSkill.startingAbility("magnify_particles"))
                        .addHumanoidStandStuff()
                , id)
                .discTooltipWIP()
                .init(stand -> stand.discStoryPartPriority = 15);
    }
}
