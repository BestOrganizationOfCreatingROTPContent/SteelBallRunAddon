package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import com.github.standobyte.jojo.core.JojoRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = StandSkin.class, remap = false)
public abstract class StandSkinActIconMixin {
    @Shadow
    @Final
    public ResourceLocation standTypeId;

    @Shadow
    public abstract ResourceLocation getTexture(ResourceLocation path, ResourceLocation defaultTex);

    @Inject(method = "getStandIcon", at = @At("RETURN"), cancellable = true, remap = false)
    private void ripples_balls$firstActIcon(CallbackInfoReturnable<GuiIcon> cir) {
        if (JojoRegistries.DEFAULT_STANDS_REG.get(standTypeId) instanceof ActedStandType && ((ActedStandType) JojoRegistries.DEFAULT_STANDS_REG.get(standTypeId)).getMaxAct() == 0)
            cir.setReturnValue(new GuiIcon(getTexture(standTypeId.withPath("textures/ability/act_1.png"), cir.getReturnValue().file), 16, 16));
    }
}
