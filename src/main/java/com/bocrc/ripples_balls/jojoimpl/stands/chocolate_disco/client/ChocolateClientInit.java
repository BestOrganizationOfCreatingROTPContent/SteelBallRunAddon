package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client.renderer.BracerLayer;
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
public class ChocolateClientInit {
    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        var renderers = Minecraft.getInstance().getEntityRenderDispatcher();
        for (var renderer : renderers.renderers.values()) {
            castToHumanoid(renderer).ifPresent(ChocolateClientInit::addHumanoidLayers);
        }
        for (var playerRenderer : renderers.getSkinMap().values()) {
            castToHumanoid(playerRenderer).ifPresent(ChocolateClientInit::addHumanoidLayers);
        }
    }

    private static <T extends LivingEntity, M extends HumanoidModel<T>> void addHumanoidLayers(LivingEntityRenderer<T, M> renderer) {
        renderer.addLayer(new BracerLayer<>(renderer));
//        renderer.addLayer(new RingoLayer<>(renderer));
    }
}