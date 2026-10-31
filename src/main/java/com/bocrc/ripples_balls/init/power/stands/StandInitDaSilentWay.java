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

                        .addAbility("punch", ModStandAbilities.PUNCH)
                        .addAbility("punch2", ModStandAbilities.PUNCH)
                        .addAbility("punch3", ModStandAbilities.PUNCH)
                        .addAbility("punch4", ModStandAbilities.PUNCH, punch -> {
                            punch.setDefaultPhaseLength(ActionPhase.WINDUP, 5);
                        })

                        .addAbility("barrage", AddonStandAbilities.SOUND_BARRAGE)

                        .addAbility("heavy_punch", ModStandAbilities.HEAVY_PUNCH)

                        .addAbility("heavy_charged", ModStandAbilities.HEAVY_CHARGED)
//				.addAbility("ground_slam", ModStandAbilities.HEAVY_PUNCH)

                        .addAbility("grab",ModStandAbilities.GRAB)

                        .addAbility("grab_throw", ModStandAbilities.GRAB_THROW)
                        .addAbility("grab_punch", ModStandAbilities.PUNCH, punch -> {
                            punch.initIsGrabVariation();
                        })
                        .addAbility("grab_barrage", ModStandAbilities.BARRAGE, punch -> {
                            punch.initIsGrabVariation();
                        })
                        .addAbility("grab_heavy_punch", ModStandAbilities.HEAVY_PUNCH, punch -> {
                            punch.initIsGrabVariation();
                        })

                        .addAbility("wae_screen", AddonStandAbilities.SOUND_SCREEN)
                        .addAbility("wae_inventory",AddonStandAbilities.SOUND_INVENTORY)
                        .addAbility("wae_offhand", AddonStandAbilities.SOUND_OFFHAND)




                        .makeControlScheme("hotbar")
                        .bind("punch", InputMethod.CLICK, InputKey.LMB)
                        .bind("barrage", InputMethod.HOLD, InputKey.LMB)
                        .bind("heavy_punch", InputMethod.CLICK, InputKey.RMB)
                        .bind("heavy_charged", InputMethod.HOLD, InputKey.RMB)
                        .bind("grab", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))

                        .bind("wae_inventory",InputMethod.HOLD,InputKey.C)
                        .makeHotbar(0, USE_SPECIAL, SWITCH_SPECIAL)
                        .addToHotbar("wae_screen",0,InputMethod.CLICK)
                        .addToHotbar("wae_offhand",0,InputMethod.CLICK)
                        .finalizeControlScheme()


                        .addSkill(StandUnlockableSkill.startingAbility("punch"))
                        .addSkill(StandUnlockableSkill.startingAbility("barrage"))
                        .addSkill(StandUnlockableSkill.startingAbility("heavy_punch"))
                        .addSkill(StandUnlockableSkill.startingAbility("heavy_charged").prerequisiteSkill("heavy_punch"))
                        .addSkill(StandUnlockableSkill.startingAbility("grab"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("grab_throw", 100).prerequisiteSkill("grab").setIncomplete())
                        .addSkill(StandUnlockableSkill.startingAbility("guard").setNotYetImplemented())
                        .addSkill(StandUnlockableSkill.unlockableAbility("leap", 250).setNotYetImplemented())
                        .addSkill(StandUnlockableSkill.startingAbility("ledge_grab").setNotYetImplemented())
                        .addSkill(StandUnlockableSkill.startingAbility("manual_control"))
                        .addSkill(StandUnlockableSkill.startingAbility("wae_screen"))
                        .addSkill(new StandUnlockableSkill("item_use").setIsStartingSkill())
                        .addSkill(new StandUnlockableSkill("wae_inventory").setIsStartingSkill())

                , id)
                .discTooltipWIP()
                .init(stand -> stand.discStoryPartPriority = 44);
    }


}