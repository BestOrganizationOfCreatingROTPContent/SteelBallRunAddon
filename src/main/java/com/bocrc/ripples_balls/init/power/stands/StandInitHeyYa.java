package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.powersystem.standpower.type.HeyYaPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitHeyYa {
    @ApiStatus.Internal
    public static HeyYaPowerType create(ResourceLocation id) {
        return new HeyYaPowerType(
                new StandStats.Builder()
                        .power(1)
                        .speed(1)
                        .range(0,1)
                        .durability(13)
                        .precision(5)
                        .build(),

                new MovesetBuilder()
                    .addSkill(StandUnlockableSkill.startingAbility("hey_ya_luck"))
                ,id)
                .init(stand -> stand.discStoryPartPriority = 9);
    }
}
