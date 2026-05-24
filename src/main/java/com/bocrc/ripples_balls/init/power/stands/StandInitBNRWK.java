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
                        .power(0)
                        .speed(0)
                        .range(0, 0)
                        .durability(0)
                        .precision(0)
                        .build(),

                new MovesetBuilder()
                        .addAbility("placeholder", AddonStandAbilities.BNRWK_BOMB)
                        .withBind(InputMethod.CLICK, InputKey.RMB)
                        .addAbility("placeholder2", AddonStandAbilities.BNRWK_ITEM_BOMB)
                        .withBind(InputMethod.CLICK, InputKey.LMB)
                , id)
                .discTooltipExperimental();
    }
}
