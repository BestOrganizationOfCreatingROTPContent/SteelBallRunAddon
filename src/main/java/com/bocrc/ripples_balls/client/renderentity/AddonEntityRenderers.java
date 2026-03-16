package com.bocrc.ripples_balls.client.renderentity;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.renderitem.SteelBallRenderer;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;


@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class AddonEntityRenderers {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        Minecraft mc = Minecraft.getInstance();
        event.registerEntityRenderer(AddonEntityTypes.STEEL_BALL.get(), ctx -> new SteelBallProjectileRenderer(ctx, new SteelBallRenderer(mc)));
        event.registerEntityRenderer(AddonEntityTypes.BLOCK_BALL.get(), ctx -> new BlockBallProjectileRenderer(ctx).initResourceModel(RipplesAddon.resLoc("block_ball"), SimpleEntityModel::new, true));
    }
}
