package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TotBEvents {
    // todo move it to unsummon (thanks !isClientSide ragebaits)
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        StandPower standPower = StandPower.get(event.getEntity());
        if (standPower != null && standPower.getPowerType() == AddonStands.TOMB_OF_THE_BOOM.get()) {
            if (!standPower.isSummoned())
                event.getEntity().setData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID, AddonDataAttachmentTypes.DEFAULT_UUID);
        }
    }
}