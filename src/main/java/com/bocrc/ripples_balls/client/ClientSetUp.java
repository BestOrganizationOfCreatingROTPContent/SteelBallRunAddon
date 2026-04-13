package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.ui.RipplesBallsTabs;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedCosmeticStandStats;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoyEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.ui.StandStatsRenderer;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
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
        RipplesBallsTabs.initDefaults();
        StandStatsRenderer.overrideCosmeticStats(AddonStands.TWENTY_CENTURY_BOY.getId(), new StandStatsRenderer.CosmeticStandStats() {
            @Override
            public String statRankLetter(StandStatsRenderer.HexagonStandStat stat, StandPower standData, double statConvertedValue) {
                if (stat.name().equals(StandStatsRenderer.HexagonStandStat.RANGE.name())) {
                    return "∅";
                }
                return super.statRankLetter(stat, standData, statConvertedValue);
            }
        });

        StandStatsRenderer.overrideCosmeticStats(AddonStands.TUSK.getId(), new ActedCosmeticStandStats());
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AddonEntityTypes.TWENTY_CENTURY_BOY.get(), c -> new StandEntityRenderer<>(c) {
            @Override
            public void render(TwentyCenturyBoyEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
            }

            @Override
            protected float getShadowRadius(TwentyCenturyBoyEntity entity) {
                return 0.0f;
            }
        });

        event.registerEntityRenderer(AddonEntityTypes.TUSK.get(), c -> new StandEntityRenderer<>(c) {
            @Override
            public void render(ActedStandEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
            }

            @Override
            protected float getShadowRadius(ActedStandEntity entity) {
                return 0.0f;
            }
        });
    }
}