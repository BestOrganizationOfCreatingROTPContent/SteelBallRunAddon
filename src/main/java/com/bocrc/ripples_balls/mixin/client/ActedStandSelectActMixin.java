package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.client.ui.ActSelectionWheel;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.input.VanillaKeybinds;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VanillaKeybinds.class, remap = false)
public abstract class ActedStandSelectActMixin {
    private int ticksHeld = 0;
    private boolean awaitingRelease = false;
    private boolean pendingClick = false;

    @Inject(method = "handleTick()V", at = @At("HEAD"))
    public void bindSelection(CallbackInfo ci) {
        StandPower power = ClientPowerCache.getPower(PowerClass.STAND);
        if (power == null || !(power.getPowerType() instanceof ActedStandType)) {
            return;
        }

        KeyMapping key = (((VanillaKeybinds) (Object) this).summonStand);

        if (Minecraft.getInstance().screen instanceof ActSelectionWheel) return;

        while (key.consumeClick()) {
            pendingClick = true;
        }

        if (key.isDown()) {
            if (!awaitingRelease && ++ticksHeld >= 10) {
                awaitingRelease = true;
                pendingClick = false;
                ticksHeld = 0;
                ActSelectionWheel.openWheel();
            }
            return;
        }

        if (pendingClick && !awaitingRelease) {
            key.clickCount++;
        }

        ticksHeld = 0;
        pendingClick = false;
        awaitingRelease = false;
    }
}
