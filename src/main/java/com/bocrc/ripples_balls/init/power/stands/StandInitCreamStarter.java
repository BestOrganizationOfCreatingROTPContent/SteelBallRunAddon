package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.CreamStarterType;
import com.github.standobyte.jojo.client.ui.utils.Orientation;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitCreamStarter {
    @ApiStatus.Internal
    public static CreamStarterType create(ResourceLocation id) {
        return new CreamStarterType(
                new StandStats.Builder()
                        .power(6)
                        .speed(10)
                        .range(9, 9)
                        .durability(16)
                        .precision(2)
                        .build(),

                new MovesetBuilder()
                        .addAbility("cs_shot",AddonStandAbilities.CS_SHOT)
                        .withBind(InputMethod.HOLD, InputKey.RMB)
                        .addAbility("cs_item",AddonStandAbilities.CS_PUT_ITEM)
                        .withBind(InputMethod.HOLD, InputKey.RMB.withModifier(InputKey.Modifier.SHIFT))
                        .addAbility("cs_fill_entities",AddonStandAbilities.FILL_ENTITY)
                        .withBind(InputMethod.CLICK,InputKey.RMB)

                        .addAbility("cs_mode", AddonStandAbilities.CHANGE_MODE)
                        .withBind(InputMethod.CLICK, InputKey.LMB)
                        .addAbility("cs_put_effect", AddonStandAbilities.PUT_POTION)
                        .withBind(InputMethod.CLICK,InputKey.LMB.withModifier(InputKey.Modifier.CONTROL))
                        .addAbility("cs_self_deform",AddonStandAbilities.CS_SELF_DEFORM)
                        .withBind(InputMethod.HOLD, InputKey.LMB)
                        .addAbility("cs_deform", AddonStandAbilities.CS_DEFORM)
                        .withBind(InputMethod.HOLD, InputKey.LMB.withModifier(InputKey.Modifier.CONTROL))

                        .makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)



                        .addAbility("cs_fill_item", AddonStandAbilities.FILL)
                        .inHotbar(0,InputMethod.HOLD)

                        .addAbility("cs_auto_heal", AddonStandAbilities.AUTO_HEAL)
                        .inHotbar(0, InputMethod.HOLD)

                        .addAbility("meat_mask", AddonStandAbilities.MEAT_MASK)
                        .inHotbar(0, InputMethod.CLICK)

                        .addSkill(StandUnlockableSkill.startingAbility ("cs_shot"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_mode",100))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_self_deform",100))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_deform",150).prerequisiteSkill("cs_self_deform"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_item",200).prerequisiteSkill("cs_deform"))
                        .addSkill(StandUnlockableSkill.startingAbility("cs_fill_entities"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_put_effect",400))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_fill_item",100).prerequisiteSkill("cs_fill_entities"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_auto_heal",150).prerequisiteSkill("cs_mode"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("meat_mask",150))
                        .generateSkillTreeUI(layout ->{
                            layout.setPosition("cs_self_deform",98,107);
                            layout.setPosition("cs_deform",98,63);
                            layout.setPosition("cs_item",150,40);
                            layout.setConnectivityDirection("cs_deform","cs_item", Orientation.HORIZONTAL);

                            layout.setPosition("cs_mode",46,93);
                            layout.setPosition("cs_auto_heal",46,125);

                            layout.setPosition("cs_fill_entities",150,93);
                            layout.setPosition("cs_fill_item",150,125);

                            layout.setPosition("cs_shot",98,176);
                            layout.setPosition("meat_mask",50,150);
                            layout.setPosition("cs_put_effect",146,150);
                        })
                ,id)
                .init(stand -> stand.discStoryPartPriority = 33);
    }
}
