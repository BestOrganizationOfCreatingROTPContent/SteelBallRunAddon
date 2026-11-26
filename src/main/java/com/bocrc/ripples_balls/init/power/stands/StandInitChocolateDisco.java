package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.ChocolateDiscoPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitChocolateDisco {
    @ApiStatus.Internal
    public static ChocolateDiscoPowerType create(ResourceLocation id) {
        return new ChocolateDiscoPowerType(
                new StandStats.Builder()
                        .power(0)
                        .speed(10)
                        .range(0, 20)
                        .durability(11)
                        .precision(14)
                        .build(),

                new MovesetBuilder()
                        .addAbility("cs_select_grid", AddonStandAbilities.CS_SELECT_GRID)
                        .withBind(InputMethod.HOLD, InputKey.MMB)
                        .addAbility("cs_select_entity", AddonStandAbilities.CS_SELECT_ENTITY)
                        .withBind(InputMethod.HOLD, InputKey.MMB.withModifier(InputKey.Modifier.CONTROL))

                        .addSkill(StandUnlockableSkill.startingAbility("cs_select_grid"))
                        .addSkill(StandUnlockableSkill.startingAbility("cs_select_entity").prerequisiteSkill("cs_select_grid"))
                , id)
                .init(stand -> stand.discStoryPartPriority = 65);
    }
}
