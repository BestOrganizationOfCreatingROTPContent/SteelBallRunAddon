package com.bocrc.ripples_balls.jojoimp.stands.cream_starter.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.MeatMaskComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID,value = Dist.CLIENT)
public class CSClientHandler {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRender(RenderLivingEvent.Pre renderLivingEvent){
        LivingEntity entity = renderLivingEvent.getEntity();
        if(renderLivingEvent.getRenderer().getModel() instanceof HumanoidModel<?> model){
            ItemStack head =  entity.getItemBySlot(EquipmentSlot.HEAD);
            MeatMaskComponent data = head.get(SteelComponents.MEAT_MASK);
            if(data != null || (head.get(DataComponents.PROFILE) != null  && head == AddonItems.MEAT_MASK.toStack())){
                renderLivingEvent.setCanceled(true);
                Optional<EntityType<?>> entityOp = EntityType.byString(data.getEntity().replace("entity.","")
                        .replace(".",":"));
                RipplesAddon.getLogger().debug("Is present? {}", entityOp);
                //entityOp.ifPresent(entityType -> renderDisguisedPlayer(renderLivingEvent, entityType));
            }
        }
    }

    private static void renderDisguisedPlayer(RenderLivingEvent.Pre event, EntityType<?> entityType) {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = entityType.create(event.getEntity().level());

        if (entity instanceof LivingEntity livingEntity) {
            if(entity instanceof Mob mob) mob.setNoAi(true);


            EntityRenderDispatcher renderer = mc.getEntityRenderDispatcher();
            renderer.setRenderShadow(false);
            renderer.render(livingEntity, 0, 0, 0,
                    event.getEntity().getYRot(), event.getPartialTick(),
                    event.getPoseStack(), event.getMultiBufferSource(),
                    event.getPackedLight());
        }
    }
}
