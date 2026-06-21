package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.init.power.stands.StandInitChocolateDisco;
import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.stands.StandInitBNRWK;
import com.bocrc.ripples_balls.init.power.stands.StandInitCreamStarter;
import com.bocrc.ripples_balls.init.power.stands.StandInitDebugStand;
import com.bocrc.ripples_balls.init.power.stands.StandInitTwentyCenturyBoy;
import com.bocrc.ripples_balls.powersystem.standpower.type.ChocolateDiscoPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.BNRWKPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.CreamStarterType;
import com.bocrc.ripples_balls.powersystem.standpower.type.DebugPowerType;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.stands.*;
import com.bocrc.ripples_balls.powersystem.standpower.type.*;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.init.SimpleTagKey;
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

    public static final SimpleTagKey<StandType> PLAYER_CAN_GET_FROM_CORPSE = SimpleTagKey.create(StandType.class, RipplesAddon.resLoc("player_can_get_from_corpse"));

	public static final DeferredHolder<StandType, CreamStarterType> CREAM_STARTER = STANDS.register("cream_starter", StandInitCreamStarter::create);

    public static final DeferredHolder<StandType, BNRWKPowerType> BNRWK = STANDS.register("bnrwk", StandInitBNRWK::create);

    public static final DeferredHolder<StandType, TwentyCenturyBoyPowerType> TWENTY_CENTURY_BOY = STANDS.register("twenty_century_boy", StandInitTwentyCenturyBoy::create);

    public static final DeferredHolder<StandType, MandomPowerType> MANDOM = STANDS.register("mandom", StandInitMandom::create);

    public static final DeferredHolder<StandType, TombOfTheBoomPowerType> TOMB_OF_THE_BOOM = STANDS.register("tomb_of_the_boom", StandInitTombOfTheBoom::create);

    public static final DeferredHolder<StandType, TuskPowerType> TUSK = STANDS.register("tusk", StandInitTusk::create);

    public static final DeferredHolder<StandType, ChocolateDiscoPowerType> CHOCOLATE_DISCO = STANDS.register("chocolate_disco", StandInitChocolateDisco::create);

    public static final DeferredHolder<StandType, HeyYaPowerType> HEY_YA = STANDS.register("hey_ya", StandInitHeyYa::create);


    public static final DeferredHolder<StandType, DebugPowerType> DEBUG_STAND = !FMLEnvironment.production
            ? STANDS.register("debug_stand", StandInitDebugStand::create)
            : null;

    static {
        PLAYER_CAN_GET_FROM_CORPSE.add(CREAM_STARTER);
        PLAYER_CAN_GET_FROM_CORPSE.add(TWENTY_CENTURY_BOY);
        PLAYER_CAN_GET_FROM_CORPSE.add(MANDOM);
    }
}