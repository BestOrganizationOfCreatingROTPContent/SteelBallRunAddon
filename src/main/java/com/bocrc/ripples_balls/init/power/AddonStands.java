package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.stands.*;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandCommonConfig;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.bocrc.ripples_balls.powersystem.standpower.type.*;
import com.github.standobyte.jojo.config.core.RegisterRotpConfigEvent;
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

    /*
     * Stand story order (with priorities as a debut chapter):
     * Hey Ya! = 9
     * Tomb of the Boom = 15
     * Oh! Lonesome Me = 17
     * BnRwK = 23
     * Tusk (Act 1–4) = 0 (as a proto) 26
     * Wired = 26
     * Scary Monsters = 28
     * Cream Starter = 33
     * Mandom = 34
     * Catch the Rainbow = 36
     * In a Silent Way = 43
     * Sugar Mountain = 45
     * Tatoo you = 46
     * Tubular Bells = 48
     * 20th century boy = 52
     * Civil War = 56
     * D4C = 62 & 78 (for love train)
     * Chocolate Disco = 65
     * Ticket to Ride = 71
     * Ball Breaker = 83
     * THE WORLD = 90
     */

    public static final SimpleTagKey<StandType> PLAYER_CAN_GET_FROM_CORPSE = SimpleTagKey.create(StandType.class, RipplesAddon.resLoc("player_can_get_from_corpse"));

	public static final DeferredHolder<StandType, CreamStarterType> CREAM_STARTER = STANDS.register("cream_starter", StandInitCreamStarter::create);

    public static final DeferredHolder<StandType, BNRWKPowerType> BNRWK = STANDS.register("bnrwk", StandInitBNRWK::create);

    public static final DeferredHolder<StandType, TwentyCenturyBoyPowerType> TWENTY_CENTURY_BOY = STANDS.register("twenty_century_boy", StandInitTwentyCenturyBoy::create);

    public static final DeferredHolder<StandType, MandomPowerType> MANDOM = STANDS.register("mandom", StandInitMandom::create);

    public static final DeferredHolder<StandType, TombOfTheBoomPowerType> TOMB_OF_THE_BOOM = STANDS.register("tomb_of_the_boom", StandInitTombOfTheBoom::create);

    public static final DeferredHolder<StandType, TuskPowerType> TUSK = STANDS.register("tusk", StandInitTusk::create);

    public static final DeferredHolder<StandType, ScaryMonstersPowerType> SCARY_MONSTERS = STANDS.register("scary_monsters", StandInitScaryMonsters::create);
    public static final DeferredHolder<StandType, BallBreakerPowerType> BALL_BREAKER = STANDS.register("ball_breaker", StandInitBallBreaker::create);

    public static final DeferredHolder<StandType, ChocolateDiscoPowerType> CHOCOLATE_DISCO = STANDS.register("chocolate_disco", StandInitChocolateDisco::create);

    public static final DeferredHolder<StandType, HeyYaPowerType> HEY_YA = STANDS.register("hey_ya", StandInitHeyYa::create);
    public static final DeferredHolder<StandType, CatchTheRainboType> CTR = STANDS.register("catch_tr",StandInitCatchTheRainBow::create);

    public static final DeferredHolder<StandType, WiredPowerType> WIRED = STANDS.register("wired", StandInitWired::create);

    public static final DeferredHolder<StandType, CivilWarPowerType> CIVIL_WAR = STANDS.register("civil_war", StandInitCivilWar::create);

    public static final DeferredHolder<StandType, SugarMountainPowerType> SUGAR_MOUNTAIN = STANDS.register("sugar_mountain", StandInitSugarMountain::create);
    public static final DeferredHolder<StandType, TattooYouPowerType> TATTOO_YOU = STANDS.register("tattoo_you", StandInitTattooYou::create);
    public static final DeferredHolder<StandType, TubularBellsPowerType> TUBULAR_BELLS = STANDS.register("tubular_bells", StandInitTubularBells::create);
    public static final DeferredHolder<StandType, D4CPowerType> D4C = STANDS.register("d4c", StandInitD4C::create);
    public static final DeferredHolder<StandType, TicketToRidePowerType> TICKET_TO_RIDE = STANDS.register("ticket_to_ride", StandInitTicketToRide::create);

    public static final DeferredHolder<StandType, DebugPowerType> DEBUG_STAND = !FMLEnvironment.production
            ? STANDS.register("debug_stand", StandInitDebugStand::create)
            : null;

    public static void addStandConfigs(RegisterRotpConfigEvent event) {
        for (var stand : STANDS.getEntries()) {
            if (stand.get() instanceof ActedStandType actedStand) {
                ActedStandCommonConfig.register(event, actedStand);
            }
            else {
                event.generateStandConfig(stand.get());
            }
        }
    }

    static {
        PLAYER_CAN_GET_FROM_CORPSE.add(CREAM_STARTER);
        PLAYER_CAN_GET_FROM_CORPSE.add(TWENTY_CENTURY_BOY);
        PLAYER_CAN_GET_FROM_CORPSE.add(MANDOM);
        PLAYER_CAN_GET_FROM_CORPSE.add(BNRWK);
    }
}