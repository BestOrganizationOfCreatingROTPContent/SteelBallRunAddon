package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.bocrc.ripples_balls.network.toServer.GunFirePacket;
import com.github.standobyte.jojo.mechanics.jojopose.JojoPoseActionType;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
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
        if (!(stack.getItem() instanceof GunItem gun) || LivingComponentAction.getCurEntityAction(player) instanceof JojoPoseActionType.PosingInstance) return;

        boolean clicked = false;
        while (mc.options.keyAttack.consumeClick()) {
            clicked = true;
        }

        boolean ctrl = Screen.hasControlDown();
        boolean heldRapidFire = ctrl && !player.isShiftKeyDown() && mc.options.keyAttack.isDown() && gun.canFire(stack, player);
        if (!clicked && !heldRapidFire) {
            return;
        }

        if (player.isShiftKeyDown()) {
            PacketDistributor.sendToServer(new GunFirePacket(ctrl, true));
            return;
        }

        if (gun.fire(stack, player, gun.pickFireMode(stack, player.level(), ctrl))) {
            PacketDistributor.sendToServer(new GunFirePacket(ctrl, false));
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
