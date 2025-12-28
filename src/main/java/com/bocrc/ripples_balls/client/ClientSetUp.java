package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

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
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AddonEntityTypes.TWENTY_CENTURY_BOY.get(), StandEntityRenderer::new);
    }
}