package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.renderitem.SteelBallRenderer;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.DisguiseLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatDeformRender;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatHarmRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatHealRender;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import static com.github.standobyte.jojo.client.ModEntityTypeRenderers.castToHumanoid;


@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SteelBallRenderers {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event){
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HARM.get(), MeatHarmRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HEAL.get(), MeatHealRender::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_DEFORM.get(), MeatDeformRender::new);

        Minecraft mc = Minecraft.getInstance();
        event.registerEntityRenderer(AddonEntityTypes.STEEL_BALL.get(), ctx -> new SteelBallProjectileRenderer(ctx, new SteelBallRenderer(mc)));
        event.registerEntityRenderer(AddonEntityTypes.BLOCK_BALL.get(), ctx -> new BlockBallProjectileRenderer(ctx).initResourceModel(RipplesAddon.resLoc("block_ball"), SimpleEntityModel::new, false));
        event.registerEntityRenderer(AddonEntityTypes.NAIL.get(), ctx -> new SimpleEntityRenderer<>(ctx)
                .initResourceModel(RipplesAddon.resLoc("nail"), SimpleEntityModel::new, true)
                .initTexture(RipplesAddon.resLoc("textures/entity/nail.png"), true));
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        var renderers = Minecraft.getInstance().getEntityRenderDispatcher();

        for (var renderer : renderers.renderers.values()) {
            castToHumanoid(renderer).ifPresent(SteelBallRenderers::addHumanoidLayers);
        }
        for (var playerRenderer : renderers.getSkinMap().values()) {
            castToHumanoid(playerRenderer).ifPresent(SteelBallRenderers::addHumanoidLayers);
        }
    }

    private static <T extends LivingEntity, M extends HumanoidModel<T>> void addHumanoidLayers(LivingEntityRenderer<T, M> renderer) {
        renderer.addLayer(new DisguiseLayer<>(renderer));

    }
}
