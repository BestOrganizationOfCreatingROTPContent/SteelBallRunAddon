package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;

public class StandInitTusk {
    public static TuskPowerType create(ResourceLocation id) {
        return new TuskPowerType(
                new StandStats[]{
                new StandStats.Builder()
                        .power(3)
                        .speed(3)
                        .range(2, 2)
                        .durability(12)
                        .precision(3)
                        .build(),
                new StandStats.Builder()
                        .power(5)
                        .speed(5)
                        .range(5, 7)
                        .durability(10)
                        .precision(8)
                        .build(),
                new StandStats.Builder()
                        .power(7)
                        .speed(7)
                        .range(5, 7)
                        .durability(7)
                        .precision(10)
                        .build(),
                new StandStats.Builder()
                        .power(16)
                        .speed(14)
                        .range(8, 12)
                        .durability(16)
                        .precision(13)
                        .build()
                },
                new MovesetBuilder()
                .addAbility("shoot_nail", AddonStandAbilities.SHOOT_NAIL)
                .addAbility("charge_nail_spin", AddonStandAbilities.CHARGE_NAIL_SPIN)
                .addAbility("select_act_1", AddonStandAbilities.SELECT_ACT_1)
                .addAbility("select_act_2", AddonStandAbilities.SELECT_ACT_2)
                .addAbility("select_act_3", AddonStandAbilities.SELECT_ACT_3)
                .addAbility("select_act_4", AddonStandAbilities.SELECT_ACT_4)
                .makeControlScheme("hotbar")
                .bind("shoot_nail", InputMethod.CLICK, InputKey.LMB)
                .bind("charge_nail_spin", InputMethod.HOLD, InputKey.RMB)
                //.makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                .finalizeControlScheme()
                .addSkill(StandUnlockableSkill.startingAbility("act_1"))
                // Act 1 unlocks ...
                .addSkill(StandUnlockableSkill.unlockableAbility("act_2", 75).prerequisiteSkill("act_1"))
                // Act 2 unlocks ...
                .addSkill(StandUnlockableSkill.unlockableAbility("act_3", 100).prerequisiteSkill("act_1","act_2"))
                // Act 3 unlocks ...
                .addSkill(StandUnlockableSkill.unlockableAbility("act_4", 125).prerequisiteSkill("act_1","act_2", "act_3"))
                // Act 4 unlocks ...
                , AddonEntityTypes.ACTED_STAND.get(),
                id)
                .discTooltipExperimental()
                .init(stand -> stand.discStoryPartPriority = 0 /* 26 */);
    }
}
