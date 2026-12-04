package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.init.power.ModStandAbilities;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import static com.github.standobyte.jojo.init.power.ModStands.SWITCH_SPECIAL;
import static com.github.standobyte.jojo.init.power.ModStands.USE_SPECIAL;


public class StandInitDaSilentWay {

    @ApiStatus.Internal
    public static EntityStandType create(ResourceLocation id) {
        return new DaWaeEntityStandType(
                new StandStats.Builder()
                        .power(9)
                        .speed(10)
                        .range(2, 5)
                        .durability(20)
                        .precision(7)
                        .build(),

                new MovesetBuilder()

                        .addHumanoidStandStuff()

                        .addAbility("punch", AddonStandAbilities.SOUND_PUNCH)
                        .addAbility("punch2", AddonStandAbilities.SOUND_PUNCH)
                        .addAbility("punch3", AddonStandAbilities.SOUND_PUNCH)
                        .addAbility("punch4", AddonStandAbilities.SOUND_PUNCH, punch -> {
                            punch.setDefaultPhaseLength(ActionPhase.WINDUP, 5);
                        })

                        .addAbility("barrage", AddonStandAbilities.SOUND_BARRAGE)

                        .addAbility("heavy_punch", ModStandAbilities.HEAVY_PUNCH)

                        .addAbility("heavy_charged", ModStandAbilities.HEAVY_CHARGED)
                        .addAbility("guard", ModStandAbilities.GUARD)

//				.addAbility("ground_slam", ModStandAbilities.HEAVY_PUNCH)
//                        .addAbility("grab",ModStandAbilities.GRAB)
//                        .addAbility("grab_punch", AddonStandAbilities.SOUND_PUNCH, punch -> {
//                            punch.initIsGrabVariation();
//                        })
//                        .addAbility("grab_barrage", AddonStandAbilities.SOUND_BARRAGE, punch -> {
//                            punch.initIsGrabVariation();
//                        })

                        .addAbility("wae_screen", AddonStandAbilities.SOUND_SCREEN)
                        .addAbility("wae_inventory",AddonStandAbilities.SOUND_INVENTORY)
                        .addAbility("wae_offhand", AddonStandAbilities.SOUND_OFFHAND)
                        .addAbility("wae_delete_sounds", AddonStandAbilities.SOUND_REMOVE)



                        .makeControlScheme("hotbar")
                        .bind("punch", InputMethod.CLICK, InputKey.LMB)
                        .bind("barrage", InputMethod.HOLD, InputKey.LMB)
                        .bind("heavy_punch", InputMethod.CLICK, InputKey.RMB)
                        .bind("heavy_charged", InputMethod.HOLD, InputKey.RMB)
                        .bind("guard", InputMethod.CLICK, InputKey.MMB)

                        .bind("wae_inventory",InputMethod.HOLD,InputKey.C)
                        .makeHotbar(0, USE_SPECIAL, SWITCH_SPECIAL)
                        .addToHotbar("wae_screen",0,InputMethod.CLICK)
                        .addToHotbar("wae_offhand",0,InputMethod.CLICK)
                        .addToHotbar("wae_delete_sounds",0,InputMethod.CLICK)
                        .finalizeControlScheme()


                        .addSkill(StandUnlockableSkill.startingAbility("punch"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("barrage",50).prerequisiteSkill("wae_inventory"))
                        .addSkill(StandUnlockableSkill.startingAbility("heavy_punch"))
                        .addSkill(StandUnlockableSkill.startingAbility("heavy_charged").prerequisiteSkill("heavy_punch"))
                        .addSkill(StandUnlockableSkill.startingAbility("guard").setIncomplete())
                        .addSkill(StandUnlockableSkill.unlockableAbility("leap", 250).setNotYetImplemented())
//                        .addSkill(StandUnlockableSkill.startingAbility("ledge_grab").setNotYetImplemented())
                        .addManualControlSkill()
//                        .addSkill(StandUnlockableSkill.startingAbility("grab"))
                        .addSkill(StandUnlockableSkill.startingAbility("wae_screen"))
                        .addSkill(new StandUnlockableSkill("item_use").setIsStartingSkill())
                        .addSkill(new StandUnlockableSkill("wae_inventory").setIsStartingSkill())
                        .addSkill(new StandUnlockableSkill("wae_delete_sounds").setIsStartingSkill())

                , id)
                .init(stand -> {
                    stand.discStoryPartPriority = 43;
                    stand.discTooltipWIP();
                });
    }


}
