package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TwentyClientEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        StandPower standPower = StandPower.get(event.getEntity());

        if (isImmobile(standPower)) {
            Input input = event.getInput();

            input.up = false;
            input.down = false;
            input.left = false;
            input.right = false;
            input.jumping = false;
            input.shiftKeyDown = false;

            input.forwardImpulse = 0;
            input.leftImpulse = 0;
        }
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        StandPower standPower = StandPower.get(mc.player);
        if (isImmobile(standPower)) {
            boolean isPress = event.getAction() != InputConstants.RELEASE;
            event.setCanceled(mc.screen == null && isPress);
        }
    }

    public static boolean isImmobile(StandPower userPower) {
    	return userPower != null
    			&& userPower.getPowerType() == AddonStands.TWENTY_CENTURY_BOY.get()
    			&& userPower.isSummoned();
    }
}
