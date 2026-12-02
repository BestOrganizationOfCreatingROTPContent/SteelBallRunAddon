package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.bocrc.ripples_balls.network.toServer.GunFirePacket;
import com.github.standobyte.jojo.mechanics.jojopose.JojoPoseActionType;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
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
    public static void fireOnMouseClick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null || LivingComponentAction.getCurEntityAction(player) instanceof JojoPoseActionType.PosingInstance) return;

        boolean offhandOnly = GunItem.isOffhandOnly(player);
        if (player.getMainHandItem().getItem() instanceof GunItem || offhandOnly) {
            boolean clicked = false;
            while (mc.options.keyAttack.consumeClick()) {
                clicked = true;
            }
            clickGun(player, mc.options.keyAttack, offhandOnly, clicked);
        }
        if (player.getOffhandItem().getItem() instanceof GunItem && !offhandOnly && !player.isUsingItem()) {
            clickGun(player, mc.options.keyUse, true, false);
        }
    }

    private static boolean _useKeyWasDown;
    @SubscribeEvent
    public static void rememberUseKey(ClientTickEvent.Post event) {
        _useKeyWasDown = Minecraft.getInstance().options.keyUse.isDown();
    }

    @SubscribeEvent
    public static void fireOffhandGunOnUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!event.isUseItem() || event.getHand() != InteractionHand.OFF_HAND || !(player.getOffhandItem().getItem() instanceof GunItem) || GunItem.isOffhandOnly(player)) return;

        event.setCanceled(true);
        event.setSwingHand(false);
        if (!_useKeyWasDown && !(LivingComponentAction.getCurEntityAction(player) instanceof JojoPoseActionType.PosingInstance)) {
            clickGun(player, mc.options.keyUse, true, true);
        }
    }

    private static void clickGun(LocalPlayer player, KeyMapping key, boolean offhand, boolean clicked) {
        ItemStack stack = offhand ? player.getOffhandItem() : player.getMainHandItem();
        GunItem gun = (GunItem) stack.getItem();
        boolean ctrl = Screen.hasControlDown();
        boolean heldRapidFire = ctrl && !player.isShiftKeyDown() && key.isDown() && gun.canFire(stack, player);
        if (!clicked && !heldRapidFire) {
            return;
        }

        if (player.isShiftKeyDown()) {
            boolean mainIsFull = !offhand && GunItem.isDoubleGun(player) && gun.getAmmo(stack) >= gun.getMaxAmmo();
            PacketDistributor.sendToServer(new GunFirePacket(ctrl, true, offhand || mainIsFull));
            return;
        }

        if (gun.fire(stack, player, gun.pickFireMode(stack, player.level(), ctrl))) {
            PacketDistributor.sendToServer(new GunFirePacket(ctrl, false, offhand));
        }
    }

    @SubscribeEvent
    public static void noMeleeWithGun(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && GunItem.getMainGun(Minecraft.getInstance().player).getItem() instanceof GunItem) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
