package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoySummonedStand;
import com.bocrc.ripples_balls.powersystem.standpower.type.TwentyCenturyBoyPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitTwentyCenturyBoy {
	public static final String SKIN_UI_TYPE = RipplesAddon.MOD_ID + "20thcb_layer";

    @ApiStatus.Internal
    public static TwentyCenturyBoyPowerType create(ResourceLocation id) {
        return new TwentyCenturyBoyPowerType(
                new StandStats.Builder()
                        .power(0)
                        .speed(10)
                        .range(0,0)
                        .durability(14)
                        .precision(5)
                        .build(),

                new MovesetBuilder()
                
                .addAbility("20thcb_defense", AddonStandAbilities.TWENTIETH_CB_DEFENSE)
                
                .addSkill(StandUnlockableSkill.startingAbility("20thcb_defense")),
                id)
                .init(stand -> {
					stand.skinUIType = SKIN_UI_TYPE;
					stand.makeSummonedStandObj = TwentyCenturyBoySummonedStand::new;
                	stand.discStoryPartPriority = 52;
                });
    }
}
