package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID,value = Dist.CLIENT)
public class CSClientHandler {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRender(RenderLivingEvent.Pre renderLivingEvent){
        LivingEntity entity = renderLivingEvent.getEntity();
        if (FirstPersonRender.isRenderingFirstPersonAnim) return;
        if(renderLivingEvent.getRenderer().getModel() instanceof HumanoidModel<?> model){
            ItemStack head =  entity.getItemBySlot(EquipmentSlot.HEAD);
            MeatMaskComponent data = head.get(AddonItemComponents.MEAT_MASK);
            if(data != null || (head.get(DataComponents.PROFILE) != null  && head.getItem() == AddonItems.MEAT_MASK.asItem() && !(entity instanceof Player))){
                model.setAllVisible(false);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onNameTag(RenderNameTagEvent event){
        Entity entity = event.getEntity();
        if(entity instanceof LivingEntity living){
            ItemStack head = living.getItemBySlot(EquipmentSlot.HEAD);
            MeatMaskComponent data = head.get(AddonItemComponents.MEAT_MASK);
            if (data != null) {
                event.setCanRender(TriState.FALSE);
            } else if (head.getItem() == AddonItems.MEAT_MASK.asItem() && head.get(DataComponents.PROFILE) != null && !(living instanceof Player)) {
                if (head.get(DataComponents.PROFILE).name().isPresent()) {
                    event.setContent(Component.literal(head.get(DataComponents.PROFILE).name().get()));
                }
            }
        }
    }


}
