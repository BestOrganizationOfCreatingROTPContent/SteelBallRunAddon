package com.bocrc.ripples_balls.jojoimpl.player_disguise.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.player_disguise.PlayerDisguise;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class PlayerDisguiseClient {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        for (AbstractClientPlayer player : level.players()) {
            player.refreshDisplayName();
        }
    }

    @Nullable
    public static PlayerSkin getDisguiseSkin(AbstractClientPlayer player) {
        ResolvableProfile disguise = PlayerDisguise.get(player);
        if (disguise == null) return null;
        return Minecraft.getInstance().getSkinManager().getInsecureSkin(disguise.gameProfile());
    }
}
