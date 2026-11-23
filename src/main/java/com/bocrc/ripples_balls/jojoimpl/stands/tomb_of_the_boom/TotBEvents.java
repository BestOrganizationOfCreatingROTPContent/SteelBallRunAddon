package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TotBEvents {
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDamageTaken(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof Player player && event.getSource().getEntity() != null) {
            if (player.hasData(AddonDataAttachmentTypes.PLAYER_DISGUISE)) {
                var data = player.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE);
                if (!data.getProfile().equals(new ResolvableProfile(Optional.empty(), Optional.empty(), new PropertyMap()))) {
                    boolean resetDisguise = data.damage(event.getNewDamage());
                    if (resetDisguise) {
                        data = new TotBDisguiseData(player);
                    }
                    player.setData(AddonDataAttachmentTypes.PLAYER_DISGUISE, data);
                }
            }
        }
    }
}