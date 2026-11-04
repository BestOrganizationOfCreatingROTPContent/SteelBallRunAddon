package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AirLensCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.IllusionEntity;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(value = MarkerRenderer.class, remap = false)
public class MarkerOffsetMixin {

    @Inject(method = "entityMarkerPos", at = @At(value = "RETURN"), cancellable = true)
    private static void markerOffset(Entity entity, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        Player player = ClientProxy.getClientPlayer();
        if (entity instanceof LivingEntity livingEntity && AirLensCustomEffect.hasAirLensEffect(player)) {
            UUID illusionId = livingEntity.getData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID);
            if (livingEntity.level().getEntities().get(illusionId) instanceof IllusionEntity illusion) {
                Vec3 offset = illusion.offsetFromOriginal;
                cir.setReturnValue(cir.getReturnValue().add(offset));
            }
        }
    }
}
