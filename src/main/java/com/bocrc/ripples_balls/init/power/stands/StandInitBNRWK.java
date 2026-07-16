package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.BNRWKPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.resources.ResourceLocation;

public class StandInitBNRWK {
    public static BNRWKPowerType create(ResourceLocation id) {
        return new BNRWKPowerType(
                new StandStats.Builder()
                        .power(13)
                        .speed(9)
                        .range(7, 10)
                        .durability(13)
                        .precision(3)
                        .build(),

                new MovesetBuilder()
                        .addHumanoidStandStuff()
                        .addAbility("place_bomb", AddonStandAbilities.BNRWK_BOMB)
                        .withBind(InputMethod.CLICK, InputKey.RMB)
                        .addAbility("place_item_bomb", AddonStandAbilities.BNRWK_ITEM_BOMB)
                        .withBind(InputMethod.CLICK, InputKey.LMB)
                , id)
                .discTooltipWIP()
                .init(stand -> stand.discStoryPartPriority = 23);
    }
}
