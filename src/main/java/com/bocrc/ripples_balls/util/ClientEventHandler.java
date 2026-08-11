package com.bocrc.ripples_balls.util;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.item.DetonatorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class ClientEventHandler {
    @SubscribeEvent
    public static void handleMouseScrolling(InputEvent.MouseScrollingEvent event) {
        changeDetonatorDelay(event);
    }

    static final int SCROLL_DELTA = 5;
    @SuppressWarnings("all")
    private static void changeDetonatorDelay(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.options.keySprint.isDown()) {
            LocalPlayer player = mc.player;
            if (player != null && player.getItemInHand(InteractionHand.MAIN_HAND).is(AddonItems.DETONATOR)) {
                if (Math.abs(event.getScrollDeltaY()) > 0) {
                    ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
                    int deltaDelay = event.getScrollDeltaY() > 0 ? SCROLL_DELTA : -SCROLL_DELTA;
                    if (DetonatorItem.getDelay(stack) + deltaDelay >= DetonatorItem.DEFAULT_DELAY) {
                        int finalDelay = Math.max(DetonatorItem.DEFAULT_DELAY, DetonatorItem.getDelay(stack) + deltaDelay);
                        DetonatorItem.setDelay(finalDelay, stack);
                        boolean isPlaying = mc.getSoundManager().soundEngine.instanceToChannel.keySet().stream()
                                .anyMatch(instance ->
                                        instance.getLocation().equals(SoundEvents.UI_BUTTON_CLICK.getKey().location()));
                        if (isPlaying)
                            mc.getSoundManager().stop(SoundEvents.UI_BUTTON_CLICK.getKey().location(), null);
                        player.playSound(SoundEvents.UI_BUTTON_CLICK.value());

                    }
                    event.setCanceled(true);
                }
            }
        }
    }
}
