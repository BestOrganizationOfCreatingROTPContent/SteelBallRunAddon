package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBDisguiseData;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.github.standobyte.jojo.mechanics.resolve.ResolveCounter;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ResolveCounter.class, remap = false)
public abstract class ResolveCounterMixin {
    @ModifyReturnValue(method = "totalMultiplier", at = @At("RETURN"))
    private float disguiseMultiplier(float original, LivingEntity user) {
        if (user instanceof Player player) {
            var data = player.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE.get());
            if (!data.getProfile().equals(TotBDisguiseData.EMPTY_PROFILE)) {
                return original + 1.4f;
            }
        }
        return original;
    }
}
