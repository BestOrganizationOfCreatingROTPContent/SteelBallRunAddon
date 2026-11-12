package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.init.power.ModStands;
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
                .addAbility("shoot_yourself", AddonStandAbilities.SHOOT_YOURSELF)
                .addAbility("nail_scratch", AddonStandAbilities.NAIL_SCRATCH)
                .addAbility("nail_barrage", AddonStandAbilities.NAIL_BARRAGE)
                .addAbility("arm_wormhole", AddonStandAbilities.ARM_WORMHOLE)
                .addAbility("infinite_rotation_nail", AddonStandAbilities.INFINITE_ROTATION_NAIL)
                .addAbility("infinite_rotation_barrage", AddonStandAbilities.INFINITE_ROTATION_BARRAGE)
                .addAbility("punch", AddonStandAbilities.TUSK_PUNCH)
                .addAbility("punch2", AddonStandAbilities.TUSK_PUNCH)
                .addAbility("punch3", AddonStandAbilities.TUSK_PUNCH)
                .addAbility("barrage", AddonStandAbilities.TUSK_BARRAGE)
                .addAbility("heavy_punch", AddonStandAbilities.TUSK_HEAVY_PUNCH)
                .addAbility("heavy_charged", AddonStandAbilities.TUSK_HEAVY_CHARGED)
                .addAbility("manual_control", AddonStandAbilities.TUSK_MANUAL_CONTROL)
                .addAbility("act4_mode", AddonStandAbilities.ACT4_MODE)
                .addAbility("grab", AddonStandAbilities.TUSK_GRAB)
                .addAbility("grab_punch", AddonStandAbilities.TUSK_PUNCH, punch -> {
                    punch.initIsGrabVariation();
                })
                .addAbility("grab_barrage", AddonStandAbilities.TUSK_BARRAGE, punch -> {
                    punch.initIsGrabVariation();
                })
                .addAbility("grab_heavy_punch", AddonStandAbilities.TUSK_HEAVY_PUNCH, punch -> {
                    punch.initIsGrabVariation();
                })
                .addAbility("grab_finisher", AddonStandAbilities.TUSK_HEAVY_PUNCH, punch -> {
                    punch.initIsGrabVariation();
                    punch.initIsFinisher("grab_heavy_punch");
                })
                .addAbility("select_act_1", AddonStandAbilities.SELECT_ACT_1)
                .addAbility("select_act_2", AddonStandAbilities.SELECT_ACT_2)
                .addAbility("select_act_3", AddonStandAbilities.SELECT_ACT_3)
                .addAbility("select_act_4", AddonStandAbilities.SELECT_ACT_4)
                .makeControlScheme("hotbar")
                .bind("shoot_nail", InputMethod.CLICK, InputKey.RMB)
                .bind("charge_nail_spin", InputMethod.HOLD, InputKey.RMB)
                .bind("nail_scratch", InputMethod.CLICK, InputKey.LMB)
                .bind("nail_barrage", InputMethod.HOLD, InputKey.LMB)
                .bind("punch", InputMethod.CLICK, InputKey.LMB)
                .bind("barrage", InputMethod.HOLD, InputKey.LMB)
                .bind("heavy_punch", InputMethod.CLICK, InputKey.RMB)
                .bind("heavy_charged", InputMethod.HOLD, InputKey.RMB)
                .bind("grab", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
//                .bind("guard", InputMethod.CLICK, InputKey.MMB)
                .bind("act4_mode", InputMethod.CLICK, InputKey.MMB.withModifier(InputKey.Modifier.CONTROL))
                .makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                .addToHotbar("shoot_yourself", 0, InputMethod.CLICK)
                .addToHotbar("arm_wormhole", 0, InputMethod.CLICK)
                .addToHotbar("infinite_rotation_nail", 0, InputMethod.CLICK)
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
                .init(stand -> stand.discStoryPartPriority = 0 /* 26 */);
    }
}
