package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.ui.RipplesBallsTabs;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedCosmeticStandStats;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedStandRenderer;
import com.github.standobyte.jojo.client.ui.StandStatsRenderer;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.SBRMenuTabs;
import com.bocrc.ripples_balls.init.AddonParticles;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKBombEntityRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKBombParticle;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoyEntity;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ClientSetUp {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientSetup0(FMLClientSetupEvent event) {
        SBRMenuTabs.initDefaults();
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
        Minecraft mc = Minecraft.getInstance();
        AddonMarkers.registerMarkers(mc);
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(AddonParticles.BNRWK_BOMB.get(), BNRWKBombParticle.Factory::new);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AddonEntityTypes.ACTED_STAND.get(), ActedStandRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.BNRWK_BOMB.get(), BNRWKBombEntityRenderer::new);
    }
}