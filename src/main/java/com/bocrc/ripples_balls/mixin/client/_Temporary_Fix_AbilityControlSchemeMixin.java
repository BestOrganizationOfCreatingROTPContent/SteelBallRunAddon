package com.bocrc.ripples_balls.mixin.client;

import com.github.standobyte.jojo.client.input.controlscheme.*;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = AbilityControlScheme.class, remap = false)
@Deprecated(forRemoval = true, since = "new beta with fix")
public abstract class _Temporary_Fix_AbilityControlSchemeMixin {
    @Shadow
    public abstract AbilityControlScheme.MoveGroup getCurGroup();

    @Inject(method = "getBindsWithModifier", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$getBindsWithModifier(InputMethod keyInputMethod, ClientKey key, KeyModifier currentModifier, CallbackInfoReturnable<List<AbilityControlsEntry>> cir) {
        List<AbilityControlsEntry> merged = getCurGroup().getBinds().get(key) != null ? new ArrayList<>(getCurGroup().getBinds().get(key).getAll(currentModifier, keyInputMethod)) : new ArrayList<>();
        for (AbilityHotbar hotbar : getCurGroup().hotbars) {
            AbilityHotbarSlot slot = hotbar.getSelected();
            if (hotbar.useAbilityKey.getKey() == key && slot != null) {
                merged.addAll(slot.getBinds().getAll(currentModifier, keyInputMethod));
            }
        }
        cir.setReturnValue(merged);
    }
}
