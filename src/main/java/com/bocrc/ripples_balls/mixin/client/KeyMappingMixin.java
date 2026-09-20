package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.mixin_helper.IHoldable;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyMappingLookup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin implements IHoldable {
    @Unique private int heldTicks = 0;

    @Unique @Override
    public int getTicksHeld() {
        return heldTicks;
    }

    @Unique @Override
    public void setTicksHeld(int ticks) {
        heldTicks = ticks;
    }

    @Unique @Override
    public void addTickHeld() {
        heldTicks++;
    }

    @Shadow @Final private static KeyMappingLookup MAP;

    @Shadow
    @Final
    private String name;

    @Shadow
    public abstract boolean isDown();

    @Inject(method = "click", at = @At(value = "HEAD"))
    private static void hold(InputConstants.Key key, CallbackInfo ci) {
        for(KeyMapping keymapping : MAP.getAll(key)) {
            if (keymapping != null) {
                if (keymapping.isDown()) {
                    ((KeyMappingMixin) (Object) keymapping).addTickHeld();
                }
            }
        }
    }

    @Inject(method = "consumeClick", at = @At("HEAD"))
    public void tick(CallbackInfoReturnable<Boolean> cir) {
        if (!this.isDown() && getTicksHeld() > 0) release();
    }

    @Unique
    private void release() {
        RipplesAddon.getLogger().debug("Cleared {}", this.name);
        ((KeyMapping)(Object)this).release();
        setTicksHeld(0);
    }
}
