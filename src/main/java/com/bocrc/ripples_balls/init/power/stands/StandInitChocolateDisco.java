package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.ChocolateDiscoPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitChocolateDisco {
    @ApiStatus.Internal
    public static ChocolateDiscoPowerType create(ResourceLocation id) {
        return new ChocolateDiscoPowerType(
                new StandStats.Builder()
                        .power(0)
                        .speed(10)
                        .range(0, 25)
                        .durability(14)
                        .precision(14)
                        .build(),

                new MovesetBuilder()
                        .addAbility("cs_select_grid", AddonStandAbilities.CS_SELECT_GRID)
                        .withBind(InputMethod.CLICK, InputKey.MMB)

//                        .makeHotbar(0, InputKey.X, InputKey.C)
//                        .addAbility("cs_letter_a", AddonStandAbilities.CS_LETTER_A).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_b", AddonStandAbilities.CS_LETTER_B).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_c", AddonStandAbilities.CS_LETTER_C).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_d", AddonStandAbilities.CS_LETTER_D).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_e", AddonStandAbilities.CS_LETTER_E).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_f", AddonStandAbilities.CS_LETTER_F).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_g", AddonStandAbilities.CS_LETTER_G).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_h", AddonStandAbilities.CS_LETTER_H).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_i", AddonStandAbilities.CS_LETTER_I).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_j", AddonStandAbilities.CS_LETTER_J).inHotbar(0, InputMethod.CLICK)
//                        .addAbility("cs_letter_k", AddonStandAbilities.CS_LETTER_K).inHotbar(0, InputMethod.CLICK)
//
//                        .makeHotbar(1, InputKey.V, InputKey.B)
//                        .addAbility("cs_number_1", AddonStandAbilities.CS_NUMBER_1).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_2", AddonStandAbilities.CS_NUMBER_2).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_3", AddonStandAbilities.CS_NUMBER_3).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_4", AddonStandAbilities.CS_NUMBER_4).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_5", AddonStandAbilities.CS_NUMBER_5).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_6", AddonStandAbilities.CS_NUMBER_6).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_7", AddonStandAbilities.CS_NUMBER_7).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_8", AddonStandAbilities.CS_NUMBER_8).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_9", AddonStandAbilities.CS_NUMBER_9).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_10", AddonStandAbilities.CS_NUMBER_10).inHotbar(1, InputMethod.CLICK)
//                        .addAbility("cs_number_11", AddonStandAbilities.CS_NUMBER_11).inHotbar(1, InputMethod.CLICK)
                , id)
                .discTooltipWIP()
                .init(stand -> stand.discStoryPartPriority = 65);
    }
}