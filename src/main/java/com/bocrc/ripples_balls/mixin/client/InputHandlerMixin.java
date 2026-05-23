package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.input.controlscheme.ClientControlScheme;
import com.github.standobyte.jojo.client.input.controlscheme.ClientKey;
import com.github.standobyte.jojo.client.ui.AbilitySelectionWheel;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.OptionalInt;

@Mixin(InputHandler.class)
public abstract class InputHandlerMixin {
    @Shadow
    @Final
    private Minecraft mc;

    @Shadow
    public abstract boolean isSelectingAbility(ClientControlScheme.Hotbar hotbar);

    @Shadow
    public abstract ClientControlScheme getActiveControlScheme();

    @Shadow
    public abstract KeyModifier getCurModifier();

    @Inject(method = "hotbarPickSlot", at = @At("HEAD"), cancellable = true)
    private void jojo_ripples$chocolateDiscoHotbarPick(ClientKey digitKey, CallbackInfoReturnable<Boolean> cir) {
        if (mc.player == null) return;

        StandPower standPower = StandPower.get(mc.player);
        if (standPower != null && standPower.hasPower() && standPower.getPowerType() == AddonStands.CHOCOLATE_DISCO.get()) {
            InputConstants.Key vanillaKey = digitKey.getVanillaKey();
            if (vanillaKey != null) {
                int keyCode = vanillaKey.getValue();

                boolean isLetterKey = false;
                boolean isNumberKey = false;
                int newIndex = -1;

                if (keyCode >= GLFW.GLFW_KEY_A && keyCode <= GLFW.GLFW_KEY_K) {
                    newIndex = keyCode - GLFW.GLFW_KEY_A;
                    isLetterKey = true;
                } else if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_9) {
                    newIndex = keyCode - GLFW.GLFW_KEY_1;
                    isNumberKey = true;
                } else if (keyCode == GLFW.GLFW_KEY_0) {
                    newIndex = 9;
                    isNumberKey = true;
                } else if (keyCode == GLFW.GLFW_KEY_MINUS) {
                    newIndex = 10;
                    isNumberKey = true;
                }

                if (newIndex >= 0) {
                    boolean picked = false;
                    ClientControlScheme controlScheme = getActiveControlScheme();
                    if (controlScheme != null) {
                        ClientControlScheme.MoveGroup curControls = controlScheme.getCurGroup();
                        AbilitySelectionWheel curWheel = mc.screen instanceof AbilitySelectionWheel ? (AbilitySelectionWheel) mc.screen : null;

                        for (ClientControlScheme.Hotbar hotbar : curControls.hotbars) {
                            boolean isSelecting = isSelectingAbility(hotbar);
                            if (isSelecting && newIndex < hotbar.slots.size()) {
                                boolean matchesLetterHotbar = isLetterKey && jojo_ripples$isLetterHotbar(hotbar);
                                boolean matchesNumberHotbar = isNumberKey && jojo_ripples$isNumberHotbar(hotbar);

                                if (matchesLetterHotbar || matchesNumberHotbar) {
                                    ClientControlScheme.HotbarSlot slot = hotbar.slots.get(newIndex);
                                    if (slot.showAbility(getCurModifier()) != null) {
                                        hotbar.slotIndex = newIndex;
                                        if (curWheel != null && curWheel.abilities == hotbar) {
                                            curWheel.setIgnoreMouseUntilMove(OptionalInt.of(newIndex));
                                        }
                                        picked = true;
                                    }
                                }
                            }
                        }
                    }
                    if (picked) {
                        cir.setReturnValue(true);
                    }
                }
            }
        }
    }

    @Unique
    private boolean jojo_ripples$isLetterHotbar(ClientControlScheme.Hotbar hotbar) {
        if (hotbar.useAbilityKey != null) {
            InputConstants.Key key = hotbar.useAbilityKey.getVanillaKey();
            if (key != null && key.getValue() == GLFW.GLFW_KEY_X) {
                return true;
            }
        }
        if (hotbar.switchAbilityKey != null) {
            InputConstants.Key key = hotbar.switchAbilityKey.getVanillaKey();
            return key != null && key.getValue() == GLFW.GLFW_KEY_C;
        }
        return false;
    }

    @Unique
    private boolean jojo_ripples$isNumberHotbar(ClientControlScheme.Hotbar hotbar) {
        if (hotbar.useAbilityKey != null) {
            InputConstants.Key key = hotbar.useAbilityKey.getVanillaKey();
            if (key != null && key.getValue() == GLFW.GLFW_KEY_V) {
                return true;
            }
        }
        if (hotbar.switchAbilityKey != null) {
            InputConstants.Key key = hotbar.switchAbilityKey.getVanillaKey();
            return key != null && key.getValue() == GLFW.GLFW_KEY_B;
        }
        return false;
    }
}