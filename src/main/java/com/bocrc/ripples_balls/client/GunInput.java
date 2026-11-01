package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.renderitem.ShotgunRenderer;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.bocrc.ripples_balls.item.guns.ShotgunItem;
import com.bocrc.ripples_balls.network.toServer.GunFirePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class GunInput {
    @SubscribeEvent
    public static void fireOnLeftMouseClick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) return;

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof GunItem gun)) return;

        boolean clicked = false;
        while (mc.options.keyAttack.consumeClick()) {
            clicked = true;
        }

        boolean ctrl = Screen.hasControlDown();
        boolean heldRapidFire = ctrl && mc.options.keyAttack.isDown() && gun.canFire(stack, player);
        if (!clicked && !heldRapidFire) {
            return;
        }

        if (gun.fire(stack, player, gun.pickFireMode(stack, player.level(), ctrl))) {
            PacketDistributor.sendToServer(new GunFirePacket(ctrl));
            if (gun instanceof ShotgunItem) {
                ShotgunRenderer.shotTick = player.level().getGameTime();
            }
        }
    }

    @SubscribeEvent
    public static void noMeleeWithGun(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && Minecraft.getInstance().player.getMainHandItem().getItem() instanceof GunItem) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
