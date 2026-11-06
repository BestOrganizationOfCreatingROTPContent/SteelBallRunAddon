package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.TattooYouPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import net.minecraft.resources.ResourceLocation;

public class StandInitTattooYou {
    public static TattooYouPowerType create(ResourceLocation id) {
        return new TattooYouPowerType(
                null,
                new MovesetBuilder()
                        .addAbility("placeholder", AddonStandAbilities._PLACEHOLDER)
                        .withBind(InputMethod.CLICK, InputKey.LMB)
                , id)
                .discTooltipExperimental()
                .init(stand -> stand.discStoryPartPriority = 46);
    }
}
