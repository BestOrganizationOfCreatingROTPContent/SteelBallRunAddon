package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.SBRMenuTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ClientSetUp {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientSetup0(FMLClientSetupEvent event) {
//        StandStatsRenderer.overrideCosmeticStats(AddonStands.TWENTY_CENTURY_BOY.getId(), new StandStatsRenderer.CosmeticStandStats() {
//            @Override
//            public String statRankLetter(StandStatsRenderer.HexagonStandStat stat, StandPower standData, double statConvertedValue) {
//                if (stat.name().equals(StandStatsRenderer.HexagonStandStat.RANGE.name())) {
//                    return "∅";
//                }
//                return super.statRankLetter(stat, standData, statConvertedValue);
//            }
//        });
        SBRMenuTabs.initDefaults();
    }
}
