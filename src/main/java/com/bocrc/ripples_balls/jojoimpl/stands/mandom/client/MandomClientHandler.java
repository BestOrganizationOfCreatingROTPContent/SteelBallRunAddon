package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.condition.AvailableAbilities;
import com.github.standobyte.jojo.powersystem.ability.input.AbilityInput;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class MandomClientHandler {
    private static final ResourceLocation shaderId = RipplesAddon.resLoc("shaders/post/mandom_rewind.json");
    private static boolean shaderActive = false;

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        boolean shader = false;
        StandPower standPower = StandPower.get(mc.player);

        if (standPower != null && standPower.hasPower()) {
            EntityActionInstance currentAction = LivingComponentAction.getCurEntityAction(mc.player); // todo: fix

//            if (currentAction != null
//                    && currentAction.ability instanceof Ability ability
//                    && ability.abilityType == AddonStandAbilities.REWIND.get()) {
                shader = true;
//            }
        }

        if (shader && !shaderActive) {
            enableShader(mc);
        } else if (!shader && shaderActive) {
            disableShader(mc);
        }
    }

    private static void enableShader(Minecraft mc) {
        mc.gameRenderer.loadEffect(shaderId);
        shaderActive = true;
    }

    private static void disableShader(Minecraft mc) {
        mc.gameRenderer.shutdownEffect();
        shaderActive = false;
    }
}