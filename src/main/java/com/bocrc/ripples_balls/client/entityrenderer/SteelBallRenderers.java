package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.DisguiseLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatDeformRender;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatHarmRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatHealRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import static com.github.standobyte.jojo.client.entityrender.ModEntityRenderers.castToHumanoid;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SteelBallRenderers {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event){
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HARM.get(), MeatHarmRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HEAL.get(), MeatHealRender::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_DEFORM.get(), MeatDeformRender::new);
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
