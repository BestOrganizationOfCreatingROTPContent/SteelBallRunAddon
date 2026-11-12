package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityLingeringSoundInstance;
import com.github.standobyte.jojo.init.ModSoundEvents;
import com.github.standobyte.jojo.network.s2c.StandEntitySoundPacket;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(value = StandEntitySoundPacket.Handler.class, remap = false)
public abstract class TuskSummonSoundMixin {

    @ModifyVariable(method = "handle(Lcom/github/standobyte/jojo/network/s2c/StandEntitySoundPacket;Lnet/neoforged/neoforge/network/handling/IPayloadContext;)V",
            at = @At("STORE"))
    private SoundEvent ripples_balls$act1SummonSound(SoundEvent soundEvent, StandEntitySoundPacket payload) {
        StandEntity tusk = ripples_balls$tusk(payload);
        if (tusk == null || ActDataStandEffect.currentAct(tusk.getUserPower()) != 0) return soundEvent;
        if (soundEvent == ModSoundEvents.STAND_SUMMON.get()) return AddonSoundEvents.TUSK_ACT1_SUMMON.get();
        if (soundEvent == ModSoundEvents.STAND_UNSUMMON.get()) return AddonSoundEvents.TUSK_ACT1_UNSUMMON.get();
        return soundEvent;
    }

    @Inject(method = "handle(Lcom/github/standobyte/jojo/network/s2c/StandEntitySoundPacket;Lnet/neoforged/neoforge/network/handling/IPayloadContext;)V",
            at = @At("TAIL"))
    private void ripples_balls$summonCry(StandEntitySoundPacket payload, IPayloadContext context, CallbackInfo ci) {
        if (payload.sound().value() != ModSoundEvents.STAND_SUMMON.get()) return;
        if (payload.onlyForStandUsers() && !ClientGlobals.canHearStands) return;
        StandEntity tusk = ripples_balls$tusk(payload);
        if (tusk == null) return;

        SoundEvent cry = ActDataStandEffect.currentAct(tusk.getUserPower()) == 0 ? AddonSoundEvents.TUSK_CRY_ACT1.get() : AddonSoundEvents.TUSK_CRY.get();
        ClientsideSoundsHelper.playNonVanillaClassSound(new EntityLingeringSoundInstance(ClientsideSoundsHelper.withStandSkin(cry, tusk),
                tusk.getSoundSource(), payload.volume(), payload.pitch(), tusk, tusk.level()));
    }

    @Nullable
    private static StandEntity ripples_balls$tusk(StandEntitySoundPacket payload) {
        if (ClientProxy.getEntityById(payload.entityId()) instanceof StandEntity stand
                && stand.getUserPower() != null && stand.getUserPower().getPowerType() instanceof TuskPowerType) {
            return stand;
        }
        return null;
    }
}
