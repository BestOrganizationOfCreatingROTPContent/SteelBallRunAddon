package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.CatchTheRainboType;
import com.github.standobyte.jojo.client.ui.utils.Orientation;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitCatchTheRainBow {

    @ApiStatus.Internal
    public static CatchTheRainboType create(ResourceLocation id){
        return new CatchTheRainboType(
                new StandStats.Builder()
                .power(9)
                .speed(9)
                .range(13, 13)
                .durability(13)
                .precision(7)
                .build(),
                new MovesetBuilder()

                        .addAbility("ctr_rain_blade",AddonStandAbilities.RAIN_BLADE)
                        .addAbility("ctr_rain_blade2",AddonStandAbilities.RAIN_BLADE, blade -> blade.isSubAbility = true)
                        .addAbility("ctr_rain_punch",AddonStandAbilities.RAIN_PUNCH)
                        .addAbility("ctr_rain_walk", AddonStandAbilities.RAIN_WALK)
                        .addAbility("ctr_tp", AddonStandAbilities.RAIN_TP)
                        .addAbility("ctr_shield", AddonStandAbilities.RAIN_SHIELD)
                        .addAbility("ctr_over_shield", AddonStandAbilities.RAIN_OVER_HEAL)
                        .addAbility("ctr_rain_jail", AddonStandAbilities.RAIN_JAIL)
                        .addAbility("ctr_unjail",AddonStandAbilities.RAIN_UNJAIL)

                        .makeControlScheme("hotbar")
                        .bind("ctr_rain_blade", InputMethod.CLICK, InputKey.LMB)
                        .bind("ctr_rain_punch", InputMethod.HOLD,InputKey.LMB)
                        .bind("ctr_shield", InputMethod.HOLD, InputKey.MMB)
                        .makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                        .addToHotbar("ctr_over_shield",0,InputMethod.HOLD)
                        .addToHotbar("ctr_rain_walk",0, InputMethod.HOLD)
                        .addToHotbar("ctr_tp",0, InputMethod.HOLD)
                        .addToHotbar("ctr_rain_jail",0, InputMethod.HOLD)
                        .addHotbarSlotVariation("ctr_unjail","ctr_rain_jail", InputKey.Modifier.CONTROL,InputMethod.CLICK)


                        .finalizeControlScheme()
                        .addSkill(StandUnlockableSkill.startingAbility("ctr_rain_blade"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("ctr_rain_jail",150).prerequisiteSkill("ctr_rain_blade").withAbility("ctr_unjail"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("ctr_over_shield",50))
                        .addSkill(StandUnlockableSkill.unlockableAbility("ctr_shield",125).prerequisiteSkill("ctr_over_shield"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("ctr_rain_punch",50))
                        .addSkill(StandUnlockableSkill.unlockableAbility("ctr_rain_walk",150).prerequisiteSkill("ctr_rain_punch"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("ctr_tp",150).prerequisiteSkill("ctr_rain_walk"))

                        // 200x200, skill box 26х26, for default abilities 26 + 10
//                        .generateSkillTreeUI(layout -> {
//                            layout.setPosition("c", 0, 0);
//                        })

                ,id
                ).init(stand -> stand.discStoryPartPriority = 36);
    }
}
