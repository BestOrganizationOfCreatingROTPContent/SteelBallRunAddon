package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client.InfiniteRotationTargetLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.layers.SpikesLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TotBClientInit {
    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        var renderers = Minecraft.getInstance().getEntityRenderDispatcher();
        for (var renderer : renderers.renderers.values()) {
            castToEntity(renderer).ifPresent(TotBClientInit::addLayers);
        }
        for (var playerRenderer : renderers.getSkinMap().values()) {
            castToEntity(playerRenderer).ifPresent(TotBClientInit::addLayers);
        }
    }

    public static <T extends LivingEntity, M extends EntityModel<T>> Optional<LivingEntityRenderer<T, M>> castToEntity(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer livingRenderer) {
            return Optional.of(livingRenderer);
        }
        return Optional.empty();
    }

    private static <T extends LivingEntity, M extends EntityModel<T>> void addLayers(LivingEntityRenderer<T, M> renderer) {
        renderer.addLayer(new SpikesLayer<>(renderer));
        renderer.addLayer(new InfiniteRotationTargetLayer<>(renderer));
    }
}
