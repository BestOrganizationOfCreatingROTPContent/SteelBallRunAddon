package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.mixin_helper.IHoldable;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.input.VanillaKeybinds;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VanillaKeybinds.class, remap = false)
public abstract class ActedStandSelectActMixin {

    @Inject(method = "handleTick()V", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    public void bindSelection(CallbackInfo ci) {
        InputHandler inputHandler = InputHandler.getInstance();

        KeyMapping keyBind = (((VanillaKeybinds) (Object) this).summonStand);
        IHoldable holdable = (IHoldable) keyBind;

        if (keyBind.isDown()) {
            keyBind.clickCount++;
            holdable.addTickHeld();
            ci.cancel(); // ts breaks everything
        }
        if (holdable.getTicksHeld() >= 10) {
            RipplesAddon.getLogger().debug("TRIGGERED");
            ci.cancel();
        }
    }
}
