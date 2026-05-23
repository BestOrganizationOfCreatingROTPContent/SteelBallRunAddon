package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.init.power.stands.StandInitChocolateDisco;
import com.bocrc.ripples_balls.init.power.stands.StandInitCreamStarter;
import com.bocrc.ripples_balls.init.power.stands.StandInitDebugStand;
import com.bocrc.ripples_balls.init.power.stands.StandInitTwentyCenturyBoy;
import com.bocrc.ripples_balls.powersystem.standpower.type.ChocolateDiscoPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.DebugPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.powersystem.standpower.type.CreamStarterType;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.neoforged.fml.loading.FMLEnvironment;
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

    public static final DeferredHolder<StandType, ChocolateDiscoPowerType> CHOCOLATE_DISCO = STANDS.register("chocolate_disco", StandInitChocolateDisco::create);

    public static final DeferredHolder<StandType, DebugPowerType> DEBUG_STAND = !FMLEnvironment.production
            ? STANDS.register("debug_stand", StandInitDebugStand::create)
            : null;
}