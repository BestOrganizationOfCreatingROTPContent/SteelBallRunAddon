package com.bocrc.ripples_balls.jojoimpl.stands.the_world_sbr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TheWorldSbrEvents {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) return;
        if (RipplesAddon.config.getCommon().enableSpoilerStands.getAsBoolean()) return;

        StandPower power = StandPower.get(player);
        if (power != null && power.getSelectedSkin().equals(Optional.of(RipplesAddon.resLoc("the_world_sbr")))) {
            power.setSelectedSkin(Optional.empty());
        }
    }
}
