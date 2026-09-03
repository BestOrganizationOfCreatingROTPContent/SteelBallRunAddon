package com.bocrc.ripples_balls.jojoimpl.stands.catchtr.client;

import com.github.standobyte.jojo.client.ui.hud_misc.VanillaHudSprites;
import com.github.standobyte.jojo.mixin.entity_like_player.puppetcontrol.client.GuiAccessor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public class ClientEvents {

    public static void renderHUDElement(RenderGuiLayerEvent.Pre event){
        Minecraft mc = Minecraft.getInstance();
        ResourceLocation layerName = event.getName();
        GuiGraphics guiGraphics = event.getGuiGraphics();
        DeltaTracker deltaTracker = event.getPartialTick();
        if (layerName.equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            if (mc.gameMode.canHurtPlayer()){

            }
        }

    }
}
