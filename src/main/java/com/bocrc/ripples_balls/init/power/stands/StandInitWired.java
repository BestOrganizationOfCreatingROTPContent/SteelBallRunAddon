package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.WiredPowerType;
import com.github.standobyte.jojo.init.power.ModStands;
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
                        .addAbility("wired_hook_right", AddonStandAbilities.WIRED_HOOK, hook -> {
                            hook.slot = 1;
                            hook.isSubAbility = true;
                        })
                        .addAbility("wired_reel", AddonStandAbilities.WIRED_REEL)
                        .addAbility("wired_reel_right", AddonStandAbilities.WIRED_REEL, reel -> {
                            reel.slot = 1;
                            reel.isSubAbility = true;
                        })
                        .addAbility("wired_slap", AddonStandAbilities.WIRED_SLAP)
                        .addAbility("wired_slap_right", AddonStandAbilities.WIRED_SLAP, slap -> {
                            slap.slot = 1;
                            slap.isSubAbility = true;
                        })
                        .addAbility("wired_send_away", AddonStandAbilities.WIRED_SEND_AWAY)
                        .addAbility("wired_send_away_right", AddonStandAbilities.WIRED_SEND_AWAY, send -> {
                            send.slot = 1;
                            send.isSubAbility = true;
                        })
                        .addAbility("wired_next_bait", AddonStandAbilities.WIRED_NEXT_BAIT)

                        .makeControlScheme("hotbar")
                        .bind("wired_hook", InputMethod.CLICK, InputKey.LMB)
                        .bind("wired_reel", InputMethod.HOLD, InputKey.LMB)
                        .bind("wired_hook_right", InputMethod.CLICK, InputKey.RMB)
                        .bind("wired_reel_right", InputMethod.HOLD, InputKey.RMB)
                        .bind("wired_slap", InputMethod.CLICK, InputKey.LMB.withModifier(InputKey.Modifier.SHIFT))
                        .bind("wired_slap_right", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.SHIFT))
                        .bind("wired_send_away", InputMethod.CLICK, InputKey.LMB.withModifier(InputKey.Modifier.CONTROL))
                        .bind("wired_send_away_right", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
                        .makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                        .addToHotbar("wired_next_bait", 0, InputMethod.CLICK)
                        .finalizeControlScheme()

                        .addSkill(StandUnlockableSkill.startingAbility("wired_hook"))
                        .addSkill(StandUnlockableSkill.startingAbility("wired_reel"))
                        .addSkill(StandUnlockableSkill.startingAbility("wired_slap"))
                        .addSkill(StandUnlockableSkill.startingAbility("wired_pot"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_next_bait", 25).prerequisiteSkill("wired_pot"))
                        .addSkill(StandUnlockableSkill.startingAbility("wired_send_away").prerequisiteSkill("wired_pot"))
                        .addSkill(StandUnlockableSkill.startingAbility("wired_bait_items").prerequisiteSkill("wired_pot"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_bait_holders", 25).prerequisiteSkill("wired_bait_items"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_bait_mob_drops", 100).prerequisiteSkill("wired_pot"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_bait_eggs", 25).prerequisiteSkill("wired_bait_mob_drops"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_bait_inventories", 150).prerequisiteSkill("wired_bait_holders"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_bait_containers", 150).prerequisiteSkill("wired_bait_holders"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("wired_bait_ender_chests", 25).prerequisiteSkill("wired_bait_containers")),
                id)
                .init(stand -> stand.discStoryPartPriority = 26);
    }
}
