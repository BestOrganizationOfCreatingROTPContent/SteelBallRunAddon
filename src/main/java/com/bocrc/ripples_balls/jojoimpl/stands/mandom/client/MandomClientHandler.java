package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.core.event.RipplesAbilityKeyPressEvent;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class MandomClientHandler {
    private static final ResourceLocation shaderId = RipplesAddon.resLoc("shaders/post/mandom_rewind.json");
    private static final int REWIND_SHADER_TICKS = 6;
    private static boolean shaderActive = false;
    private static int shaderTicks = 0;

    @SubscribeEvent
    public static void onAbilityUse(RipplesAbilityKeyPressEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getEntity() == mc.player && event.getAbility().abilityType == AddonStandAbilities.REWIND.get()) {
            shaderTicks = REWIND_SHADER_TICKS;
        }
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            shaderTicks = 0;
            if (shaderActive) {
                disableShader(mc);
            }
            return;
        }

        boolean shader = false;
        StandPower standPower = StandPower.get(mc.player);

        if (standPower != null && standPower.hasPower()) {
            shader = isRewindAction(LivingComponentAction.getCurEntityAction(mc.player));

            if (!shader) {
                StandEntity standEntity = standPower.getSummonedStandEntity();
                if (standEntity != null) {
                    shader = isRewindAction(LivingComponentAction.getCurEntityAction(standEntity));
                }
            }
        }

        if (shaderTicks > 0) {
            shader = true;
            shaderTicks--;
        }

        if (shader && !shaderActive) {
            enableShader(mc);
        } else if (!shader && shaderActive) {
            disableShader(mc);
        }
    }

    private static boolean isRewindAction(EntityActionInstance currentAction) {
        return currentAction != null
                && currentAction.ability instanceof Ability ability
                && ability.abilityType == AddonStandAbilities.REWIND.get();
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
