package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

import java.util.UUID;

import static com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.TotBDisguiseLayer.shouldRenderTotBDisguise;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TotBClientHandler {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRender(RenderLivingEvent.Pre renderLivingEvent) {
        LivingEntity entity = renderLivingEvent.getEntity();
        if (renderLivingEvent.getRenderer().getModel() instanceof HumanoidModel<?> model) {
            UUID disguiseId = entity.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE_UUID);
            if (shouldRenderTotBDisguise(disguiseId, entity)) {
                model.setAllVisible(false);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onNameTag(RenderNameTagEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity living) {
            UUID disguiseId = living.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE_UUID);
            if (shouldRenderTotBDisguise(disguiseId, living)) {
                if (shouldRenderTotBDisguise(disguiseId, living) && TotBDisguiseLayer.getDisguise(living).name().isPresent()) {
                    event.setContent(Component.literal(TotBDisguiseLayer.getDisguise(living).name().get()));
                }
            }
        }
    }
}
