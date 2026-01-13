package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.stands.StandInitCreamStarter;
import com.bocrc.ripples_balls.init.power.stands.StandInitTwentyCenturyBoy;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.powersystem.standpower.type.CreamStarterType;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonStands {
	public static final DeferredRegister<StandType> STANDS = DeferredRegister.create(JojoRegistries.DEFAULT_STANDS_REG, RipplesAddon.MOD_ID);

    /*
     * "A" - 14+
     * "B" - 11-14
     * "C" - 8-11
     * "D" - 5-8
     * "E" - 0-5
     * "∅" - 0
     */

	public static final DeferredHolder<StandType, CreamStarterType> CREAM_STARTER = STANDS.register("cream_starter", StandInitCreamStarter::create);

    public static final DeferredHolder<StandType, TwentyCenturyBoyPowerType> TWENTY_CENTURY_BOY = STANDS.register("twenty_century_boy", StandInitTwentyCenturyBoy::create);
}
