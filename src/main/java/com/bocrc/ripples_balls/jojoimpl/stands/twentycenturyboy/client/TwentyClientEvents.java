package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client.renderer.TwentyCenturyBoyPoses;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.event.client.PreKeyInputEvent;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TwentyClientEvents {
    @SubscribeEvent
    public static void onKeyboardInput(PreKeyInputEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        StandPower standPower = StandPower.get(mc.player);
        if (standPower != null
                && standPower.getPowerType() == AddonStands.TWENTY_CENTURY_BOY.get()
                && standPower.isSummoned()) {
            InputConstants.Key inputKey = InputConstants.getKey(event.getKey(), event.getScanCode());

            if (InputHandler.getInstance().vanillaKeybinds.summonStand.isActiveAndMatches(inputKey)) {
                return;
            }

            Options opts = mc.options;
            boolean isMovementKey = opts.keyUp.isActiveAndMatches(inputKey) ||
                    opts.keyDown.isActiveAndMatches(inputKey) ||
                    opts.keyLeft.isActiveAndMatches(inputKey) ||
                    opts.keyRight.isActiveAndMatches(inputKey) ||
                    opts.keyJump.isActiveAndMatches(inputKey) ||
                    opts.keySprint.isActiveAndMatches(inputKey) ||
                    opts.keyShift.isActiveAndMatches(inputKey);

            boolean isPressOrRepeat = event.getAction() != InputConstants.RELEASE;
            event.setCanceled(isMovementKey && isPressOrRepeat);
        }
    }

    @SubscribeEvent
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        StandPower standPower = StandPower.get(event.getEntity());

        if (standPower != null
                && standPower.getPowerType() == AddonStands.TWENTY_CENTURY_BOY.get()
                && standPower.isSummoned()) {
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
    public static void onReplacePlayerModel(ReplacePlayerModelEvent event) {
        StandPower standPower = StandPower.get(event.getEntity());
        if (standPower == null
                || !standPower.hasPower()
                || standPower.getPowerType() != AddonStands.TWENTY_CENTURY_BOY.get()
                || !standPower.isSummoned()) {
            return;
        }

        RotpAnimDefinition armorAnim = TwentyCenturyBoyPoses.armorAnim();
        if (armorAnim != null) {
            event.setAnimation(armorAnim);
            LivingAnimState animVars = event.getAnimVariablesToEdit();
            animVars.actionPhase = null;
            animVars.time = 0;
        }
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        StandPower standPower = StandPower.get(mc.player);
        if (standPower != null
                && standPower.getPowerType() == AddonStands.TWENTY_CENTURY_BOY.get()
                && standPower.isSummoned()) {
            boolean isPress = event.getAction() != InputConstants.RELEASE;
            event.setCanceled(mc.screen == null && isPress);
        }
    }
}
