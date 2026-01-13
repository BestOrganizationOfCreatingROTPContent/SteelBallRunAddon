package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.powersystem.standpower.type.CreamStarterType;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonStands {
	public static final DeferredRegister<StandType> STANDS = DeferredRegister.create(JojoRegistries.DEFAULT_STANDS_REG, RipplesAddon.MOD_ID);

	public static final DeferredHolder<StandType, CreamStarterType> CREAM_STARTER = STANDS.register(
			"cream_starter", id ->
			new CreamStarterType(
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

                        .makeHotbar(0, InputKey.X, InputKey.C)



                        .addAbility("cs_fill_item", AddonStandAbilities.FILL)
                        .inHotbar(0,InputMethod.HOLD)

                        .addAbility("cs_auto_heal", AddonStandAbilities.AUTO_HEAL)
                        .inHotbar(0, InputMethod.CLICK)

                        .addAbility("meat_mask", AddonStandAbilities.MEAT_MASK)
                        .inHotbar(0, InputMethod.CLICK)

                        .addSkill(StandUnlockableSkill.startingAbility ("cs_shot"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_mode",1))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_self_deform",1))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_deform",1).prerequisiteSkill("cs_self_deform"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_item",2).prerequisiteSkill("cs_deform"))
                        .addSkill(StandUnlockableSkill.startingAbility("cs_fill_entities"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_put_effect",3))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_fill_item",1).prerequisiteSkill("cs_fill_entities"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("cs_auto_heal",1).prerequisiteSkill("cs_mode"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("meat_mask",1))
            ,id));

    /*
     * "A" - 14+
     * "B" - 11-14
     * "C" - 8-11
     * "D" - 5-8
     * "E" - 0-5
     * "∅" - 0
     */

    public static final DeferredHolder<StandType, TwentyCenturyBoyPowerType> TWENTY_CENTURY_BOY = STANDS.register(
            "twenty_century_boy", id ->
                    new TwentyCenturyBoyPowerType(
                            new StandStats.Builder()
                                    .power(0)
                                    .speed(10)
                                    .range(0,0)
                                    .durability(14)
                                    .precision(5)
                                    .build(),

                            new MovesetBuilder()
                                    .addAbility("give_spin", AddonStandAbilities._PLACEHOLDER)
                                    .withBind(InputMethod.CLICK, InputKey.C),
                            AddonEntityTypes.TWENTY_CENTURY_BOY.get(),
                            id)
                    .discTooltipWIP());
}
