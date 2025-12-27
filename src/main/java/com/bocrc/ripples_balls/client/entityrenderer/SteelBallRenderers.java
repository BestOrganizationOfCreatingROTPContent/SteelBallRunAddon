package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.SteelBallRipplesAddon;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.client.MeatHarmRenderer;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.client.MeatHealRender;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = SteelBallRipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SteelBallRenderers {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event){
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HARM.get(), MeatHarmRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HEAL.get(), MeatHealRender::new);
    }
}
