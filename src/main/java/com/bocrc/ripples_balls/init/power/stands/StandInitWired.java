package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.WiredPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;

public class StandInitWired {
    public static WiredPowerType create(ResourceLocation id) {
        return new WiredPowerType(
                new StandStats.Builder()
                        .power(6)
                        .speed(12)
                        .range(16, 20)
                        .durability(12)
                        .precision(6)
                        .build(),

                new MovesetBuilder()
                        .addAbility("wired_hook", AddonStandAbilities.WIRED_HOOK)
                        .withBind(InputMethod.CLICK, InputKey.LMB)
                        .addAbility("wired_ambush", AddonStandAbilities.WIRED_AMBUSH)
                        .withBind(InputMethod.CLICK, InputKey.RMB)
                        .addAbility("wired_send_away", AddonStandAbilities.WIRED_SEND_AWAY)
                        .withBind(InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.SHIFT))
                        .addSkill(StandUnlockableSkill.startingAbility("wired_hook"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_ambush", 150))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_send_away", 200).prerequisiteSkill("wired_ambush"))
                , id)
                .init(stand -> stand.discStoryPartPriority = 26)
                .discTooltipWIP(true);
    }
}
